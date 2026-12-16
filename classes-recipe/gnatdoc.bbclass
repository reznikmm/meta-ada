#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Devin (Claude Opus 5.5)
#

# Generate the documentation of the Ada projects of a recipe with GNATdoc, from
# the comments of their specs, into ${DEPLOY_DIR}/gnatdoc/${PN}/<project>:
#
#   bitbake <recipe> -c gnatdoc
#
# GNATDOC_PROJECTS lists the project files, relative to ${S}; GNATDOC_OPTS the
# scenario variables which they need, as -X<name>=<value>.

inherit gprbuild

GNATDOC_PROJECTS ?= ""
GNATDOC_OPTS ?= ""
GNATDOC_STYLE ?= "trailing"
GNATDOC_GENERATE ?= "public"
GNATDOC_OUTDIR = "${WORKDIR}/gnatdoc"

do_gnatdoc () {
	rm -rf ${GNATDOC_OUTDIR}
	for project in ${GNATDOC_PROJECTS}; do
		gnatdoc --style=${GNATDOC_STYLE} --generate=${GNATDOC_GENERATE} ${GNATDOC_OPTS} \
			-O ${GNATDOC_OUTDIR}/$(basename $project .gpr) -P $project
	done
}
do_gnatdoc[dirs] = "${S}"
do_gnatdoc[depends] += "gnatdoc-native:do_populate_sysroot"
do_gnatdoc[sstate-inputdirs] = "${GNATDOC_OUTDIR}"
do_gnatdoc[sstate-outputdirs] = "${DEPLOY_DIR}/gnatdoc/${PN}"
do_gnatdoc[cleandirs] = "${GNATDOC_OUTDIR}"
addtask gnatdoc after do_compile

SSTATETASKS += "do_gnatdoc"

python do_gnatdoc_setscene () {
    sstate_setscene(d)
}
addtask do_gnatdoc_setscene
