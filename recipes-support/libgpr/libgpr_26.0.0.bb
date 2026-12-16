# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "Library of GNAT project files of GPRbuild"
DESCRIPTION = "The project file library of GPRbuild, which gnatcoll_projects and with it Libadalang need."
HOMEPAGE = "https://github.com/AdaCore/gprbuild"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=8cede8e16f1bb02523484d6b7d79df6b"

SRC_URI = "git://github.com/AdaCore/gprbuild.git;protocol=https;branch=master;tag=v${PV}"
SRCREV = "bdfb879cf03643ec8e48a09ce07b08c4a6ff0263"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "xmlada"

LIBGPR_OPTS = "-XLIBRARY_TYPE=static -XBUILD=production"

do_configure[noexec] = "1"

do_compile () {
	${GPRBUILD} ${LIBGPR_OPTS} gpr/gpr.gpr
}

do_install () {
	${GPRINSTALL} ${LIBGPR_OPTS} --install-name=gpr gpr/gpr.gpr
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
