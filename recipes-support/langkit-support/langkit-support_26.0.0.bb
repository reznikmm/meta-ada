# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "Support library of the parsers which Langkit generates"
DESCRIPTION = "The runtime of Langkit's generated libraries, which Libadalang needs."
HOMEPAGE = "https://github.com/AdaCore/langkit"
LICENSE = "Apache-2.0 WITH LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=e3072fe7273f9f9bd1bd692d8aaa4c02"

SRC_URI = "git://github.com/AdaCore/langkit.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "a628a75d0d932fb8580493c81ad2c1c676557ffa"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "adasat gnatcoll-bindings gnatcoll-core prettier-ada"

LANGKIT_SUPPORT_OPTS = "-XLIBRARY_TYPE=static -XLANGKIT_SUPPORT_BUILD_MODE=prod"

do_configure[noexec] = "1"

do_compile () {
	${GPRBUILD} ${LANGKIT_SUPPORT_OPTS} langkit/support/langkit_support.gpr -cargs:Ada -fno-lto -largs -fno-lto
}

do_install () {
	${GPRINSTALL} ${LANGKIT_SUPPORT_OPTS} --install-name=langkit_support langkit/support/langkit_support.gpr
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
