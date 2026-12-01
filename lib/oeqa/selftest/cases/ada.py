#
# Copyright OpenEmbedded Contributors
#
# SPDX-License-Identifier: MIT
#
# AI-Generated: written with Claude Code (Claude Opus 5.5)
#

import shutil
import unittest
from oeqa.selftest.case import OESelftestTestCase
from oeqa.core.decorator import OETestTag
from oeqa.core.decorator.data import skipIfNotDataVar, skipIfNotQemu
from oeqa.utils.commands import bitbake, runqemu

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
