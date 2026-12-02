# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Unit testing framework for Ada"
DESCRIPTION = "AUnit is a framework for writing and running unit tests of Ada code, in the style of xUnit."
HOMEPAGE = "https://github.com/AdaCore/aunit"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=fe60d87048567d4fe8c8a0ed2448bcc8"

SRC_URI = "git://github.com/AdaCore/aunit.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "cb7458f1a7f193e72526cb6bdd1a9a82ccfdd3f7"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

# AUnit only builds a static library
AUNIT_OPTS = "-XAUNIT_BUILD_MODE=Install -XAUNIT_RUNTIME=full -XAUNIT_PLATFORM=${HOST_SYS}"

do_configure[noexec] = "1"

do_compile () {
	${GPRBUILD} ${AUNIT_OPTS} lib/gnat/aunit.gpr
}

do_install () {
	${GPRINSTALL} ${AUNIT_OPTS} --lib-subdir=${baselib}/aunit --no-build-var lib/gnat/aunit.gpr
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/aunit ${datadir}/gps"
FILES:${PN}-staticdev += "${libdir}/aunit/*.a"
FILES:${PN}-doc += "${datadir}/examples"

ALLOW_EMPTY:${PN} = "1"
