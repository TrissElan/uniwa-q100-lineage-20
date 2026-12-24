#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PATCH_DIR="${SCRIPT_DIR}/patches"
LINEAGE_ROOT="${1:-$(pwd)}"

if [ ! -d "${LINEAGE_ROOT}" ]; then
  echo "[ERROR] LineageOS root directory does not exist: ${LINEAGE_ROOT}" >&2
  exit 1
fi

PATCH_ENTRIES=(
  "lineage-sdk|01-lineage-sdk-home-key-action.patch"
  "frameworks/base|02-frameworks-base-home-key-action.patch"
  "packages/apps/LineageParts|03-LineageParts-home-key-action.patch"
  "build/soong|04-build-soong-mtk-boot-jars.patch"
  "hardware/mediatek|05_hardware-mediatek_bootctrl-no-kernel-src.patch"
  "frameworks/native|06_frameworks-native_hyn2-ts-pad-flag.patch"
  "frameworks/base|07_frameworks-base_hyn2-ts-pad-scroll-only.patch"
  "packages/apps/Trebuchet|08_packages-apps-Trebuchet_q100-portrait-home.patch"
  "frameworks/base|09_frameworks-base_q100-hide-carrier-label.patch"
  "packages/apps/Dialer|10_packages-apps-Dialer_q100-landscape-layout.patch"
  "frameworks/base|11_frameworks-base_q100-hide-builtin-kbd-notification.patch"
  "frameworks/base|12_frameworks-base_q100-ui-sym-vpn-power.patch"
  "packages/apps/ThemePicker|13_packages-apps-ThemePicker_q100-grid-shortcuts-font.patch"
  "frameworks/base|14_frameworks-base_q100-keyboard-backlight.patch"
  "frameworks/base|15_frameworks-base_q100-hide-lockscreen-icon.patch"
  "frameworks/av|16_frameworks-av_q100-camera-sensor-orientation.patch"
  "packages/apps/Settings|17_packages-apps-Settings_q100-hide-2button-nav.patch"
  "frameworks/base|18_frameworks-base_q100-default-rotation-angles.patch"
  "frameworks/base|19_frameworks-base_q100-native-panel-fill.patch"
  "packages/apps/Settings|20_packages-apps-Settings_q100-manual-dpi.patch"
  "packages/apps/Settings|21_packages-apps-Settings_q100-nav-off-option.patch"
  "frameworks/native|22_frameworks-native_q100-keypad-touch-modes.patch"
  "frameworks/base|23_frameworks-base_q100-keypad-touch-service.patch"
  "packages/apps/LineageParts|24_LineageParts_q100-keypad-touch-settings.patch"
  "frameworks/base|25_frameworks-base_q100-nav-off-safe.patch"
  "frameworks/base|26_frameworks-base_q100-lockscreen-falsing-distance.patch"
  "packages/apps/Contacts|27_packages-apps-Contacts_q100-dedup-null-local-account.patch"
  "frameworks/base|28_frameworks-base_q100-qs-vertical-media.patch"
  "frameworks/av|29_frameworks-av_q100-sysbta-audio-policy.patch"
  "packages/modules/Bluetooth|30_packages-modules-Bluetooth_q100-sysbta-hal.patch"
  "system/sepolicy|31_system-sepolicy_q100-sysbta-neverallow.patch"
  "frameworks/base|32_frameworks-base_q100-hbm-outdoor-toggle.patch"
  "packages/apps/LineageParts|33_LineageParts_q100-livedisplay-hbm-outdoor-toggle.patch"
)

# Pre-flight path verification
for entry in "${PATCH_ENTRIES[@]}"; do
  repo_rel="${entry%%|*}"
  patch_file="${PATCH_DIR}/${entry##*|}"
  repo_dir="${LINEAGE_ROOT}/${repo_rel}"
  if [ ! -f "${patch_file}" ]; then
    echo "[ERROR] Missing patch file: ${patch_file}" >&2
    exit 1
  fi
  if [ ! -d "${repo_dir}" ]; then
    echo "[ERROR] Missing target repository: ${repo_dir}" >&2
    exit 1
  fi
done

applied=0
skipped=0

for entry in "${PATCH_ENTRIES[@]}"; do
  repo_rel="${entry%%|*}"
  patch_name="${entry##*|}"
  patch_file="${PATCH_DIR}/${patch_name}"
  repo_dir="${LINEAGE_ROOT}/${repo_rel}"

  if git -C "${repo_dir}" apply --reverse --check "${patch_file}" >/dev/null 2>&1; then
    echo "[SKIP] Already applied: ${patch_name} -> ${repo_rel}"
    skipped=$((skipped + 1))
    continue
  fi

  echo "[APPLY] ${patch_name} -> ${repo_rel}"
  git -C "${repo_dir}" apply --check "${patch_file}"
  git -C "${repo_dir}" apply "${patch_file}"
  applied=$((applied + 1))
done

echo "[DONE] Patching complete (applied: ${applied}, skipped: ${skipped}, total: ${#PATCH_ENTRIES[@]})"
