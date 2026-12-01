#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Claude Code (Claude Opus 5.5)
#

# Read the manifests of Alire crates and generate the files which alr would
# generate from them, see doc/catalog-format-spec.md of Alire.

import os
import re

INT_FIRST = -2 ** 63
INT_LAST = 2 ** 63 - 1

PROFILES = ("release", "validation", "development")

SWITCHES = {
    "optimization": {
        "performance": ["-O3", "-gnatn", "-ffunction-sections", "-fdata-sections"],
        "size": ["-Os", "-gnatn", "-ffunction-sections", "-fdata-sections"],
        "debug": ["-Og", "-ffunction-sections", "-fdata-sections"],
    },
    "debug_info": {"no": [], "yes": ["-g"]},
    "runtime_checks": {
        "none": ["-gnatp"],
        "default": [],
        "overflow": ["-gnatp", "-gnato"],
        "everything": ["-gnato"],
    },
    "compile_checks": {
        "none": [],
        "warnings": ["-gnatwa", "-gnatw.X", "-gnatVa"],
        "errors": ["-gnatwa", "-gnatw.X", "-gnatVa", "-gnatwe"],
    },
    "contracts": {"no": [], "yes": ["-gnata"]},
    "style_checks": {
        "no": [],
        "yes": ["-gnaty" + s for s in ("3", "a", "A", "B", "b", "c", "-d", "e", "f", "h", "i", "I", "k",
                                       "l", "m", "n", "O", "p", "r", "S", "t", "u", "x")],
    },
    "ada_version": {
        "compiler_default": [],
        "ada83": ["-gnat83"],
        "ada95": ["-gnat95"],
        "ada05": ["-gnat05"],
        "ada12": ["-gnat12"],
        "ada2022": ["-gnat2022"],
        "gnat_extensions": ["-gnatX"],
    },
    "source_encoding": {"compiler_default": [], "utf-8": ["-gnatW8"], "utf_8": ["-gnatW8"]},
}

DEFAULT_SWITCHES = {
    "release": ("performance", "no", "default", "none", "no", "no", "compiler_default", "utf-8"),
    "validation": ("performance", "yes", "everything", "errors", "yes", "yes", "compiler_default", "utf-8"),
    "development": ("debug", "yes", "default", "warnings", "no", "yes", "compiler_default", "utf-8"),
}

class ManifestError(Exception):
    pass

def load_manifest(path):
    import tomllib
    with open(path, "rb") as f:
        return tomllib.load(f)

def platform_env(arch):
    """The values of the variables which manifests can depend on"""
    return {
        "os": "linux",
        "distribution": "distribution_unknown",
        "toolchain": "user",
        "word-size": "bits-64" if arch in ("x86_64", "aarch64", "riscv64", "powerpc64le") else "bits-32",
        "host-arch": {"x86_64": "x86-64", "i686": "x86", "i586": "x86"}.get(arch, arch),
    }

def resolve(node, env):
    """Replace the case(...) expressions in a manifest by the alternative which applies"""
    if isinstance(node, list):
        result = []
        for item in node:
            value = resolve(item, env)
            if value is None:
                continue
            if isinstance(value, list):
                result.extend(value)
            else:
                result.append(value)
        return result

    if not isinstance(node, dict):
        return node

    result = {}
    for key, value in node.items():
        m = re.match(r"case\(([a-z-]+)\)$", key)
        if not m:
            value = resolve(value, env)
            if value is not None:
                result[key] = value
            continue

        chosen = None
        for alternative, content in value.items():
            if env.get(m.group(1)) in alternative.split("|"):
                chosen = content
                break
        else:
            chosen = value.get("...")

        chosen = resolve(chosen, env)
        if isinstance(chosen, dict):
            result.update(chosen)
        elif chosen is not None:
            return chosen

    if not result and node:
        return None
    return result

def full_version(version):
    """The version as Alire prints it, which always has three components"""
    m = re.match(r"(\d+(?:\.\d+)*)(.*)$", version)
    if not m:
        return version
    parts = m.group(1).split(".")
    return ".".join(parts + ["0"] * (3 - len(parts))) + m.group(2)

def mixed_case(name):
    return "_".join(part.capitalize() for part in name.split("_"))

def project_files(manifest):
    return manifest.get("project-files") or [manifest["name"] + ".gpr"]

def build_actions(manifest):
    """The actions which alr runs before or after building"""
    actions = manifest.get("actions") or []
    if isinstance(actions, dict):
        actions = [actions]
    return [a for a in actions if a.get("type") in ("post-fetch", "pre-build", "post-build")]

def gpr_externals(manifest):
    return {name: str(value) for name, value in (manifest.get("gpr-set-externals") or {}).items()}

def dependencies(manifest):
    """The names of the crates a crate depends on, with their version sets"""
    result = {}
    for group in manifest.get("depends-on") or []:
        for name, versions in group.items():
            result[name] = versions
    return result

def switches(manifest, profile):
    selected = dict(zip(SWITCHES, DEFAULT_SWITCHES[profile]))
    modifiers = manifest.get("build-switches") or {}
    for name in ("*", profile):
        for category, value in (modifiers.get(name) or {}).items():
            selected[category.lower()] = value

    result = []
    for category, choices in SWITCHES.items():
        value = selected[category]
        if isinstance(value, list):
            result.extend(value)
        elif value.lower() in choices:
            result.extend(choices[value.lower()])
        else:
            raise ManifestError("%s isn't a known value for %s" % (value, category))
    return result

def ada_real(value):
    text = repr(float(value))
    return text if "." in text else text.replace("e", ".0e") if "e" in text else text + ".0"

def config_variables(manifest, profile, overrides):
    """List of (name, type, values or range, value) of the configuration variables"""
    configuration = manifest.get("configuration") or {}
    values = dict((configuration.get("values") or {}).get(manifest["name"]) or {})
    values.update(overrides)
    lower = {name.lower(): value for name, value in values.items()}

    variables = {"Build_Profile": {"type": "enum", "values": list(PROFILES), "default": profile}}
    variables.update(configuration.get("variables") or {})

    unknown = set(lower) - set(name.lower() for name in variables)
    if unknown:
        raise ManifestError("no configuration variables are named %s" % ", ".join(sorted(unknown)))

    result = []
    for name in sorted(variables, key=str.lower):
        definition = variables[name]
        kind = definition["type"].lower()
        value = lower.get(name.lower(), definition.get("default"))
        if value is None:
            raise ManifestError("the configuration variable %s has no default and has to be set" % name)

        detail = None
        if kind == "boolean":
            if isinstance(value, str):
                if value.lower() not in ("true", "false"):
                    raise ManifestError("%s isn't valid for %s" % (value, name))
                value = value.lower() == "true"
        elif kind == "enum":
            detail = definition["values"]
            if value not in detail:
                raise ManifestError("%s isn't valid for %s" % (value, name))
        elif kind == "integer":
            value = int(value)
            detail = (definition.get("first", INT_FIRST), definition.get("last", INT_LAST))
        elif kind == "real":
            value = float(value)
            detail = (definition.get("first"), definition.get("last"))
        elif kind != "string":
            raise ManifestError("%s is of the unknown type %s" % (name, kind))

        if detail and kind in ("integer", "real"):
            if detail[0] is not None and value < detail[0] or detail[1] is not None and value > detail[1]:
                raise ManifestError("%s is out of range for %s" % (value, name))
        result.append((name, kind, detail, value))
    return result

def gpr_declaration(name, kind, detail, value):
    if kind == "string":
        return ['   %s := "%s";' % (name, value)]
    if kind == "boolean":
        return ['   %s := "%s";' % (name, value)]
    if kind == "enum":
        return ['   type %s_Kind is (%s);' % (name, ", ".join('"%s"' % v for v in detail)),
                '   %s : %s_Kind := "%s";' % (name, name, value)]
    image = str if kind == "integer" else ada_real
    result = []
    for suffix, bound in zip(("First", "Last"), detail):
        if bound is not None:
            result.append('   %s_%s := "%s";' % (name, suffix, image(bound)))
    return result + ['   %s := "%s";' % (name, image(value))]

def ada_declaration(name, kind, detail, value):
    if kind == "string":
        return ['   %s : constant String := "%s";' % (name, value)]
    if kind == "boolean":
        return ['   %s : constant Boolean := %s;' % (name, value)]
    if kind == "enum":
        return ['   type %s_Kind is (%s);' % (name, ", ".join(detail)),
                '   %s : constant %s_Kind := %s;' % (name, name, value)]
    image = str if kind == "integer" else ada_real
    result = []
    for suffix, bound in zip(("First", "Last"), detail):
        if bound is not None:
            result.append('   %s_%s : constant := %s;' % (name, suffix, image(bound)))
    return result + ['   %s : constant := %s;' % (name, image(value))]

def c_declaration(name, kind, detail, value):
    name = name.upper()
    if kind == "string":
        return ['#define %s "%s"' % (name, value)]
    if kind == "boolean":
        return ['#define %s_TRUE 1' % name, '#define %s_FALSE 0' % name, '#define %s %d' % (name, value)]
    if kind == "enum":
        return ['#define %s_%s %d' % (name, v.upper(), i) for i, v in enumerate(detail, 1)] + \
               ['#define %s %d' % (name, detail.index(value) + 1)]
    image = str if kind == "integer" else ada_real
    result = []
    for suffix, bound in zip(("FIRST", "LAST"), detail):
        if bound is not None:
            result.append('#define %s_%s %s' % (name, suffix, image(bound)))
    return result + ['#define %s %s' % (name, image(value))]

def write_config(manifest, directory, env, profile="release", withs=(), overrides={}):
    """Write the <crate>_config files and return their names"""
    configuration = manifest.get("configuration") or {}
    if configuration.get("disabled", False):
        return []

    crate = manifest["name"]
    version = full_version(manifest["version"])
    variables = [("Alire_Host_OS", "string", None, env["os"]),
                 ("Alire_Host_Arch", "string", None, env["host-arch"].replace("-", "_")),
                 ("Alire_Host_Distro", "string", None, env["distribution"])]
    variables += config_variables(manifest, profile, overrides)

    directory = os.path.join(directory, configuration.get("output_dir", "config"))
    os.makedirs(directory, exist_ok=True)
    written = []

    def write(extension, lines):
        path = os.path.join(directory, crate + "_config." + extension)
        with open(path, "w") as f:
            f.write("\n".join(lines) + "\n")
        written.append(path)

    if configuration.get("generate_gpr", True):
        lines = ['with "%s";' % w for w in withs]
        lines += ["abstract project %s_Config is" % mixed_case(crate),
                  '   Crate_Version := "%s";' % version,
                  '   Crate_Name := "%s";' % crate,
                  '   Ada_Compiler_Switches := External_As_List ("ADAFLAGS", " ");',
                  '   Ada_Compiler_Switches := Ada_Compiler_Switches &',
                  '     (%s);' % ", ".join('"%s"' % s for s in switches(manifest, profile))]
        for variable in variables:
            lines += gpr_declaration(*variable)
        write("gpr", lines + ["end %s_Config;" % mixed_case(crate)])

    if configuration.get("generate_ada", True):
        lines = ["pragma Restrictions (No_Elaboration_Code);",
                 "pragma Style_Checks (Off);",
                 "package %s_Config is" % mixed_case(crate),
                 "   pragma Pure;",
                 '   Crate_Version : constant String := "%s";' % version,
                 '   Crate_Name : constant String := "%s";' % crate]
        for variable in variables:
            lines += ada_declaration(*variable)
        write("ads", lines + ["end %s_Config;" % mixed_case(crate)])

    if configuration.get("generate_c", True):
        guard = crate.upper() + "_CONFIG_H"
        lines = ["#ifndef " + guard, "#define " + guard,
                 '#define CRATE_VERSION "%s"' % version,
                 '#define CRATE_NAME "%s"' % crate]
        for variable in variables:
            lines += c_declaration(*variable)
        write("h", lines + ["#endif"])

    return written
