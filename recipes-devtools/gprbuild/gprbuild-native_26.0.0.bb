# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Project based build tool for Ada and other languages"
HOMEPAGE = "https://github.com/AdaCore/gprbuild"
DESCRIPTION = "GPRbuild automates the construction of multi-language systems which are \
described by GNAT project files. It replaces the project support of gnatmake."
LICENSE = "GPL-3.0-or-later AND GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=8cede8e16f1bb02523484d6b7d79df6b"

# gprbuild uses XML/Ada, which needs gprbuild to build. Build it from the source
# of XML/Ada, along with the knowledge base of gprconfig, to break the cycle.
SRC_URI = "git://github.com/AdaCore/gprbuild.git;protocol=https;branch=master;tag=v${PV};name=gprbuild \
           git://github.com/AdaCore/xmlada.git;protocol=https;branch=master;tag=v${PV};name=xmlada;destsuffix=xmlada \
           git://github.com/AdaCore/gprconfig_kb.git;protocol=https;branch=master;tag=v${PV};name=kb;destsuffix=gprconfig_kb \
           file://0001-Fix-generic-formal-parameter-used-outside-of-instance.patch \
           file://oe.cgpr \
           "
SRCREV_gprbuild = "bdfb879cf03643ec8e48a09ce07b08c4a6ff0263"
SRCREV_xmlada = "5e5b761eb827f458efd2043a5e9ab03e1a614720"
SRCREV_kb = "72c8aca4324a736a434d985ba1d02f5665e33355"
SRCREV_FORMAT = "gprbuild"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit native

# There is no Ada front end for clang, and it has options which GCC rejects
TOOLCHAIN = "gcc"
TOOLCHAIN_NATIVE = "gcc"

DEPENDS = "gnat-native"
EXTRANATIVEPATH += "gnat-native"

# The clean target needs gprclean
CLEANBROKEN = "1"

do_compile () {
	export CFLAGS="${SELECTED_OPTIMIZATION}"
	export GNATMAKEFLAGS="${@oe.utils.parallel_make_argument(d, '-j%d')} -R -largs ${BUILD_LDFLAGS}"
	CC=gcc ./bootstrap.sh --build \
		--with-xmlada=${UNPACKDIR}/xmlada --with-kb=${UNPACKDIR}/gprconfig_kb
}

do_install () {
	DESTDIR=${D} ./bootstrap.sh --install --prefix=${prefix} --bindir=/bin \
		--libexecdir=/libexec --datarootdir=/share --with-kb=${UNPACKDIR}/gprconfig_kb
	install -m 0644 ${UNPACKDIR}/oe.cgpr ${D}${datadir}/gpr/
}

python () {
    if "ada" not in (d.getVar("ADA") or ""):
        raise bb.parse.SkipRecipe("Ada support needs to be enabled in the compiler")
}
