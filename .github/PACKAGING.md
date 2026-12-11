# Tagged game packaging

`workflows/package-game.yml` builds portable, self-contained ZIPs with JDK 26, JavaFX and the game resources. Players do not need a separate Java installation.

| Target | Runner | ZIP contents |
| --- | --- | --- |
| Windows x64 | windows-2025 | Pong/Pong.exe and its app/runtime directories |
| macOS Apple Silicon | macos-15 | Pong.app |
| macOS Intel | macos-15-intel | Pong.app |

## Triggers and publication

- Any pushed tag triggers the workflow, including milestone tags such as `M05` and version tags such as `v1.2.3`. Tag path filters are not applied by GitHub Actions.
- A tagged commit must already belong to `main`; the source gate rejects an unmerged development commit before packaging/publication.
- The workflow runs the full JUnit suite and packaging-helper tests, then builds all three native targets. Each ZIP is extracted into a path containing spaces and checked with its own bundled Java/JavaFX, real MAIN view, resources and isolated user-data storage.
- Only a successful tagged run publishes a Release. It creates the Release as a draft with all three ZIPs and `SHA256SUMS.txt`, then publishes it. Existing releases are not overwritten; a failed publication that leaves a draft needs that draft inspected before retrying.
- Changes to this workflow, its scripts or the Maven configuration on `develop` run build-only validation and upload Actions artifacts for 14 days. No Release is created.
- `workflow_dispatch` provides the same build-only validation on a selected branch. GitHub makes manual dispatch available after the workflow exists on the default branch; until then, the development push trigger provides the validation path.

Merge the accepted stage into `main`, wait for its CI, and only then push the intended release tag. Creating a branch or pushing an ordinary development change does not publish a game.

## Release checks

1. After pushing the intended tag, confirm the tagged workflow succeeds and the Release contains all three platform ZIPs and `SHA256SUMS.txt`.
2. Download the appropriate ZIP and compare its SHA-256 digest with the published checksum before opening the game.
3. Retain the workflow logs and Release assets as the release-operation record. These checks do not require a follow-up test-plan or MR documentation commit.

## Launcher and version metadata

The native launcher embeds `-Dpong.packaged=true`, resolves the linked JavaFX modules and enables their native access. The package includes its Java runtime, fonts and their OFL notices, translated help, CSS and all nine sound assets. The CI smoke driver and its test data are not shipped.

History and preferences use the Windows/macOS user-data paths selected by `DataFiles`; the development `pong/data` directory is not copied into an image. An explicit `pong.dataDir` still wins. No development-save migration is performed.

For `v1.2.3`-style tags the numeric portion supplies native application metadata. Milestone/development labels use the Maven version without `-SNAPSHOT`. macOS requires a positive first version component, so a zero major is mapped to one in native bundle metadata only (currently `0.1.0-SNAPSHOT` becomes `1.1.0`). The tag and ZIP label are unchanged.

The initial packages are portable app images, not installers. They are not developer-signed/notarized and may require OS security confirmation; managed-device policies may block them. Signing/notarization requires separate credentials and configuration.

## Local reproduction

Select JDK 26 as `JAVA_HOME`. From `pong/`, run:

```sh
mvn -B clean compile org.apache.maven.plugins:maven-dependency-plugin:3.9.0:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/package-dependencies
```

From the repository root, run Python 3.9 or later with the target matching the host:

```sh
python .github/scripts/package_game.py --label local --target macos-arm64
python -B -m unittest discover -s .github/scripts -p 'test_*.py' -v
```

Use `macos-x64` or `windows-x64` on those hosts. ZIPs are written to ignored `pong/target/distributions/`; `--output` can select an external directory. Tests use temporary storage and close their own JavaFX window. This is a startup/resource/persistence smoke test, not a replacement for gameplay and physical audiovisual acceptance.

## Tool references

- [JDK 26 jpackage](https://docs.oracle.com/en/java/javase/26/docs/specs/man/jpackage.html): self-contained images, native build platforms and embedded JVM options.
- [GitHub-hosted runners](https://docs.github.com/en/actions/reference/runners/github-hosted-runners): Windows x64 and macOS Intel/ARM labels.
- [Workflow events](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows): tag pushes and manual dispatch.
