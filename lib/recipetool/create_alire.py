#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Claude Code (Claude Opus 5.5)
#
"""Recipe creation tool - support for the crates of Alire"""

import glob
import logging
import os
import re
import shutil
import sys
import tempfile

import bb
from oe.license_finder import find_license_files
from recipetool.create import RecipeHandler

# addpylib is only for the server of bitbake
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import alire.manifest

logger = logging.getLogger('recipetool')

INDEX_URL = "https://github.com/alire-project/alire-index.git"
INDEX_BRANCH = "stable-1.4.0"

# Crates which the toolchain of the layer provides
TOOLCHAIN_CRATES = re.compile(r"gnat(_.*)?$|gprbuild$|make$")

# Recipes which aren't named like the crate
RECIPES = {
    "gnatcoll": "gnatcoll-core",
    "gnatcoll_minimal": "gnatcoll-core",
    "libgmp": "gmp",
    "libsdl2": "libsdl2",
    "libudev": "udev",
    "libusb": "libusb1",
    "sqlite3": "sqlite3",
}

# The license names of OpenEmbedded which aren't SPDX expressions
LICENSE_EXCEPTIONS = (
    (re.compile(r"GPL-3\.0-(or-later|only) WITH GCC-exception-3\.1"), "GPL-3.0-with-GCC-exception"),
)

TINFOIL = None

def tinfoil_init(instance):
    global TINFOIL
    TINFOIL = instance

def version_key(version):
    """Sort key for semantic versions, pre-releases come before the release"""
    version = version.split("+")[0]
    release, _, prerelease = version.partition("-")
    numbers = [int(n) for n in release.split(".")] + [0, 0, 0]
    pre = [(0, int(p), "") if p.isdigit() else (1, 0, p) for p in prerelease.split(".")] if prerelease else []
    return numbers[:3], not prerelease, pre

class AlireIndex:

    def __init__(self, d):
        self.path = os.environ.get("ALIRE_INDEX")
        if not self.path:
            self.path = os.path.join(d.getVar("TOPDIR"), "cache", "alire-index")
            self._update()

    def _update(self):
        if os.path.isdir(os.path.join(self.path, ".git")):
            logger.info("Updating the index of Alire")
            bb.process.run(["git", "fetch", "-q", "--depth", "1", "origin", INDEX_BRANCH], cwd=self.path)
            bb.process.run(["git", "reset", "-q", "--hard", "FETCH_HEAD"], cwd=self.path)
        else:
            logger.info("Cloning the index of Alire")
            bb.utils.mkdirhier(os.path.dirname(self.path))
            bb.process.run(["git", "clone", "-q", "--depth", "1", "-b", INDEX_BRANCH, INDEX_URL, self.path])

    def _crate_dir(self, crate):
        return os.path.join(self.path, "index", crate[:2], crate)

    def is_external(self, crate):
        return os.path.exists(os.path.join(self._crate_dir(crate), crate + "-external.toml"))

    def versions(self, crate):
        result = {}
        for path in glob.glob(os.path.join(self._crate_dir(crate), crate + "-*.toml")):
            version = os.path.basename(path)[len(crate) + 1:-len(".toml")]
            if version != "external":
                result[version] = path
        return result

    def find(self, crate, version=None):
        """The path of a manifest, of the latest release by default"""
        versions = self.versions(crate)
        if version:
            return versions.get(version)
        releases = [v for v in versions if "-" not in v] or list(versions)
        return versions[max(releases, key=version_key)] if releases else None

class AlireRecipeHandler(RecipeHandler):

    def __init__(self):
        self.manifest = None
        self.manifest_path = None
        self.index = None
        self.env = None

    @staticmethod
    def _fail(message, *args):
        logger.error(message, *args)
        sys.exit(1)

    def _load(self, path):
        return alire.manifest.resolve(alire.manifest.load_manifest(path), self.env)

    def _fetch_uri(self, origin):
        url = origin.get("url", "")
        commit = origin.get("commit")

        # The archives which GitHub generates aren't stable, use the tag
        m = re.match(r"(https://github\.com/[^/]+/[^/]+)/archive/(?:refs/tags/)?(.+?)\.(?:zip|tar\.gz)$", url)
        if m and not commit:
            url, tag = m.group(1) + ".git", m.group(2)
            refs = {}
            for line in bb.process.run(["git", "ls-remote", url])[0].splitlines():
                revision, ref = line.split("\t")
                refs[ref] = revision
            commit = refs.get("refs/tags/%s^{}" % tag) or refs.get("refs/tags/%s" % tag)
            if not commit and re.match(r"[0-9a-f]{40}$", tag):
                commit = tag
            if not commit:
                self._fail("There is no tag %s in %s", tag, url)

        if commit:
            m = re.match(r"(?:git\+)?(https?)://(.+)$", url)
            if not m:
                self._fail("Don't know how to fetch %s", url)
            return "git://%s;protocol=%s;nobranch=1;rev=%s" % (m.group(2), m.group(1), commit)

        if not url.startswith(("https://", "http://")):
            self._fail("The crate has no source which can be fetched")
        return url

    def process_url(self, args, classes, handled, extravalues):
        if "url" in handled:
            return None
        m = re.match(r"alire://([a-z0-9_]+)(?:[=/]([0-9A-Za-z.+-]+))?/?$", args.source)
        if not m:
            return None

        crate, version = m.groups()
        d = TINFOIL.config_data
        self.env = alire.manifest.platform_env(d.getVar("TARGET_ARCH"))
        self.index = AlireIndex(d)

        self.manifest_path = self.index.find(crate, version)
        if not self.manifest_path:
            if not version and self.index.is_external(crate):
                self._fail("%s is a package of the system in Alire, there is nothing to build", crate)
            self._fail("The index of Alire doesn't have %s", "%s %s" % (crate, version) if version else crate)
        self.manifest = self._load(self.manifest_path)

        origin = self.manifest.get("origin") or {}
        if origin.get("binary"):
            self._fail("%s is only available as binary", crate)
        handled.append("url")
        return self._fetch_uri(origin)

    def _project_withs(self, path):
        """The project files which alr would import automatically"""
        manifest = self._load(path)
        if not (manifest.get("configuration") or {}).get("auto_gpr_with", True) or \
           manifest.get("auto-gpr-with", True) is False:
            return []
        return [os.path.basename(p) for p in alire.manifest.project_files(manifest)]

    def _dependencies(self):
        depends = []
        withs = []
        missing = []
        for crate in sorted(alire.manifest.dependencies(self.manifest)):
            if TOOLCHAIN_CRATES.match(crate):
                continue
            recipe = RECIPES.get(crate, crate.replace("_", "-"))
            if recipe not in depends:
                depends.append(recipe)
                if not self._has_recipe(recipe):
                    missing.append((crate, recipe))
            path = self.index.find(crate)
            if path:
                withs.extend(self._project_withs(path))
        return depends, withs, missing

    @staticmethod
    def _has_recipe(recipe):
        if not TINFOIL.recipes_parsed:
            TINFOIL.parse_recipes()
        try:
            return TINFOIL.get_recipe_file(recipe) is not None
        except bb.providers.NoProvider:
            return False

    def _license(self):
        value = self.manifest.get("licenses") or ""
        if isinstance(value, list):
            value = " AND ".join(value)
        for pattern, replacement in LICENSE_EXCEPTIONS:
            value = pattern.sub(replacement, value)
        value = re.sub(r"\s+WITH\s+([^\s()]+)", r"-with-\1", value)
        return re.sub(r"\s+AND\s+", " & ", re.sub(r"\s+OR\s+", " | ", value))

    def _handle_license(self, srctree, lines_before, handled):
        d = TINFOIL.config_data
        files = {}
        for path in find_license_files(srctree):
            name = os.path.relpath(os.path.join(srctree, path), srctree)
            files[name] = bb.utils.md5_file(os.path.join(srctree, name))

        top = {name: md5 for name, md5 in files.items() if os.path.dirname(name) == ""}
        files = top or files

        value = self._license()
        lines = ["# The license is the one stated in the index of Alire, please verify it."]
        if not value:
            value = "Unknown"
            lines = ["# The index of Alire states no license, please set it."]
        for name in re.split(r"[&|()\s]+", value):
            if name and not os.path.exists(os.path.join(d.getVar("COMMON_LICENSE_DIR"), name)):
                lines.append("# %s isn't a common license, please check its name or set NO_GENERIC_LICENSE." % name)
        if files:
            checksums = ["file://%s;md5=%s" % item for item in sorted(files.items())]
        else:
            lines.append("# No license file has been found, please use the header of a source file.")
            checksums = ["file://${ALIRE_MANIFEST};md5=%s" % bb.utils.md5_file(self.manifest_path)]
        lines.append('LICENSE = "%s"' % value)
        lines.append('LIC_FILES_CHKSUM = "%s"' % ' \\\n                    '.join(checksums))

        position = lines_before.index("##LICENSE_PLACEHOLDER##")
        lines_before[position:position + 1] = lines + [""]
        handled.append(("license", [(value, name, md5) for name, md5 in files.items()]))

    def process(self, srctree, classes, lines_before, lines_after, handled, extravalues):
        if self.manifest is None or "buildsystem" in handled:
            return False

        crate = self.manifest["name"]
        version = alire.manifest.full_version(self.manifest["version"])

        extravalues["PN"] = crate.replace("_", "-")
        extravalues["PV"] = version
        if self.manifest.get("description"):
            extravalues["SUMMARY"] = self.manifest["description"].replace('"', "'")
        if self.manifest.get("website"):
            extravalues["HOMEPAGE"] = self.manifest["website"]

        self._handle_license(srctree, lines_before, handled)

        # The release is known, there is no need for the commit in the version
        def handle_variable(varname, origvalue, op, newlines):
            if varname == "PV":
                return version, None, 0, True
            uri = re.sub(r";branch=[^;]*", "", origvalue)
            return [uri, "file://%s.toml" % crate], None, 11, False

        _, newlines = bb.utils.edit_metadata(lines_before, ["SRC_URI", "PV"], handle_variable)
        lines_before[:] = [line.rstrip("\n") for line in newlines if line.strip() != "# Modify these as desired"]

        copy = os.path.join(tempfile.mkdtemp(prefix="recipetool-alire-"), crate + ".toml")
        shutil.copyfile(self.manifest_path, copy)
        os.chmod(copy, 0o644)
        extravalues.setdefault("extrafiles", {})[crate + ".toml"] = copy

        depends, withs, missing = self._dependencies()
        if depends:
            lines_after.append('DEPENDS = "%s"' % " ".join(depends))
        if withs:
            lines_after.append('ALIRE_GPR_WITHS = "%s"' % " ".join(withs))
        subdir = (self.manifest.get("origin") or {}).get("subdir")
        if subdir:
            lines_after.append('ALIRE_SUBDIR = "%s"' % os.path.normpath(subdir))
        if self.manifest.get("executables"):
            lines_after.append('ALIRE_INSTALL_MODE = "usage"')
        if lines_after and lines_after[-1]:
            lines_after.append("")

        for action in alire.manifest.build_actions(self.manifest):
            logger.warning("The recipe has to implement the %s action: %s",
                           action["type"], " ".join(action.get("command", [])))
        for name, dependency in missing:
            if self.index.find(name):
                logger.warning("There is no recipe for %s, use: recipetool create alire://%s", dependency, name)
            else:
                logger.warning("There is no recipe for %s, set DEPENDS to the recipe for the crate %s", dependency, name)

        classes.append("alire")
        handled.append("buildsystem")
        return True

def register_recipe_handlers(handlers):
    handlers.append((AlireRecipeHandler(), 100))
