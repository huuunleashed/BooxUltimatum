[All guides](README.md) · [Contributing](../CONTRIBUTING.md) · [Release process](../AGENTS.md)

# Build and test

Use JDK 21 and Android SDK platform 36. The Gradle wrapper and dependency versions are pinned in the repository. Run the commands from the project root.

```powershell
.\gradlew.bat testDebugUnitTest :nib-engine:test
.\gradlew.bat assembleRelease lintRelease
python tools/dev/prose_wrap.py
python tools/dev/check_words.py
python tools/dev/check_translations.py
python tools/dev/device_matrix.py --check
python -m unittest discover -s tools/dev -p "test_*.py"
```

On macOS or Linux, use `./gradlew` and `python3`. For a smaller local check, run `:hub:testDebugUnitTest :hub:assembleRelease --max-workers=2 --no-parallel`.

## Choose a build

| Build | Where it comes from | What to expect |
| --- | --- | --- |
| Public preview | [Releases](https://github.com/huuunleashed/BooxUltimatum/releases) | Signed with the project key. Updates in place. |
| Test build | A release tagged `test-hub-…` or `test-nib-…` | Signed with the project key. Offered when **Offer test builds** is on. |
| Development | Local builds or [Build artifacts](https://github.com/huuunleashed/BooxUltimatum/actions/workflows/build.yml) | Debug-signed by default. The in-app updater is off. |

Local release outputs are `hub/build/outputs/apk/release/hub-release.apk` and `nib/build/outputs/apk/release/nib-release.apk`. For a test tablet without published suite apps, install the first with `adb install -r hub/build/outputs/apk/release/hub-release.apk`.

All suite apps on the same tablet must use the same signing key. Android refuses a mismatched update. Uninstalling loses the app’s data and grants. Keep development builds separate from the tablet you use every day.

## Find the code

- [BooxUltimatum](../hub/) contains the home app, sleep designer, battery log, tweaks and suite management.
- [Nib](../nib/) handles Android input and the drawing interface. [Nib engine](../nib-engine/) holds the drawing model and file format.
- [Kit](../kit/) holds shared Android libraries. [Suite design](07-suite.md) explains package names, signing and updates.
- [Knowledge](../knowledge/) holds curated evidence. [Design documents](README.md#for-contributors) record experiments, interfaces and limits.
- [Website](../site/) contains the public pages. GitHub Pages copies the screenshots and brand assets alongside them. Edit tablet findings in [devices.json](../knowledge/devices.json) and run `python tools/dev/device_matrix.py` to rebuild both tables.

See [the repository rules](../AGENTS.md) before testing on a shared tablet or preparing a release. Keep private captures, keys and firmware out of Git.
