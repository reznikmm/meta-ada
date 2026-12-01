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
from oeqa.core.decorator.data import skipIfNotDataVar
from oeqa.utils.commands import bitbake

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
