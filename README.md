# LineageOS 20.0 for UNIWA Q100

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](LICENSE)

Device tree, source patches, and an optional physical keyboard IME for **UNIWA Q100** (MediaTek MT6789 / Helio G99, 720x672 192dpi square display, `aw9523b-key` 4-row 35-key physical QWERTY keyboard, `hyn2_ts_pad` capacitive keypad touchpad) running **LineageOS 20.0 (Android 13)**.

This build preserves the stock `vendor`, `vendor_dlkm`, `odm_dlkm`, and `boot` partitions and builds the upper OS (`system`, `product`) together with `vendor_boot` recovery resources.

Project page: https://trisselan.github.io/uniwa-q100-lineage-20/

## Highlights

- **Display density & manual DPI**: 192 dpi default with a 4-step Display Size slider (`168 / 192 / 216 / 240 dpi`) plus direct Manual DPI entry (`168–240 dpi`) under **Settings -> Display -> Display size and text**.
- **OS-level capacitive keypad touch modes (`hyn2_ts_pad`)**: IME-agnostic **Scroll / DPAD / Off** modes, configurable physical-key cooldown (`0–3000 ms`, default `500 ms`), configurable behavior while typing in text fields (`Block / DPAD / Keep`), settings under **Settings -> System -> Buttons**, and a built-in **Keypad touch** Quick Settings tile (long-press the tile to pick a mode directly).
- **System navigation "Off" mode**: Option under **Settings -> System -> Gestures -> System navigation** to hide the navigation bar and disable edge/bottom navigation gestures for physical-key operation.
- **Native 720x672 full-screen rendering & 9:16 Quick Settings tile**: Fills the native square panel without forced letterboxing, while offering a built-in 9:16 toggle tile (`Q100ScreenMode`) for apps that expect a tall viewport.

## Important Notes & Known Behaviors

- **Device Model Identity (`reeder S19 Max Pro S Zoom`)**: To preserve hardware TrustKernel TEE / KeyMint compatibility with the stock firmware, this ROM intentionally keeps the stock build identity (`reeder` / `S19 Max Pro S Zoom`). Seeing `S19 Max Pro S Zoom` in Settings, Google account sign-in alerts, or Play Store device lists is expected.
- **Stock Firmware Requirement**: Because this ROM keeps the stock `boot`, `vendor`, `vendor_dlkm`, and `odm_dlkm` partitions, it was built and verified against the stock **Android 12 (API 31)** vendor firmware (`vendor.security_patch: 2025-12-05`) and its matching `prebuilt/dtb.img`. Flashing onto a different hardware revision, OEM rebrand, or non-Android-12 stock vendor may cause boot failures or hardware issues.
- **VoLTE / IMS & Carrier Config**: VoLTE/IMS has only been tested on South Korean carriers (`MCC 450`). `CarrierConfigResQ100` (`device/hxy/Q100/overlay/CarrierConfigResQ100/res/xml/vendor.xml`) enables `carrier_volte_available_bool`, `carrier_vt_available_bool`, and `carrier_wfc_ims_available_bool` globally while keeping South Korea-specific flags under `mcc="450"`. If your carrier requires additional CarrierConfig overrides, edit `vendor.xml` and build the ROM from source.
- **Physical Keyboard (`aw9523b-key`)**: The system key character map (`aw9523b-key.kcm`) matches the US QWERTY / Q100 printed keycap Alt legends. The default Android behavior that opens the Input Method Picker on `SYM` is disabled in the framework (`patch 12`) so IMEs such as `Q100PhysicalIme.apk` can bind `SYM` directly. Without `Q100PhysicalIme.apk`, `SYM` may do nothing depending on your IME, and non-English accented/diacritic characters require a third-party keyboard app (e.g., Gboard or a dedicated physical keyboard IME).
- **Hidden Carrier Label**: Carrier names and `No SIM` text are intentionally hidden from the lock screen and Quick Settings (`patch 09`) to save horizontal space on the 720x672 screen. Check **Settings -> Network & internet -> SIMs** for active carrier details when roaming or using Dual SIM.

## Repository Structure

- `device/hxy/Q100/`: Board and product configuration (`ro.sf.lcd_density=192`), physical keyboard keylayout/keychars/IDC files, `configs/display/display_settings.xml` (`ignoreOrientationRequest=true`), RRO overlays (`FrameworksResQ100`, `SystemUIResQ100`, `SettingsResQ100`, `DialerResQ100`, `TelephonyResQ100`, `CarrierConfigResQ100`, `LineageSDKResQ100`), built-in `packages/Q100ScreenMode` (9:16 Screen Mode and Keypad Touch Quick Settings tiles packaged in `product.img`), SEPolicy, recovery init, and `prebuilt/dtb.img`
- `vendor/hxy/Q100/`: Upper-OS proprietary modules for MediaTek IMS/VoLTE and ST21NFC
- `patches/`: 33 patches (`01`–`33`) applied to the LineageOS 20.0 source tree:
  - `01`–`03`: Custom actions for hardware Home/Side keys and LineageParts settings integration (`lineage-sdk`, `frameworks/base`, `packages/apps/LineageParts`)
  - `04`: `build/soong` MediaTek boot JAR allowlist entries
  - `05`: `hardware/mediatek` build support for `bootctrl` and `libmtk_bsg` without kernel sources
  - `06`–`07`: `hyn2_ts_pad` capacitive touchpad scroll flag handling (`frameworks/native`, `frameworks/base`)
  - `08`: `packages/apps/Trebuchet` portrait home and default 5x4 layout tuned for the 720x672 screen
  - `09`, `11`, `12`, `14`, `15`: `frameworks/base` SystemUI/Framework adjustments (hide carrier label, hide built-in keyboard notification, SYM/VPN/power menu UI, physical keyboard backlight control, hide lockscreen icon)
  - `10`: `packages/apps/Dialer` layout adjustments for the square display
  - `13`: `packages/apps/ThemePicker` grid, quick affordance, and font picker layout fixes
  - `16`: `frameworks/av` camera sensor orientation fix (0 deg)
  - `17`: `packages/apps/Settings` remove 2-button navigation option
  - `18`: `frameworks/base` default accelerometer rotation angles (`0°`/`90°`/`270°`, excluding `180°`) and rotation suggestions enabled by default
  - `19`: `frameworks/base` disable fixed-orientation letterbox, size-compat insets, and aspect-ratio pillarbox in native 720x672 display mode (preserving 9:16 forced-size mode)
  - `20`: `packages/apps/Settings` manual DPI input (`168–240 dpi`) under Display Size
  - `21`: `packages/apps/Settings` add System Navigation "Off" option (`q100_hide_navbar`)
  - `22`: `frameworks/native` `InputReader` keypad touch modes (Scroll / DPAD / Off), physical key cooldown suppression, and rotation-aware DPAD navigation
  - `23`: `frameworks/base` `InputManagerService` / `InputMethodManagerService` bridge for keypad touch mode, cooldown, and active text editor state
  - `24`: `packages/apps/LineageParts` Keypad Touch settings UI under **Settings -> System -> Buttons**
  - `25`: `frameworks/base` boot-safe navigation bar hiding and inset suppression when System Navigation is set to Off
  - `26`: `frameworks/base` tuned lock screen falsing vertical swipe/fling thresholds (`DistanceClassifier`) for the 720x672 screen and keypad swipe-up
  - `27`: `packages/apps/Contacts` deduplicate local `DEVICE` / `NULL` accounts in `AccountTypeManager` so the navigation drawer does not show duplicate Device entries
  - `28`: `frameworks/base` keep vertical Quick Settings + Media player stacking on the 720x672 screen (`QSPanelControllerBase`)
  - `29`: `frameworks/av` load system-side Bluetooth Audio HAL (`sysbta`) audio policy module in `PolicySerializer` when `persist.bluetooth.system_audio_hal.enabled=true`
  - `30`: `packages/modules/Bluetooth` route AIDL Bluetooth Audio HAL client to `IBluetoothAudioProviderFactory/sysbta` when `persist.bluetooth.system_audio_hal.enabled=true`
  - `31`: `system/sepolicy` exempt `hal_audio_server` (`hal_audio_sysbta`) from the 4 `coredomain` `neverallow` rules conflicting with `hal_audio`
  - `32`: `frameworks/base` allow toggling sunlight High Brightness Mode (`display_id_0.xml`) via `q100_hbm_outdoor_enabled` (`HighBrightnessModeController`)
  - `33`: `packages/apps/LineageParts` expose LiveDisplay **Automatic outdoor mode** toggle bound to `q100_hbm_outdoor_enabled`
- `apply_patches.sh`: Applies all 33 patches in order (stops immediately on error; skips patches already applied)
- `manifest_pinned.xml`: Pinned `repo` manifest snapshot captured at build verification time
- `ime_q100/`: Source code and prebuilt APK (`ime_q100/out/Q100PhysicalIme.apk`) for the optional Korean/English physical QWERTY keyboard IME (`com.q100.physicalime`)
- `docs/`: Static documentation landing page for GitHub Pages

## Release Files Overview

Prebuilt release-key signed images are published under [GitHub Releases](../../releases).

| File | Required | Description |
| --- | --- | --- |
| `vbmeta_q100_flags1.img` | Yes | AVB `vbmeta` image signed with `--flags 1` (hashtree verification disabled) |
| `lineage_Q100_vendor_boot.img` | Yes | `vendor_boot` image repacked with Lineage Recovery and `fastbootd` support |
| `system.img` | Yes | Release-key signed LineageOS 20.0 `system` partition image |
| `product.img` | Yes | Release-key signed LineageOS 20.0 `product` partition image (includes `Q100ScreenMode` 9:16 and Keypad Touch Quick Settings tiles) |
| `logo.img` | Optional | Custom 720x672 LineageOS boot splash and flat offline battery charging animation for the MediaTek `logo` partition |
| `Q100PhysicalIme.apk` | Optional | Korean (2-beolsik) / English physical QWERTY IME (`com.q100.physicalime`); see below |
| `SHA256SUMS.txt` | Verification | SHA-256 checksums for all 6 release artifacts |

## Flashing Prebuilt Releases

> **Warning:**
> - Your bootloader must be unlocked first (enable **OEM unlocking** in Developer Options and unlock via `fastboot flashing unlock`; unlocking wipes userdata).
> - **Do NOT relock the bootloader** after flashing this ROM—relocking will prevent booting and can soft-brick the device.
> - Back up your stock `boot`, `vendor_boot`, `vbmeta`, `logo`, and `nvram` partitions before flashing.
> - Verify your stock firmware is Android 12 (API 31) vendor before proceeding.

### 1. Verify Checksums

```bash
sha256sum -c SHA256SUMS.txt
```

### 2. Flash Required Partitions

`fastboot flash` targets the currently active A/B slot (`a` or `b`). You can check the active slot with `fastboot getvar current-slot`.

1. Boot into bootloader (`fastboot`) mode and flash `vbmeta` and `vendor_boot` (first-time installation):
   ```bash
   fastboot flash vbmeta vbmeta_q100_flags1.img
   fastboot flash vendor_boot lineage_Q100_vendor_boot.img
   fastboot reboot fastboot
   ```
2. In `fastbootd` mode, flash the dynamic upper-OS partitions (`system` and `product`):
   ```bash
   fastboot flash system system.img
   fastboot flash product product.img
   ```
3. For a clean first-time installation, wipe userdata and reboot:
   ```bash
   fastboot -w
   fastboot reboot
   ```
   When updating from an existing build of this ROM, omit `fastboot -w`.

### 3. Optional: Google Apps (GApps)

This ROM ships **without** Google Apps. If you need Google Play Services:

1. After flashing `system.img` and `product.img` (and `fastboot -w` on a clean install), reboot into Lineage Recovery (`fastboot reboot recovery`).
2. Select **Apply update -> Apply from ADB** and sideload an Android 13 ARM64 GApps package targeting `/product` (verified with `NikGapps-core-arm64-13`):
   ```bash
   adb sideload NikGapps-core-arm64-13-*.zip
   ```
3. Reboot to system.

Because `lineage_Q100-user` does not run `addon.d` survival scripts, re-sideload your GApps package from Lineage Recovery whenever you update `product.img`.

### 4. Optional: Replace Boot Splash (`logo.img`)

The boot splash is stored in the single MediaTek `logo` partition (`/dev/block/by-name/logo`, 720x672 BGRA frames). Back up your stock `logo` partition first.

```bash
# In bootloader (fastboot) mode
fastboot flash logo logo.img
fastboot reboot
```

### 5. Optional: Physical QWERTY IME (`Q100PhysicalIme.apk`)

`Q100PhysicalIme.apk` (`com.q100.physicalime`) is an **optional** Input Method Editor built specifically for the UNIWA Q100 / Titan 2 4-row 35-key physical QWERTY layout, targeting users who want **Korean (2-beolsik Hangul) and English** physical typing or Q100-specific modifier behavior.

```bash
adb install -r Q100PhysicalIme.apk
```

After installation, open **Settings -> System -> Languages & input -> On-screen keyboard** (or launch the **Physical Keyboard** settings app) to enable and select `Q100 Physical Keyboard`.

### 6. Optional: Root (KernelSU GKI 2.0)

The stock Q100 kernel is GKI 2.0 `android12-5.10.168`, where `boot` contains only the kernel (no ramdisk; the ramdisk lives in `vendor_boot`).

- Prebuilt KernelSU boot images are **not** bundled in Releases.
- To root with KernelSU, obtain a matching **ramdisk-less** `android12-5.10.168` GKI KernelSU `boot.img` (from official KernelSU releases / matching security patch level, or built for `android12-5.10.168` without ramdisk), flash it to `boot` in bootloader mode (`fastboot flash boot <ksu_gki_boot.img>`), and install the matching KernelSU Manager APK.
- Always keep a backup of your stock `boot.img` so you can restore it if needed.

---

## Building from Source

### 1. Initialize and Sync LineageOS 20.0

```bash
mkdir -p ~/lineage20 && cd ~/lineage20
repo init -u https://github.com/LineageOS/android.git -b lineage-20.0 --git-lfs
cp /path/to/uniwa-q100-lineage-20/manifest_pinned.xml ~/lineage20/.repo/manifests/
repo init -m manifest_pinned.xml
repo sync -c -j"$(nproc)" --force-sync --no-clone-bundle --no-tags
```

Clone the two additional MediaTek repositories not included in the default manifest:

```bash
git clone -b lineage-20 https://github.com/LineageOS/android_device_mediatek_sepolicy_vndr.git device/mediatek/sepolicy_vndr
git -C device/mediatek/sepolicy_vndr checkout 27f4590d36bfefe1b66493dca5842891c187f5b2

git clone -b lineage-20 https://github.com/LineageOS/android_hardware_mediatek.git hardware/mediatek
git -C hardware/mediatek checkout 5dc5b72a5314f65729673d20151caad9b954b24a
```

### 2. Copy Device/Vendor Trees and Apply Patches

```bash
cp -a device/hxy/Q100 ~/lineage20/device/hxy/Q100
cp -a vendor/hxy/Q100 ~/lineage20/vendor/hxy/Q100
./apply_patches.sh ~/lineage20
```

### 3. Compile

```bash
cd ~/lineage20
export USE_CCACHE=1
export CCACHE_EXEC="$(command -v ccache)"
export CCACHE_DIR="$HOME/.ccache"

source build/envsetup.sh
lunch lineage_Q100-user
m mkbootimg target-files-package otatools
```

### 4. Release Signing

Private signing keys are never included in this repository. Generate your own keys in `~/.android-certs` before running `sign_target_files_apks` and `img_from_target_files`:

```bash
cd ~/lineage20
mkdir -p out/signed_release
TARGET_FILES="$(ls -1 out/target/product/Q100/obj/PACKAGING/target_files_intermediates/lineage_Q100-target_files-*.zip | head -n 1)"

sign_target_files_apks -o -d "$HOME/.android-certs" \
  --extra_apks AdServicesApk.apk="$HOME/.android-certs/releasekey" \
  --extra_apks HalfSheetUX.apk="$HOME/.android-certs/releasekey" \
  --extra_apks OsuLogin.apk="$HOME/.android-certs/releasekey" \
  --extra_apks SafetyCenterResources.apk="$HOME/.android-certs/releasekey" \
  --extra_apks ServiceConnectivityResources.apk="$HOME/.android-certs/releasekey" \
  --extra_apks ServiceUwbResources.apk="$HOME/.android-certs/releasekey" \
  --extra_apks ServiceWifiResources.apk="$HOME/.android-certs/releasekey" \
  --extra_apks WifiDialog.apk="$HOME/.android-certs/releasekey" \
  --extra_apex_payload_key com.android.adbd.apex="$HOME/.android-certs/apex_payload.pem" \
  "${TARGET_FILES}" \
  out/signed_release/signed-target_files.zip

img_from_target_files out/signed_release/signed-target_files.zip out/signed_release/signed-img.zip
unzip -o out/signed_release/signed-img.zip system.img product.img -d out/signed_release/
```

## Security Notice

Never commit private signing keys (`.pk8`, `.jks`, `.keystore`, `.pem`, `.android-certs`) or device-unique identifiers (IMEI, MAC address, NVRAM dumps) to a public repository.

## Credits

- **Development & Porting**: Built end-to-end with **Gemini 4** models in **Google Antigravity** (device bring-up, AOSP/LineageOS patching, SEPolicy, physical keyboard IME, build automation, and on-device verification).
- **LineageOS**: [LineageOS 20.0](https://github.com/LineageOS/android) (`lineage-20.0`), [android_device_mediatek_sepolicy_vndr](https://github.com/LineageOS/android_device_mediatek_sepolicy_vndr), and [android_hardware_mediatek](https://github.com/LineageOS/android_hardware_mediatek).
- **MT6789 Device Tree References**: [android_device_xelex_mt6789-common](https://github.com/LineageOS/android_device_xelex_mt6789-common), [android_device_xelex_P26](https://github.com/LineageOS/android_device_xelex_P26), and [android_device_xelex_Q25](https://github.com/LineageOS/android_device_xelex_Q25).
- **Ecosystem Projects**: [TrebleDroid](https://github.com/TrebleDroid/device_phh_treble) (`sysbta` system-side Bluetooth Audio HAL), [KernelSU](https://github.com/tiann/KernelSU) (GKI 2.0 `android12-5.10.168` root), and [NikGapps](https://nikgapps.com/) (verified Android 13 ARM64 GApps package).

## License

- **Original Work (`MITNC-1.0` / `LicenseRef-MITNC-1.0`)**: Original code, configurations, scripts (`apply_patches.sh`), built-in `Q100ScreenMode` app, optional physical keyboard IME (`ime_q100/`), and documentation (`README.md`, `docs/`) authored in this repository are licensed under the **MIT + NO CLAUDE License (`MITNC-1.0`)**. See [`LICENSE`](LICENSE) for full terms.
- **Upstream AOSP & LineageOS Components**: Derived files and source patches (`patches/`, AOSP-derived keymaps such as `aw9523b-key.kcm` and `aw9523b-key.kl`, and LineageOS/AOSP runtime binaries in release images) remain under their respective original licenses (primarily Apache License 2.0, GPL, and LGPL as applicable).
- **Proprietary Vendor Binaries**: Prebuilt blobs under `vendor/hxy/Q100/` and `device/hxy/Q100/prebuilt/dtb.img` remain the property of their respective OEM and chipset vendors.

## Support

If this project is helpful, you can support it via [PayPal](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=WFXTNDJ3LYB2U).
