"""Build and verify a self-contained game ZIP using the current host's JDK 26."""

import argparse
import os
from pathlib import Path
import platform
import re
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[2]
MODULES = "javafx.controls,javafx.media"
MAIN_CLASS = "org.comp2059.pong.fx.FxPongApplication"


def host_target(system, machine):
    targets = {("Windows", "amd64"): "windows-x64",
               ("Windows", "x86_64"): "windows-x64",
               ("Darwin", "arm64"): "macos-arm64",
               ("Darwin", "aarch64"): "macos-arm64",
               ("Darwin", "x86_64"): "macos-x64"}
    try:
        return targets[(system, machine.lower())]
    except KeyError as error:
        raise ValueError(f"Unsupported packaging host: {system}/{machine}") from error


def application_version(label, pom_version):
    # Milestone tags use the Maven version; v1.2.3-style tags supply the app version.
    tag = re.fullmatch(r"v?(\d+\.\d+\.\d+)(?:[-+][A-Za-z0-9.-]+)?", label)
    version = tag.group(1) if tag else pom_version.removesuffix("-SNAPSHOT")
    if not re.fullmatch(r"\d+\.\d+\.\d+", version):
        raise ValueError(f"Expected a three-part numeric application version: {version}")
    major, minor, patch = (int(part) for part in version.split("."))
    # macOS jpackage requires a positive first component; the release tag stays unchanged.
    return f"{max(1, major)}.{minor}.{patch}"


def archive_label(label):
    value = re.sub(r"[^A-Za-z0-9._-]+", "-", label).strip(".-")
    return value[:80] or "build"


def javafx_modules(dependencies):
    modules = []
    for path in sorted(dependencies.glob("*.jar")):
        with zipfile.ZipFile(path) as jar:
            if "module-info.class" in jar.namelist():
                modules.append(path)
    expected = {"javafx-base", "javafx-graphics", "javafx-controls", "javafx-media"}
    found = {re.split(r"-\d", path.name, maxsplit=1)[0] for path in modules}
    if found != expected or len(modules) != 4:
        raise ValueError(f"Expected exactly four native JavaFX modules: {modules}")
    return modules


def run(arguments, **kwargs):
    print("RUN", subprocess.list2cmdline([str(arg) for arg in arguments]), flush=True)
    subprocess.run([str(arg) for arg in arguments], check=True, **kwargs)


def smoke_check(image, target, jdk, modules):
    mac = target.startswith("macos-")
    app = image / ("Contents/app" if mac else "app")
    java = image / ("Contents/runtime/Contents/Home/bin/java" if mac else "runtime/bin/java.exe")
    cfg = (app / "Pong.cfg").read_text(encoding="utf-8")
    options = [line.split("=", 1)[1] for line in cfg.splitlines()
               if line.startswith("java-options=")]
    if "-Dpong.packaged=true" not in options:
        raise ValueError("The native launcher must enable packaged user storage")
    with tempfile.TemporaryDirectory(prefix="pong package smoke ") as tmp:
        tmp = Path(tmp)
        classes = tmp / "classes"
        classes.mkdir()
        module_path = os.pathsep.join(str(path) for path in modules)
        run([jdk / "bin/javac", "-encoding", "UTF-8", "--module-path", module_path,
             "--add-modules", MODULES, "-cp", app / "pong.jar", "-d", classes,
             ROOT / ".github/scripts/PackageSmoke.java"])
        home = tmp / "home"
        home.mkdir()
        env = os.environ.copy()
        env["LOCALAPPDATA"] = str(tmp / "Local AppData")
        expected = (home / "Library/Application Support/Pong" if mac
                    else Path(env["LOCALAPPDATA"]) / "Pong")
        run([java, *options, f"-Duser.home={home}", "-cp",
             os.pathsep.join((str(classes), str(app / "pong.jar"))),
             "org.comp2059.pong.fx.PackageSmoke", expected],
            cwd=tmp, env=env, timeout=60)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--label", required=True, help="Tag or development validation label")
    parser.add_argument("--target", required=True,
                        choices=("windows-x64", "macos-arm64", "macos-x64"))
    parser.add_argument("--output", type=Path, default=ROOT / "pong/target/distributions")
    args = parser.parse_args()
    actual = host_target(platform.system(), platform.machine())
    if args.target != actual:
        parser.error(f"Requested {args.target}, but the host is {actual}")
    jdk = Path(os.environ["JAVA_HOME"])
    pong = ROOT / "pong"
    pom = ET.parse(pong / "pom.xml").getroot()
    version = application_version(args.label, pom.findtext("{*}version"))
    modules = javafx_modules(pong / "target/package-dependencies")
    work = pong / "target/packaging"
    if work.exists():
        shutil.rmtree(work)
    inputs = work / "input"
    inputs.mkdir(parents=True)
    run([jdk / "bin/jar", "--create", "--file", inputs / "pong.jar",
         "-C", pong / "target/classes", "."])
    run([jdk / "bin/jpackage", "--type", "app-image", "--name", "Pong",
         "--app-version", version, "--vendor", "Yiwei Zhang and Zihui Zeng",
         "--input", inputs, "--main-jar", "pong.jar", "--main-class", MAIN_CLASS,
         "--module-path", os.pathsep.join(str(path) for path in modules),
         "--add-modules", MODULES,
         "--java-options", f"--add-modules={MODULES}",
         "--java-options", "--enable-native-access=javafx.graphics,javafx.media",
         "--java-options", "-Dpong.packaged=true",
         "--jlink-options", "--strip-debug --no-man-pages --no-header-files",
         "--dest", work / "image"])
    mac = actual.startswith("macos-")
    image = work / "image" / ("Pong.app" if mac else "Pong")
    args.output.mkdir(parents=True, exist_ok=True)
    archive = args.output.resolve() / f"Pong-{archive_label(args.label)}-{actual}.zip"
    if mac:
        run(["ditto", "-c", "-k", "--sequesterRsrc", "--keepParent", image, archive])
    else:
        shutil.make_archive(str(archive.with_suffix("")), "zip", image.parent, image.name)
    # Check the actual archive, after extraction away from both Maven and the build image.
    with tempfile.TemporaryDirectory(prefix="pong extracted game ") as extracted:
        extracted = Path(extracted)
        if mac:
            run(["ditto", "-x", "-k", archive, extracted])
        else:
            with zipfile.ZipFile(archive) as zipped:
                zipped.extractall(extracted)
        smoke_check(extracted / image.name, actual, jdk, modules)
    print(f"PACKAGE_VERIFIED {archive}", flush=True)


if __name__ == "__main__":
    main()
