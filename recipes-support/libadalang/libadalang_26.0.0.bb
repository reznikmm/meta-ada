# AI-Generated: written with Devin (Claude Opus 5.5)

SUMMARY = "Libadalang, a library to parse and analyse Ada code"
DESCRIPTION = "Parses Ada sources and resolves their names and types, for tools such as GNATdoc. The release \
tarball carries the sources which Langkit generates."
HOMEPAGE = "https://github.com/AdaCore/libadalang"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://src/libadalang.ads;beginline=1;endline=4;md5=f5db218b65ab1e9ab6d98f973ce125b5"

SRC_URI = "https://github.com/AdaCore/libadalang/releases/download/v${PV}/libadalang-${PV}.tar.gz"
SRC_URI[sha256sum] = "c12f228f6500a87272cf34367d72c6f8e10bc19618dcc2ab91478e84463f2972"

UPSTREAM_CHECK_URI = "https://github.com/AdaCore/libadalang/releases"
UPSTREAM_CHECK_REGEX = "releases/tag/v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

DEPENDS += "gnatcoll-bindings gnatcoll-core gpr2 langkit-support prettier-ada"

LIBADALANG_OPTS = "-XLIBRARY_TYPE=static -XLIBADALANG_BUILD_MODE=prod"

do_configure[noexec] = "1"

do_compile () {
	${GPRBUILD} ${LIBADALANG_OPTS} libadalang.gpr -cargs:Ada -fno-lto -largs -fno-lto
}

do_install () {
	${GPRINSTALL} ${LIBADALANG_OPTS} --install-name=libadalang libadalang.gpr
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/*"
ALLOW_EMPTY:${PN} = "1"

BBCLASSEXTEND = "native"
