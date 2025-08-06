package com.medwand.clientapp.bluetooth

import com.medwand.clientapp.utility.Constants

enum class DeviceType(val makeModel: String?, val deviceCategory: DeviceCategory) {
    ACCU_CHEK_GLUCOMETER(Constants.ACCU_CHEK_NAME, DeviceCategory.GLUCOMETER),
    OTHER_GLUCOMETER(null, DeviceCategory.GLUCOMETER)
}