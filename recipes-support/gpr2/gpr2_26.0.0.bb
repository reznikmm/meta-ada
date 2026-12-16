# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "GPR2, the library of GNAT project files"
DESCRIPTION = "Loads and analyses GNAT project files, with the knowledge base of gprconfig embedded; Libadalang \
and GNATdoc use it."
HOMEPAGE = "https://github.com/AdaCore/gpr"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE-lib;md5=8da95190912959533be33a3d1b1237f0"

SRC_URI = "git://github.com/AdaCore/gpr.git;protocol=https;branch=26.0;tag=v${PV};name=gpr;destsuffix=gpr \
           git://github.com/AdaCore/gprconfig_kb.git;protocol=https;branch=master;tag=v${PV};name=kb;destsuffix=gprconfig_kb \
           "
SRCREV_gpr = "b0225564392bf32df832aa3600d87e76000a1102"
SRCREV_kb = "72c8aca4324a736a434d985ba1d02f5665e33355"
SRCREV_FORMAT = "gpr"

S = "${UNPACKDIR}/gpr"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "gnatcoll-bindings gnatcoll-core xmlada"

GPR2_OPTS = "-XGPR2_BUILD=release -XLIBRARY_TYPE=static"

do_configure[noexec] = "1"

do_compile () {
	oe_runmake GPR2KBDIR=${UNPACKDIR}/gprconfig_kb/db .build/kb/gpr2-kb-embedded.ads .build/kb/gpr2-kb-embedded.adb
	${GPRBUILD} ${GPR2_OPTS} gpr2.gpr
}

do_install () {
	${GPRINSTALL} ${GPR2_OPTS} --install-name=gpr2 gpr2.gpr
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
