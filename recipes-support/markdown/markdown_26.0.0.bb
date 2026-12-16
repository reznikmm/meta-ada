# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "Markdown parser for Ada"
DESCRIPTION = "AdaCore's CommonMark parser, which GNATdoc uses."
HOMEPAGE = "https://github.com/AdaCore/markdown"
LICENSE = "Apache-2.0-with-LLVM-exception"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=9b671206428584a8e65b0025380ef4e7"

SRC_URI = "git://github.com/AdaCore/markdown.git;protocol=https;branch=26.0;tag=v${PV}"
SRCREV = "f136af2505b641223b6aa90308167f239f764169"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "vss-extra vss-text"

MARKDOWN_OPTS = "-XLIBRARY_TYPE=static -XBUILD_MODE=prod"
MARKDOWN_PROJECTS = "gnat/markdown.gpr"

do_configure[noexec] = "1"

do_compile () {
	for project in ${MARKDOWN_PROJECTS}; do
		${GPRBUILD} ${MARKDOWN_OPTS} $project
	done
}

do_install () {
	for project in ${MARKDOWN_PROJECTS}; do
		${GPRINSTALL} -r ${MARKDOWN_OPTS} $project
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
