# UNIWA Q100 LineageOS 20.0 디바이스 트리 및 패치

UNIWA Q100(MediaTek MT6789 / Helio G99, 720x672 240dpi, 물리 QWERTY 키보드 `aw9523b-key`, 정전식 터치패드 `hyn2_ts_pad`)용 LineageOS 20.0(Android 13) 빌드 구성, 소스 패치, 물리 키보드 입력기 모음입니다.

순정 `vendor` / `vendor_dlkm` / `odm_dlkm` / `boot` 파티션을 유지하고, 상단 OS(`system`, `product`)와 `vendor_boot` 리커버리 리소스를 빌드하는 구조입니다.

## 디렉터리 구성

- `device/hxy/Q100/`: 보드·제품 설정, 키맵/IDC, 오버레이, SEPolicy, 리커버리 init 구성, `prebuilt/dtb.img`
- `vendor/hxy/Q100/`: MediaTek IMS/VoLTE 및 ST21NFC 상단 OS 프로프라이어터리 모듈 구성
- `patches/`: LineageOS 20.0 소스 트리에 적용하는 패치 16종 (`01`~`16`)
  - `01`~`03`: 홈/사이드 하드웨어 키 커스텀 동작 및 LineageParts 설정 연동 (`lineage-sdk`, `frameworks/base`, `packages/apps/LineageParts`)
  - `04`: `build/soong` MediaTek 부트 JAR 허용 목록 추가
  - `05`: `hardware/mediatek` 커널 소스 없이 `bootctrl`/`libmtk_bsg` 빌드 지원
  - `06`~`07`: `hyn2_ts_pad` 정전식 터치패드 스크롤 전용 플래그 처리 (`frameworks/native`, `frameworks/base`)
  - `08`: `packages/apps/Trebuchet` 720x672 정사각 화면 세로 홈·5x4 기본 레이아웃
  - `09`, `11`, `12`, `14`, `15`: `frameworks/base` SystemUI/Framework 보정 (통신사 표기 숨김, 내장 키보드 알림 숨김, SYM/VPN/전원 메뉴 UI, 키보드 백라이트, 잠금화면 아이콘 숨김)
  - `10`: `packages/apps/Dialer` 가로/정사각 레이아웃 보정
  - `13`: `packages/apps/ThemePicker` 그리드·단축키·글꼴 화면 보정
  - `16`: `frameworks/av` 카메라 센서 방향(0도) 보정
- `apply_patches.sh`: 16개 패치를 순서대로 적용하는 스크립트 (오류 시 즉시 중단, 이미 적용된 패치는 자동 건너뜀)
- `manifest_pinned.xml`: 빌드 검증 시점의 고정 `repo` 매니페스트 스냅샷
- `ime_q100/`: 물리 QWERTY 키보드 전용 한글/영문 입력기(`com.q100.physicalime`) 소스 및 사전 빌드 `out/Q100PhysicalIme.apk`

## 1. 소스 준비

```bash
mkdir -p ~/lineage20 && cd ~/lineage20
repo init -u https://github.com/LineageOS/android.git -b lineage-20.0 --git-lfs
repo sync -c -j"$(nproc)" --force-sync --no-clone-bundle --no-tags
```

검증 당시와 동일한 리비전으로 재현하려면 `repo init` 후 `manifest_pinned.xml`을 `.repo/manifests/`에 복사하고 해당 매니페스트로 동기화합니다.

```bash
cp /path/to/uniwa_q100_lineage20/manifest_pinned.xml ~/lineage20/.repo/manifests/
cd ~/lineage20
repo init -m manifest_pinned.xml
repo sync -c -j"$(nproc)" --force-sync --no-clone-bundle --no-tags
```

매니페스트에 포함되지 않은 MediaTek 저장소 2개를 추가로 클론합니다.

```bash
git clone -b lineage-20 https://github.com/LineageOS/android_device_mediatek_sepolicy_vndr.git device/mediatek/sepolicy_vndr
git -C device/mediatek/sepolicy_vndr checkout 27f4590d36bfefe1b66493dca5842891c187f5b2

git clone -b lineage-20 https://github.com/LineageOS/android_hardware_mediatek.git hardware/mediatek
git -C hardware/mediatek checkout 5dc5b72a5314f65729673d20151caad9b954b24a
```

## 2. 디바이스 트리 배치 및 패치 적용

이 저장소의 `device/hxy/Q100`, `vendor/hxy/Q100`를 LineageOS 루트로 복사한 뒤 패치를 적용합니다.

```bash
cp -a device/hxy/Q100 ~/lineage20/device/hxy/Q100
cp -a vendor/hxy/Q100 ~/lineage20/vendor/hxy/Q100
./apply_patches.sh ~/lineage20
```

## 3. 빌드

```bash
cd ~/lineage20
export USE_CCACHE=1
export CCACHE_EXEC="$(command -v ccache)"
export CCACHE_DIR="$HOME/.ccache"

source build/envsetup.sh
lunch lineage_Q100-userdebug
m target-files-package
```

필요 시 개별 이미지만 빌드할 수 있습니다.

```bash
m systemimage productimage vendorbootimage
```

## 4. 릴리스 서명

개인 서명키는 저장소에 포함되지 않습니다. 최초 1회 `~/.android-certs` 디렉터리에 서명키(`releasekey`, `platform`, `shared`, `media`, `networkstack`, `nfc`, `bluetooth`, `sdk_sandbox`, `verity`, `testkey`, `cyngn-priv-app` 및 `apex_payload.pem`)를 생성한 뒤 진행합니다.

```bash
cd ~/lineage20
mkdir -p out/signed_release

TARGET_FILES="out/target/product/Q100/obj/PACKAGING/target_files_intermediates/lineage_Q100-target_files-eng.${USER}.zip"

sign_target_files_apks -o -d "$HOME/.android-certs"   --extra_apks AdServicesApk.apk="$HOME/.android-certs/releasekey"   --extra_apks HalfSheetUX.apk="$HOME/.android-certs/releasekey"   --extra_apks OsuLogin.apk="$HOME/.android-certs/releasekey"   --extra_apks SafetyCenterResources.apk="$HOME/.android-certs/releasekey"   --extra_apks ServiceConnectivityResources.apk="$HOME/.android-certs/releasekey"   --extra_apks ServiceUwbResources.apk="$HOME/.android-certs/releasekey"   --extra_apks ServiceWifiResources.apk="$HOME/.android-certs/releasekey"   --extra_apks WifiDialog.apk="$HOME/.android-certs/releasekey"   --extra_apex_payload_key com.android.adbd.apex="$HOME/.android-certs/apex_payload.pem"   "${TARGET_FILES}"   out/signed_release/signed-target_files.zip

img_from_target_files out/signed_release/signed-target_files.zip out/signed_release/signed-img.zip
unzip -o out/signed_release/signed-img.zip system.img product.img -d out/signed_release/
```

## 5. 플래싱 절차

부트로더가 언락된 상태여야 하며, 작업 전 순정 `boot`, `vendor_boot`, `vbmeta`, `logo`, `nvram` 등 주요 파티션을 백업해야 합니다.

1. 부트로더(`fastboot`) 모드에서 `vbmeta`(`--flags 1` 서명본)와 리커버리용 `vendor_boot`를 플래싱합니다.
   ```bash
   fastboot flash vbmeta vbmeta_q100_flags1.img
   fastboot flash vendor_boot lineage_Q100_vendor_boot.img
   fastboot reboot fastboot
   ```
2. `fastbootd` 모드에서 상단 OS 동적 파티션(`system`, `product`)을 플래싱합니다.
   ```bash
   fastboot flash system system.img
   fastboot flash product product.img
   ```
3. 최초 설치 시 데이터를 초기화한 뒤 재부팅합니다.
   ```bash
   fastboot -w
   fastboot reboot
   ```

## 6. 부트 로고(`logo.img`) 교체 안내

UNIWA Q100의 부트 로고는 MediaTek 단일 `logo` 파티션(`/dev/block/by-name/logo`, 720x672 BGRA 프레임 구성)에 저장됩니다.

1. 교체 전 반드시 순정 `logo` 파티션을 백업합니다.
2. 부트로더(`fastboot`) 모드에서 준비한 `logo.img`를 플래싱합니다.
   ```bash
   fastboot flash logo logo.img
   fastboot reboot
   ```
3. 순정 부트 로고로 되돌리려면 백업해 둔 원본 이미지를 같은 명령으로 다시 플래싱합니다.
   ```bash
   fastboot flash logo stock_logo.img
   fastboot reboot
   ```

## 7. 물리 키보드 입력기(`Q100PhysicalIme`) 설치

부팅 완료 후 물리 QWERTY 한글/영문 입력기를 설치하고 시스템 입력 방법으로 활성화합니다.

```bash
adb install -r ime_q100/out/Q100PhysicalIme.apk
```

설치 후 **설정 → 시스템 → 언어 및 입력**에서 `Q100 물리 키보드`를 활성화합니다.

## 8. 보안 안내

- 개인 서명키(`.pk8`, `.jks`, `.keystore`, `.pem`, `.android-certs`) 및 기기 고유 정보(IMEI, MAC, NVRAM)는 공개 저장소에 절대 커밋하지 마십시오.
