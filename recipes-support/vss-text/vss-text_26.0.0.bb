# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "VSS, Unicode text handling for Ada"
DESCRIPTION = "The text, string and character handling of VSS (Virtual String System)."
HOMEPAGE = "https://github.com/AdaCore/vss-text"
LICENSE = "Apache-2.0-with-LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=6a387e224e5e48470963e4003803d9c2"

SRC_URI = "git://github.com/AdaCore/vss-text.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "01c9adfef0efda9589fa544115628e28e26767b3"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

VSS_TEXT_OPTS = "-XLIBRARY_TYPE=static"
VSS_TEXT_PROJECTS = "gnat/vss_text.gpr"

do_configure[noexec] = "1"

do_compile () {
	for project in ${VSS_TEXT_PROJECTS}; do
		${GPRBUILD} ${VSS_TEXT_OPTS} $project
	done
}

do_install () {
	for project in ${VSS_TEXT_PROJECTS}; do
		${GPRINSTALL} -r ${VSS_TEXT_OPTS} $project
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
