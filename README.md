# LineageOS 20.0 for UNIWA Q100

Device tree, source patches, and an optional physical keyboard IME for **UNIWA Q100** (MediaTek MT6789 / Helio G99, 720x672 240dpi square display, `aw9523b-key` 4-row 35-key physical QWERTY keyboard, `hyn2_ts_pad` capacitive scroll touchpad) running **LineageOS 20.0 (Android 13)**.

This build preserves the stock `vendor`, `vendor_dlkm`, `odm_dlkm`, and `boot` partitions and builds the upper OS (`system`, `product`) together with `vendor_boot` recovery resources.

## Repository Structure

- `device/hxy/Q100/`: Board and product configuration, physical keyboard keylayout/keychars/IDC files, `configs/display/display_settings.xml` (enabling `ignoreOrientationRequest=true` by default on `/product/etc/display_settings.xml`), RRO overlays (`FrameworksResQ100` with `config_allowAllRotations=true`, `SystemUIResQ100` with `quick_settings_tiles_default`, etc.), built-in `packages/Q100ScreenMode` (9:16 Quick Settings tile packaged in `product.img`), SEPolicy, recovery init, and `prebuilt/dtb.img`
- `vendor/hxy/Q100/`: Upper-OS proprietary modules for MediaTek IMS/VoLTE and ST21NFC
- `patches/`: 19 patches (`01`–`19`) applied to the LineageOS 20.0 source tree:
  - `01`–`03`: Custom actions for the hardware Home/Side keys and LineageParts settings integration (`lineage-sdk`, `frameworks/base`, `packages/apps/LineageParts`)
  - `04`: `build/soong` MediaTek boot JAR allowlist entries
  - `05`: `hardware/mediatek` build support for `bootctrl` and `libmtk_bsg` without kernel sources
  - `06`–`07`: `hyn2_ts_pad` capacitive touchpad scroll-only flag handling (`frameworks/native`, `frameworks/base`)
  - `08`: `packages/apps/Trebuchet` portrait home and default 5x4 layout tuned for the 720x672 screen
  - `09`, `11`, `12`, `14`, `15`: `frameworks/base` SystemUI/Framework adjustments (hide carrier label, hide built-in keyboard notification, SYM/VPN/power menu UI, physical keyboard backlight control, hide lockscreen icon)
  - `10`: `packages/apps/Dialer` layout adjustments for the square display
  - `13`: `packages/apps/ThemePicker` grid, quick affordance, and font picker layout fixes
  - `16`: `frameworks/av` camera sensor orientation fix (0 deg)
  - `17`: `packages/apps/Settings` remove 2-button navigation option (keep Gesture and 3-button navigation)
  - `18`: `frameworks/base` set default accelerometer rotation angles (`0°`/`90°`/`270°`, bitmask `11`, excluding `180°`) and enable rotation suggestions (`1`) by default
  - `19`: `frameworks/base` disable fixed-orientation letterbox, size-compat insets, and aspect-ratio pillarbox in native 720x672 display mode (while preserving 9:16 forced-size mode)
- `apply_patches.sh`: Applies all 19 patches in order (stops immediately on error; skips patches already applied)
- `manifest_pinned.xml`: Pinned `repo` manifest snapshot captured at build verification time
- `ime_q100/`: Source code and prebuilt APK (`ime_q100/out/Q100PhysicalIme.apk`) for the optional Korean/English physical QWERTY keyboard IME (`com.q100.physicalime`)

## Release Files Overview

Prebuilt release-key signed images are published under [GitHub Releases](../../releases).

| File | Required | Description |
| --- | --- | --- |
| `vbmeta_q100_flags1.img` | Yes | AVB `vbmeta` image signed with `--flags 1` (hashtree verification disabled) |
| `lineage_Q100_vendor_boot.img` | Yes | `vendor_boot` image repacked with Lineage Recovery and `fastbootd` support |
| `system.img` | Yes | Release-key signed LineageOS 20.0 `system` partition image |
| `product.img` | Yes | Release-key signed LineageOS 20.0 `product` partition image (includes built-in `Q100ScreenMode` 9:16 Quick Settings tile) |
| `logo.img` | Optional | Custom 720x672 boot splash image for the MediaTek `logo` partition |
| `Q100PhysicalIme.apk` | Optional | Korean (2-beolsik) / English physical QWERTY IME (`com.q100.physicalime`); see below |
| `SHA256SUMS.txt` | Verification | SHA-256 checksums for all 6 release artifacts |

## Flashing Prebuilt Releases

> **Warning:** Your bootloader must be unlocked. Back up your stock `boot`, `vendor_boot`, `vbmeta`, `logo`, and `nvram` partitions before flashing.

### 1. Verify Checksums

```bash
sha256sum -c SHA256SUMS.txt
```

### 2. Flash Required Partitions

1. Boot into bootloader (`fastboot`) mode and flash `vbmeta` and `vendor_boot`:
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

### 3. Optional: Replace Boot Splash (`logo.img`)

The boot splash is stored in the single MediaTek `logo` partition (`/dev/block/by-name/logo`, 720x672 BGRA frames). Back up your stock `logo` partition first.

```bash
# In bootloader (fastboot) mode
fastboot flash logo logo.img
fastboot reboot
```

To restore the stock boot logo, flash your backed-up stock image back to the `logo` partition:

```bash
fastboot flash logo stock_logo.img
fastboot reboot
```

### 4. Optional: Physical QWERTY IME (`Q100PhysicalIme.apk`)

`Q100PhysicalIme.apk` (`com.q100.physicalime`) is an **optional** Input Method Editor built specifically for the UNIWA Q100 / Titan 2 4-row 35-key physical QWERTY layout, targeting users who want **Korean (2-beolsik Hangul) and English** physical typing or Q100-specific modifier behavior.

If you do not need Korean input or these physical-keyboard features, you can skip installing this APK and use the standard Android/AOSP keyboard setup.

**What `Q100PhysicalIme.apk` provides:**
- **Korean (2-beolsik Hangul) & English physical typing** with instant language switching via `Shift + Space` or single-tap `sym` key (configurable)
- **Zero-height (0px) soft keyboard mode** by default so the on-screen keyboard does not cover the 720x672 screen, with optional status bar indicators (KO/EN, Shift, Alt) and an optional compact 1-row mini status bar
- **Hardware modifier modes:** Hold, single-tap (one-shot for next key), and double-tap (Caps/Alt lock) for both Shift and Alt
- **Keycap-accurate Alt layer** matching the Q100 / Titan 2 printed legends (`Q(0)`, `W(1)`..`V(9)`, and punctuation)
- **Compact symbol picker bar** triggered by `sym` or `Alt + Space`
- **Double-space to period (`. `)** conversion (configurable)

**Installation (optional):**

```bash
adb install -r Q100PhysicalIme.apk
```

After installation, open **Settings -> System -> Languages & input -> On-screen keyboard** (or launch the **Physical Keyboard** settings app) to enable and select `Q100 Physical Keyboard`.

---

## Building from Source

### 1. Initialize and Sync LineageOS 20.0

```bash
mkdir -p ~/lineage20 && cd ~/lineage20
repo init -u https://github.com/LineageOS/android.git -b lineage-20.0 --git-lfs
repo sync -c -j"$(nproc)" --force-sync --no-clone-bundle --no-tags
```

To reproduce the exact revisions used for this build, sync with `manifest_pinned.xml`:

```bash
cp /path/to/uniwa-q100-lineage-20/manifest_pinned.xml ~/lineage20/.repo/manifests/
cd ~/lineage20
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
m mkbootimg target-files-package
```

To build individual partitions only:

```bash
m systemimage productimage vendorbootimage
```

### 4. Release Signing

Private signing keys are never included in this repository. Generate your own keys in `~/.android-certs` (`releasekey`, `platform`, `shared`, `media`, `networkstack`, `nfc`, `bluetooth`, `sdk_sandbox`, `verity`, `testkey`, `cyngn-priv-app`, and `apex_payload.pem`) before running:

```bash
cd ~/lineage20
mkdir -p out/signed_release

TARGET_FILES="out/target/product/Q100/obj/PACKAGING/target_files_intermediates/lineage_Q100-target_files-eng.${USER}.zip"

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
