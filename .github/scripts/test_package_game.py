"""Metadata and module-selection regressions for the packaging helper."""

from pathlib import Path
import tempfile
import unittest
import zipfile

from package_game import application_version, archive_label, host_target, javafx_modules


class PackagingTests(unittest.TestCase):
    def test_windows_host(self):
        self.assertEqual("windows-x64", host_target("Windows", "AMD64"))

    def test_mac_hosts(self):
        self.assertEqual("macos-arm64", host_target("Darwin", "arm64"))
        self.assertEqual("macos-x64", host_target("Darwin", "x86_64"))

    def test_unsupported_host(self):
        with self.assertRaises(ValueError):
            host_target("Linux", "x86_64")
        with self.assertRaises(ValueError):
            host_target("Windows", "ARM64")

    def test_version_tags_override_maven_snapshot(self):
        self.assertEqual("1.2.3", application_version("v1.2.3", "0.1.0-SNAPSHOT"))
        self.assertEqual("1.2.3", application_version("1.2.3-rc.1", "0.1.0-SNAPSHOT"))

    def test_milestone_and_validation_labels_use_maven_version(self):
        self.assertEqual("1.1.0", application_version("M05", "0.1.0-SNAPSHOT"))
        self.assertEqual("1.1.0", application_version("develop", "0.1.0-SNAPSHOT"))

    def test_zero_major_and_leading_zeroes_use_valid_native_metadata(self):
        self.assertEqual("1.2.3", application_version("v0.02.03", "0.1.0-SNAPSHOT"))

    def test_invalid_maven_version_fails_explicitly(self):
        with self.assertRaises(ValueError):
            application_version("M05", "unknown")

    def test_archive_labels_cannot_be_paths_or_shell_options(self):
        self.assertEqual("release-v1.2.3", archive_label("release/v1.2.3"))
        self.assertEqual("build", archive_label("../../"))
        self.assertEqual("x" * 80, archive_label("x" * 200))

    @staticmethod
    def jar(directory, name, modular):
        path = directory / name
        with zipfile.ZipFile(path, "w") as jar:
            jar.writestr("module-info.class" if modular else "META-INF/MANIFEST.MF", b"fixture")
        return path

    def test_only_native_modules_are_used_not_wrapper_jars(self):
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            expected = []
            for module in ("base", "graphics", "controls", "media"):
                self.jar(directory, f"javafx-{module}-26.0.2.jar", False)
                expected.append(self.jar(directory, f"javafx-{module}-26.0.2-mac-aarch64.jar", True))
            self.assertEqual(sorted(expected), javafx_modules(directory))

    def test_incomplete_and_duplicate_modules_fail(self):
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            with self.assertRaises(ValueError):
                javafx_modules(directory)
            for module in ("base", "graphics", "controls", "media"):
                self.jar(directory, f"javafx-{module}-26.0.2-win.jar", True)
            self.jar(directory, "javafx-media-26.0.2-mac.jar", True)
            with self.assertRaises(ValueError):
                javafx_modules(directory)


if __name__ == "__main__":
    unittest.main()
