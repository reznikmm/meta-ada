# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "Thick Ada binding to zlib"
HOMEPAGE = "https://zlib-ada.sourceforge.net/"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=32c8011884adc66905d5314547136874"

SRC_URI = "git://git.code.sf.net/p/zlib-ada/git;protocol=https;branch=master \
           file://0001-Detect-the-end-of-the-stream-better.patch \
           file://0002-Initialize-In_Last.patch \
           file://zlib_ada.gpr \
           "
SRCREV = "ca39312ba02e84eb15799300ef83607a83402868"
PV = "1.4+git"

UPSTREAM_CHECK_COMMITS = "1"

inherit gprbuild

DEPENDS += "zlib"

ZLIB_ADA_VERSION = "1.4"

do_configure () {
	install -m 0644 ${UNPACKDIR}/zlib_ada.gpr ${S}/
}

do_compile () {
	for type in relocatable static; do
		${GPRBUILD} -XLIBRARY_TYPE=$type -XVERSION=${ZLIB_ADA_VERSION} zlib_ada.gpr
	done
}

do_install () {
	${GPRINSTALL} -XLIBRARY_TYPE=relocatable -XVERSION=${ZLIB_ADA_VERSION} --build-var=LIBRARY_TYPE \
		--build-name=relocatable --ali-subdir=${baselib}/zlib_ada zlib_ada.gpr
	${GPRINSTALL} -XLIBRARY_TYPE=static -XVERSION=${ZLIB_ADA_VERSION} --build-var=LIBRARY_TYPE \
		--build-name=static --lib-subdir=${baselib}/zlib_ada/static --ali-subdir=${baselib}/zlib_ada/static \
		zlib_ada.gpr
	ln -sf libzlib_ada.so.${ZLIB_ADA_VERSION} ${D}${libdir}/libzlib_ada.so
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/zlib_ada"
FILES:${PN}-staticdev += "${libdir}/zlib_ada/static/*.a"
