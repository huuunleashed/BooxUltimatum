[All guides](../README.md) · [Install](setup.md) · [Return to Boox](home.md#keep-your-old-layout-or-switch-back)

# Choose the access you need

Open **Device → Access**. A green lamp means a check succeeded on this tablet. **Read again** refreshes the checks. Start with the app alone and add access only for a feature you want.

<img src="../screenshots/access.png" width="420" alt="Access lists the app, four adb checks, the Shizuku service and permission for BooxUltimatum">

| Level | What it lets you do |
| --- | --- |
| T0 · App | Use home pages, the sleep designer, Nib and the battery log. Android may ask for calendar access, usage access or other permissions on the tablet. |
| T1 · One-time computer setup | Read more battery statistics and change system settings such as status bar icons. The grants survive a restart. |
| T2 · Shizuku | Run supported changes with Android shell access, including managing background restrictions and reopening frozen apps. The helper stops on restart. |
| T3 · Root | A label for capabilities beyond the project. Neither app asks for root. |

## Set up a computer

For T1 or T2, install Android’s [platform-tools](https://developer.android.com/tools/releases/platform-tools) on a computer you trust. On the tested Boox firmware, open **Boox Settings → More Settings → USB Debug Mode**. Connect by USB and accept the debugging prompt for that computer. Run `adb devices` and check that the tablet is authorised.

The scripts below run from the root of a [downloaded or cloned repository](https://github.com/huuunleashed/BooxUltimatum). The APK alone does not include these scripts.

## T1 · Grant access once

**Device → Access** shows individual commands. If you want the full set, run [grant-permissions.ps1](../../tools/host/grant-permissions.ps1) on Windows or [grant-permissions.sh](../../tools/host/grant-permissions.sh) on macOS or Linux.

```powershell
.\tools\host\grant-permissions.ps1
```

```sh
sh tools/host/grant-permissions.sh
```

For individual grants, choose only the lines you need. In order, these allow changes to system settings, access to battery statistics, system logs, Android 16 restart records and app usage. Skip `READ_DROPBOX_DATA` on earlier Android versions.

```sh
adb shell pm grant app.booxultimatum android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant app.booxultimatum android.permission.DUMP
adb shell pm grant app.booxultimatum android.permission.READ_LOGS
adb shell pm grant app.booxultimatum android.permission.READ_DROPBOX_DATA
adb shell appops set app.booxultimatum GET_USAGE_STATS allow
```

Undo any tweaks that depend on a grant before removing it. To revoke a permission, use `pm revoke` in place of `pm grant` in its command. For usage access, turn it off in Android’s special app access settings.

## T2 · Start Shizuku

[Shizuku](https://github.com/RikkaApps/Shizuku/releases) is a separate app that runs a helper with the same access as an Android debugging shell. Install it on the tablet. Start it from a computer using the matching command below. The tested Boox firmware hides wireless debugging.

```powershell
.\tools\host\start-shizuku.ps1
```

```sh
sh tools/host/start-shizuku.sh
```

Allow BooxUltimatum when Shizuku asks. Check both **Shizuku service** and **Permission for BooxUltimatum** on the Access page. Repeat the start command after restarting the tablet. To withdraw access, remove BooxUltimatum from Shizuku’s authorised apps.

## Recover the Boox home

First try **Suite → Home screen → Go back to Boox** or Android’s default home app setting. If neither screen is reachable, the following command targets the original home on the tested Note Air6 C for Android user 0. Other models can use a different home activity.

```sh
adb shell cmd package set-home-activity --user 0 com.onyx/.StartupActivity
```

[Check compatibility](../../DEVICES.md) · [How the suite handles access](../07-suite.md)
