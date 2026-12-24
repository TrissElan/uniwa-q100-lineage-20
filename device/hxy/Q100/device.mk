LOCAL_PATH := device/hxy/Q100

# Shipping API level & Treble VNDK (stock vendor is Android 12 / API 31)
PRODUCT_SHIPPING_API_LEVEL := 31
TARGET_FLATTEN_APEX := false
PRODUCT_USE_DYNAMIC_PARTITIONS := true
PRODUCT_EXTRA_VNDK_VERSIONS := 30 31 32

# Build only upper OS partitions (preserve stock vendor/vendor_dlkm/odm_dlkm/boot)
PRODUCT_BUILD_VENDOR_IMAGE := false
PRODUCT_BUILD_SUPER_PARTITION := false
PRODUCT_BUILD_CACHE_IMAGE := false
PRODUCT_BUILD_USERDATA_IMAGE := false

# Prebuilt APK/copy compatibility
DISABLE_ARTIFACT_PATH_REQUIREMENTS := true
PRODUCT_BROKEN_VERIFY_USES_LIBRARIES := true

# Display density (720x672, 192dpi default; 168/192/216/240 slider)
PRODUCT_AAPT_CONFIG := normal
PRODUCT_AAPT_PREF_CONFIG := hdpi

# Properties
PRODUCT_PRODUCT_PROPERTIES += \
    ro.apex.updatable=true \
    ro.telephony.sim.count=2 \
    ro.sf.lcd_density=192 \
    ro.crypto.metadata_init_delete_all_keys.enabled=false

# Bluetooth profiles (Android 13 requires explicit enablement with Android 12 stock vendor)
PRODUCT_PRODUCT_PROPERTIES += \
    bluetooth.device.class_of_device=90,2,12 \
    bluetooth.profile.asha.central.enabled=true \
    bluetooth.profile.a2dp.source.enabled=true \
    bluetooth.profile.avrcp.target.enabled=true \
    bluetooth.profile.bas.client.enabled=true \
    bluetooth.profile.gatt.enabled=true \
    bluetooth.profile.hfp.ag.enabled=true \
    bluetooth.profile.hid.device.enabled=true \
    bluetooth.profile.hid.host.enabled=true \
    bluetooth.profile.map.server.enabled=true \
    bluetooth.profile.opp.enabled=true \
    bluetooth.profile.pan.nap.enabled=true \
    bluetooth.profile.pan.panu.enabled=true \
    bluetooth.profile.pbap.server.enabled=true \
    bluetooth.profile.sap.server.enabled=true

PRODUCT_SYSTEM_DEFAULT_PROPERTIES += \
    ro.apex.updatable=true \
    ro.telephony.sim.count=2 \
    persist.vendor.ims_support=1 \
    persist.dbg.volte_avail_ovr=1 \
    persist.dbg.vt_avail_ovr=1 \
    persist.bluetooth.system_audio_hal.enabled=true \
    persist.bluetooth.a2dp_offload.disabled=true

# Overlays & System packages
PRODUCT_PACKAGES += \
    FrameworksResQ100 \
    LineageSDKResQ100 \
    SystemUIResQ100 \
    TelephonyResQ100 \
    CarrierConfigResQ100 \
    DialerResQ100 \
    SettingsResQ100 \
    Q100ScreenMode \
    audio.sysbta.default \
    android.hardware.bluetooth.audio-service-system \
    netutils-wrapper-1.0 \
    com.android.nfc_extras \
    Tag \
    Stk \
    fastbootd \
    update_engine \
    update_engine_sideload \
    update_verifier \
    otapreopt_script \
    checkpoint_gc

# Physical QWERTY keyboard (aw9523b-key), side custom key & capacitive touchpad (hyn2_ts_pad)
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/configs/keylayout/aw9523b-key.kl:$(TARGET_COPY_OUT_SYSTEM)/usr/keylayout/aw9523b-key.kl \
    $(LOCAL_PATH)/configs/keychars/aw9523b-key.kcm:$(TARGET_COPY_OUT_SYSTEM)/usr/keychars/aw9523b-key.kcm \
    $(LOCAL_PATH)/configs/idc/aw9523b-key.idc:$(TARGET_COPY_OUT_SYSTEM)/usr/idc/aw9523b-key.idc \
    $(LOCAL_PATH)/configs/keylayout/soc_odm_custom-key.kl:$(TARGET_COPY_OUT_SYSTEM)/usr/keylayout/soc_odm_custom-key.kl \
    $(LOCAL_PATH)/configs/idc/hyn2_ts_pad.idc:$(TARGET_COPY_OUT_SYSTEM)/usr/idc/hyn2_ts_pad.idc

# Hardware feature overrides (no fingerprint sensor) & IMS privapp permissions
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/configs/init/skip_mount.cfg:$(TARGET_COPY_OUT_SYSTEM_EXT)/etc/init/config/skip_mount.cfg \
    $(LOCAL_PATH)/configs/permissions/unavailable_features_q100.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/permissions/unavailable_features_q100.xml \
    $(LOCAL_PATH)/configs/permissions/unavailable_features_q100.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/unavailable_features_q100.xml \
    $(LOCAL_PATH)/configs/permissions/privapp-permissions-q100.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/privapp-permissions-q100.xml \
    $(LOCAL_PATH)/configs/display/display_settings.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/display_settings.xml \
    $(LOCAL_PATH)/configs/display/display_id_0.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/displayconfig/display_id_0.xml \
    $(LOCAL_PATH)/bluetooth/audio/config/sysbta_audio_policy_configuration.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/sysbta_audio_policy_configuration.xml \
    $(LOCAL_PATH)/bluetooth/audio/config/sysbta_audio_policy_configuration_7_0.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/sysbta_audio_policy_configuration_7_0.xml

# Complete Lineage Recovery modules for vendor_boot
PRODUCT_PACKAGES += \
    adbd.recovery \
    android.hardware.boot@1.2-mtkimpl.recovery \
    android.hardware.fastboot@1.1-impl-mock \
    android.hardware.health@2.0-impl-default.recovery \
    cgroups.recovery.json \
    charger.recovery \
    create_pl_dev.recovery \
    init_second_stage.recovery \
    ld.config.recovery.txt \
    linker.recovery \
    otacerts.recovery \
    recovery \
    servicemanager.recovery \
    shell_and_utilities_recovery \
    snapuserd.recovery \
    watchdogd.recovery

PRODUCT_VENDOR_PROPERTIES += \
    ro.recovery.usb.vid=18D1 \
    ro.recovery.usb.adb.pid=D001 \
    ro.recovery.usb.fastboot.pid=4EE0

# Recovery USB init script
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/recovery/root/init.recovery.mt6789.rc:$(TARGET_COPY_OUT_RECOVERY)/root/init.recovery.mt6789.rc

# Soong namespaces
PRODUCT_SOONG_NAMESPACES += \
    $(LOCAL_PATH) \
    vendor/hxy/Q100 \
    hardware/mediatek

# Inherit Q100 upper-OS IMS/VoLTE & ST21NFC vendor blobs
$(call inherit-product, vendor/hxy/Q100/Q100-vendor.mk)
