#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Claude Code (Claude Opus 5.5)
#

# Build crates of Alire, without using alr: the sources and the dependencies are
# those of the recipe. The manifest of the crate comes from the index of Alire
# and is part of the recipe, as the one in the sources can be missing or differ.
#
# "recipetool create alire://<crate>" creates recipes which use this class.

inherit gprbuild

ALIRE_CRATE ?= "${@d.getVar('BPN').replace('-', '_')}"
ALIRE_MANIFEST ?= "${UNPACKDIR}/${ALIRE_CRATE}.toml"

# The directory of the crate in the sources
ALIRE_SUBDIR ?= ""

ALIRE_BUILD_PROFILE ?= "release"

# The project files of the dependencies, imported by the generated project file
ALIRE_GPR_WITHS ?= ""

# Values of configuration variables can be set using
# ALIRE_CONFIGURATION[<variable>] = "<value>"
ALIRE_CONFIGURATION ?= ""

# Libraries are static by default as many crates don't set a usable SONAME
ALIRE_LIBRARY_TYPES ?= "static"

# "dev" for libraries, "usage" to only install executables
ALIRE_INSTALL_MODE ?= "dev"

# Additional options for gprbuild and gprinstall
ALIRE_GPROPTS ?= ""

# Set this if the recipe does what the build actions of the manifest do
ALIRE_IGNORE_ACTIONS ?= "0"

ALIRE_S = "${@os.path.normpath(os.path.join(d.getVar('S'), d.getVar('ALIRE_SUBDIR')))}"
ALIRE_WORKDIR = "${WORKDIR}/alire"

python alire_configure () {
    import shlex
    import alire.manifest

    env = alire.manifest.platform_env(d.getVar("HOST_ARCH"))
    manifest = alire.manifest.resolve(alire.manifest.load_manifest(d.getVar("ALIRE_MANIFEST")), env)

    actions = alire.manifest.build_actions(manifest)
    if actions and not bb.utils.to_boolean(d.getVar("ALIRE_IGNORE_ACTIONS")):
        bb.fatal("The manifest has actions which the recipe has to implement, set ALIRE_IGNORE_ACTIONS to 1 then:\n%s"
                 % "\n".join("%s: %s" % (a["type"], shlex.join(a.get("command", []))) for a in actions))

    overrides = d.getVarFlags("ALIRE_CONFIGURATION") or {}
    overrides = {name: value for name, value in overrides.items() if not name.startswith("_") and name not in ("vardeps", "vardepvalue", "defaultval")}
    try:
        alire.manifest.write_config(manifest, d.getVar("ALIRE_S"), env, d.getVar("ALIRE_BUILD_PROFILE"),
                                    (d.getVar("ALIRE_GPR_WITHS") or "").split(), overrides)
    except alire.manifest.ManifestError as e:
        bb.fatal("%s: %s" % (manifest["name"], e))

    workdir = d.getVar("ALIRE_WORKDIR")
    bb.utils.mkdirhier(workdir)
    with open(os.path.join(workdir, "projects"), "w") as f:
        f.write("\n".join(alire.manifest.project_files(manifest)) + "\n")
    with open(os.path.join(workdir, "options"), "w") as f:
        for name, value in alire.manifest.gpr_externals(manifest).items():
            f.write("-X%s=%s\n" % (name, value))
}
do_configure[prefuncs] += "alire_configure"
alire_configure[vardepvalue] = "${@str(sorted((d.getVarFlags('ALIRE_CONFIGURATION') or {}).items()))}"

alire_do_configure () {
	:
}

alire_do_compile () {
	cd ${ALIRE_S}
	for type in ${ALIRE_LIBRARY_TYPES}; do
		for project in $(cat ${ALIRE_WORKDIR}/projects); do
			${GPRBUILD} $(cat ${ALIRE_WORKDIR}/options) -XLIBRARY_TYPE=$type --subdirs=$type ${ALIRE_GPROPTS} $project
		done
	done
}

alire_do_install () {
	cd ${ALIRE_S}
	for type in ${ALIRE_LIBRARY_TYPES}; do
		for project in $(cat ${ALIRE_WORKDIR}/projects); do
			name=$(basename $project .gpr)
			if [ "${ALIRE_INSTALL_MODE}" = "usage" ]; then
				opts="--mode=usage"
			elif [ "${ALIRE_LIBRARY_TYPES}" = "$type" ]; then
				opts="--no-build-var --lib-subdir=${baselib}/${ALIRE_CRATE}"
			else
				opts="--build-var=LIBRARY_TYPE --build-name=$type --lib-subdir=${baselib}/${ALIRE_CRATE}/$type"
			fi
			${GPRINSTALL} $(cat ${ALIRE_WORKDIR}/options) -XLIBRARY_TYPE=$type --subdirs=$type $opts \
				--install-name=$name ${ALIRE_GPROPTS} $project
		done
	done

	# The names used by gprinstall can be those of types and variables in the
	# original project, which it copies
	for project in ${D}${datadir}/gpr/*.gpr; do
		if [ -e $project ]; then
			sed -i -e 's/\bBUILD_KIND\b/GPRINSTALL_BUILD_KIND/g' -e 's/\bBUILD\b/GPRINSTALL_BUILD/g' $project
		fi
	done
}

EXPORT_FUNCTIONS do_configure do_compile do_install

# The main package is empty if there are only static libraries
DEV_PKG_DEPENDENCY = ""

FILES:${PN}-dev += "${datadir}/gpr ${datadir}/gps ${libdir}/${ALIRE_CRATE}"
FILES:${PN}-doc += "${datadir}/examples"
FILES:${PN}-staticdev += "${libdir}/${ALIRE_CRATE}/*.a ${libdir}/${ALIRE_CRATE}/*/*.a ${libdir}/${ALIRE_CRATE}/*/*/*.a"
