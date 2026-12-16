# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "GNATdoc, the documentation generator of GNAT"
DESCRIPTION = "Generates HTML documentation of Ada projects from the comments of their specs, with the tags \
@param, @return and @exception, on the build host."
HOMEPAGE = "https://github.com/AdaCore/gnatdoc"
LICENSE = "GPL-3.0-or-later AND GPL-3.0-or-later WITH GCC-exception-3.1 AND Apache-2.0 WITH LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE;md5=4e6aaa37c2aace4676a0e1691feece4b \
                    file://LICENSE.GPL-3.0-OR-LATER;md5=968be3ecf16deed4421a739a8e1fb9f5 \
                    file://LICENSE.GCC-EXCEPTION-3.1;md5=4a64e3fe2a88dd6e91c82731c8b7f133 \
                    file://LICENSE.APACHE-2.0;md5=e004023bdabb7c1804366657c9a40e5a \
                    file://LICENSE.LLVM-EXCEPTION;md5=d2019bb38e504c3d11d050688d69aa7d"

SRC_URI = "git://github.com/AdaCore/gnatdoc.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "04606c2152636ca2125047e3db701b50ed356cd4"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit native gprbuild

DEPENDS += "gpr2-native libadalang-native markdown-native vss-extra-native vss-text-native xmlada-native"

GNATDOC_OPTS = "-XLIBRARY_TYPE=static"

do_configure[noexec] = "1"

do_compile () {
	${GPRBUILD} ${GNATDOC_OPTS} gnat/gnatdoc.gpr
}

do_install () {
	${GPRINSTALL} ${GNATDOC_OPTS} --mode=usage --no-project gnat/gnatdoc.gpr
}
