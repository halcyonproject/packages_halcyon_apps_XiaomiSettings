#
# SPDX-FileCopyrightText: Halcyon Project
# SPDX-License-Identifier: Apache-2.0
#

SYSTEM_EXT_PUBLIC_SEPOLICY_DIRS += \
    packages/halcyon/apps/XiaomiSettings/sepolicy/public

SYSTEM_EXT_PRIVATE_SEPOLICY_DIRS += \
    packages/halcyon/apps/XiaomiSettings/sepolicy/private

BOARD_VENDOR_SEPOLICY_DIRS += \
    packages/halcyon/apps/XiaomiSettings/sepolicy/vendor/common

ifeq ($(BOARD_USES_QCOM_HARDWARE),true)
BOARD_VENDOR_SEPOLICY_DIRS += \
    packages/halcyon/apps/XiaomiSettings/sepolicy/vendor/qcom
else ifneq ($(filter mt%,$(TARGET_BOARD_PLATFORM)),)
BOARD_VENDOR_SEPOLICY_DIRS += \
    packages/halcyon/apps/XiaomiSettings/sepolicy/vendor/mtk
endif
