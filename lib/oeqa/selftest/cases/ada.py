#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Claude Code (Claude Opus 5.5)
#

import os
import shutil
import tempfile
import unittest
from oeqa.selftest.case import OESelftestTestCase
from oeqa.core.decorator import OETestTag
from oeqa.core.decorator.data import skipIfNotDataVar, skipIfNotQemu
from oeqa.utils.commands import bitbake, runCmd, runqemu

def skipIfNoGnat():
    if not all(shutil.which(tool) for tool in ('gnatbind', 'gnatlink', 'gnatls', 'gnatmake')):
        return unittest.skip("GNAT not installed")
    return lambda f: f

class AdaToolchain(OESelftestTestCase):

    @skipIfNoGnat()
    @skipIfNotDataVar("TCLIBC", "glibc", "The Ada runtime needs glibc")
    def test_toolchain_ada(self):
        """
        Test that Ada works by building a Hello, World binary and a library.
        """

        features = 'ADA:forcevariable = ",ada"\n'
        self.write_config(features)
        bitbake('ada-helloworld ada-xmlada')

    @skipIfNoGnat()
    @skipIfNotDataVar("TCLIBC", "glibc", "The Ada runtime needs glibc")
    def test_toolchain_ada_vendor_lib64(self):
        """
        Test that Ada works with a vendor other than the default and lib64.
        """

        features = 'ADA:forcevariable = ",ada"\n'
        features += 'TARGET_VENDOR = "-selftest"\n'
        features += 'baselib = "lib64"\n'
        self.write_config(features)
        bitbake('ada-helloworld ada-xmlada')

    @skipIfNoGnat()
    @skipIfNotDataVar("TCLIBC", "glibc", "The Ada runtime needs glibc")
    @skipIfNotQemu()
    @OETestTag("runqemu")
    def test_aws_ping_pong(self):
        """
        Test that a client and a server which use the Ada Web Server can talk to
        each other on the target.
        """

        features = 'ADA:forcevariable = ",ada"\n'
        features += 'IMAGE_INSTALL:append:pn-core-image-minimal = " ada-aws"\n'
        self.write_config(features)
        bitbake('core-image-minimal')

        with runqemu('core-image-minimal', ssh=False, runqemuparams='nographic slirp') as qemu:
            status, output = qemu.run_serial('aws-pong > /tmp/aws-pong.log 2>&1 &')
            self.assertEqual(status, 1, msg=output)

            # run_serial returns 1 if the command succeeds
            status, output = qemu.run_serial('aws-ping', timeout=120)
            _, log = qemu.run_serial('cat /tmp/aws-pong.log')
            self.assertEqual(status, 1, msg='%s\nServer:\n%s' % (output, log))
            self.assertIn('pong', output)

    @skipIfNoGnat()
    @skipIfNotDataVar("TCLIBC", "glibc", "The Ada runtime needs glibc")
    def test_alire_recipetool(self):
        """
        Test that the recipes which recipetool creates for crates of Alire build,
        and that a program can be linked with them.
        """

        recipes = tempfile.mkdtemp(prefix='alire-', dir=self.builddir)
        self.track_for_cleanup(recipes)

        features = 'ADA:forcevariable = ",ada"\n'
        features += 'BBFILES += "%s/*.bb"\n' % recipes
        self.write_config(features)

        files = os.path.join(recipes, 'alire-test')
        os.mkdir(files)
        with open(os.path.join(files, 'alire_test.gpr'), 'w') as f:
            f.write('with "hmac";\n'
                    'project Alire_Test is\n'
                    '   for Object_Dir use "obj";\n'
                    '   for Exec_Dir use ".";\n'
                    '   for Main use ("alire_test.adb");\n'
                    'end Alire_Test;\n')
        with open(os.path.join(files, 'alire_test.adb'), 'w') as f:
            # The expected value is the first bytes of the HMAC
            f.write('with Ada.Streams; use Ada.Streams;\n'
                    'with Ada.Text_IO;\n'
                    'with HMAC;\n'
                    'procedure Alire_Test is\n'
                    '   Result : constant Stream_Element_Array := HMAC.HMAC_SHA_256.HMAC\n'
                    '     ("key", "The quick brown fox jumps over the lazy dog");\n'
                    'begin\n'
                    "   if Result (Result'First .. Result'First + 3) /= (16#F7#, 16#BC#, 16#83#, 16#F4#) then\n"
                    '      raise Program_Error;\n'
                    '   end if;\n'
                    '   Ada.Text_IO.Put_Line ("alire works");\n'
                    'end Alire_Test;\n')
        with open(os.path.join(recipes, 'alire-test.bb'), 'w') as f:
            f.write('LICENSE = "MIT"\n'
                    'LIC_FILES_CHKSUM = "file://${COREBASE}/meta/COPYING.MIT;md5=3da9cfbcb788c80a0384361b4de20420"\n'
                    'SRC_URI = "file://alire_test.gpr file://alire_test.adb"\n'
                    'S = "${UNPACKDIR}"\n'
                    'DEPENDS = "hmac"\n'
                    'inherit gprbuild\n'
                    'do_compile() {\n'
                    '    ${GPRBUILD} alire_test.gpr\n'
                    '}\n'
                    'do_install() {\n'
                    '    ${GPRINSTALL} --mode=usage alire_test.gpr\n'
                    '}\n')

        # This has to come last, recipetool removes the directory if it's empty
        for crate in ('sha1', 'sha2', 'hmac'):
            runCmd('recipetool create -o %s/ alire://%s' % (recipes, crate))

        bitbake('alire-test')
