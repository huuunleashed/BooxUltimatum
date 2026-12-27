[All guides](../README.md) · [Access](access.md) · [Privacy and limits](privacy.md)

# Install and update

BooxUltimatum and Nib are separate Android apps. Both require Android 11 or later. The main test tablet is a Note Air6 C on firmware 4.3.1. [Check reports for another tablet](../../DEVICES.md).

## Start with BooxUltimatum

1. On your tablet, open [BooxUltimatum 0.14.0](https://github.com/huuunleashed/BooxUltimatum/releases/tag/v0.14.0). GitHub labels public previews **Pre-release**.
2. Under **Assets**, download **BooxUltimatum-0.14.0.apk**. The checksum and mapping archive are for verification and troubleshooting. You only need the APK.
3. Open the download. If Android asks, allow your browser or file manager to install this app. You can turn that permission off after installation.
4. Open **Overview** to see the current battery reading and access status. Open **Suite → Apps and modules** to choose a tool. If a tab is missing, add its module here.

<p align="center"><img src="../screenshots/overview.png" width="320" alt="Overview shows battery, access and active tweaks"> <img src="../screenshots/suite.png" width="320" alt="Suite shows Nib separately from Home screen, Sleep screen and Instant ink"></p>

*The example tablet already has Nib installed and several optional permissions. Your first screen can look different.*

Opening BooxUltimatum leaves your current home app in place. To try the alternative, go to **Suite → Home screen → Preview**. See [switching home apps](home.md) for how to change it back.

## Install Nib

Find **Nib** at the top of **Apps and modules**. Choose **Install** and confirm in Android. You can also install [Nib 0.6.2](https://github.com/huuunleashed/BooxUltimatum/releases/tag/nib-v0.6.2) on its own. Choose **Nib-0.6.2.apk**. Removing a module in BooxUltimatum and uninstalling Nib are different actions. Export important drawings before uninstalling Nib.

## If an app won’t open

Some Boox tablets freeze new apps. Check **Boox Settings → App Freeze**, then turn off the switch for the affected app. If Android shows **Enable** under **Settings → Apps → BooxUltimatum**, tap it. Check the same settings for Nib.

## Updates

BooxUltimatum checks GitHub at most once a day when opened. Tap **Check for updates** in Suite for an immediate check. BooxUltimatum compares the downloaded APK’s checksum, package, version and signing key before Android asks you to install it.

- **Public previews** include normal releases before 1.0. These are offered by default on the current versions.
- **Offer test builds** is a separate choice on the Device page. Leave it off for regular updates. A public release replaces its own test build.
- **If Android refuses an update**, check whether you installed a developer build. The signing keys must match. Uninstalling clears app data and grants. [Read about build types](../development.md) before switching.

## Language

English, Simplified Chinese and Vietnamese are available. Each app starts in the tablet’s language when supported. Change **Device → Language** in BooxUltimatum or **About Nib → Language** in Nib. On Android 13 and later, **Settings → Apps → App languages** controls the same choice.

If Chinese characters are missing, check whether the tablet font includes them. [System → Fonts](system.md) lets you choose a different font. [Help with a translation](../12-languages.md).
