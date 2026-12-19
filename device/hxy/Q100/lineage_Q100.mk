# Inherit AOSP 64/32-bit handheld base
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/handheld_system.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/telephony_system.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/languages_default.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/updatable_apex.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/media_system_ext.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/handheld_system_ext.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/telephony_system_ext.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/handheld_product.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/telephony_product.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/media_product.mk)

# Inherit LineageOS full phone configuration
$(call inherit-product, vendor/lineage/config/common_full_phone.mk)

# Inherit UNIWA Q100 device configuration
$(call inherit-product, device/hxy/Q100/device.mk)

# Hardware TrustKernel TEE license & KeyMint keybox identity (reeder S19 Max Pro S Zoom)
PRODUCT_NAME := lineage_Q100
PRODUCT_DEVICE := Q100
PRODUCT_BRAND := reeder
PRODUCT_MANUFACTURER := reeder
PRODUCT_MODEL := S19 Max Pro S Zoom

PRODUCT_SYSTEM_BRAND := reeder
PRODUCT_SYSTEM_MANUFACTURER := reeder
PRODUCT_SYSTEM_MODEL := S19 Max Pro S Zoom
PRODUCT_SYSTEM_DEVICE := S19_Max_Pro_S_Zoom
PRODUCT_SYSTEM_NAME := S19_Max_Pro_S_Zoom

PRODUCT_BUILD_PROP_OVERRIDES += \
    PRIVATE_BUILD_DESC="sys_mssi_64_cn_armv82-user 13 TP1A.220624.014 2025494 release-keys" \
    TARGET_DEVICE=S19_Max_Pro_S_Zoom \
    TARGET_PRODUCT=S19_Max_Pro_S_Zoom

BUILD_FINGERPRINT := reeder/S19_Max_Pro_S_Zoom/S19_Max_Pro_S_Zoom:13/TP1A.220624.014/2025494:user/release-keys

PRODUCT_GMS_CLIENTID_BASE := android-reeder
