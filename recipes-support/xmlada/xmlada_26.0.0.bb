# AI-Generated: written with Claude Code (Claude Opus 5.5)

SUMMARY = "XML processing library for Ada"
DESCRIPTION = "XML/Ada includes support for parsing XML with SAX and DOM, for XML schemas and Unicode."
HOMEPAGE = "https://github.com/AdaCore/xmlada"
LICENSE = "GPL-3.0-or-later WITH GCC-exception-3.1"
LIC_FILES_CHKSUM = "file://COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
                    file://COPYING.RUNTIME;md5=7468d2c379a2467ed99978196b45e152"

SRC_URI = "git://github.com/AdaCore/xmlada.git;protocol=https;branch=master;tag=v${PV}"
SRCREV = "5e5b761eb827f458efd2043a5e9ab03e1a614720"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

inherit gprbuild

XMLADA_OPTS = "-XXMLADA_BUILD_MODE=Production"
XMLADA_TYPES = "static relocatable"
XMLADA_TYPES:class-native = "static"

do_configure () {
	./configure --prefix=${prefix} --build=${BUILD_SYS} --host=${HOST_SYS} --target=${TARGET_SYS} --enable-shared

	# The version is used for the SONAME but doesn't get updated
	sed -i -e 's/Version := ".*";/Version := "${PV}";/' xmlada_shared.gpr
}

do_compile () {
	for type in ${XMLADA_TYPES}; do
		${GPRBUILD} -m -XLIBRARY_TYPE=$type ${XMLADA_OPTS} xmlada.gpr
	done
}

do_install () {
	for type in ${XMLADA_TYPES}; do
		${GPRINSTALL} -XLIBRARY_TYPE=$type ${XMLADA_OPTS} \
			--lib-subdir=${baselib}/xmlada/$type \
			--install-name=xmlada --build-var=LIBRARY_TYPE --build-var=XMLADA_BUILD \
			--build-name=$type xmlada.gpr
	done

	# Only links to the shared libraries get installed in libdir, swap them
	for lib in ${D}${libdir}/xmlada/relocatable/xmlada/*.so.${PV}; do
		[ -e $lib ] || continue
		name=$(basename $lib)
		mv -f $lib ${D}${libdir}/$name
		ln -sr ${D}${libdir}/$name $lib
		ln -sf $name ${D}${libdir}/${name%.${PV}}
	done
}

FILES:${PN}-dev += "${datadir}/gpr ${libdir}/xmlada"
FILES:${PN}-staticdev += "${libdir}/xmlada/static/xmlada/*.a"
FILES:${PN}-doc += "${datadir}/examples"

BBCLASSEXTEND = "native"
