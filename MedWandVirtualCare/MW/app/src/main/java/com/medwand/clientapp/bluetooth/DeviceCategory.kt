package com.medwand.clientapp.bluetooth

import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.le.ScanFilter
import android.util.Log
import com.medwand.clientapp.bluetooth.MwBleConstants.BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.BLOOD_PRESSURE_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.DEVICE_INFORMATION_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.GENERIC_ATTRIBUTE_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.GLUCOMETER_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.GLUCOSE_MEASUREMENT_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.GLUCOSE_MEASUREMENT_CONTEXT_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.GLUCOSE_RACP_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.SPIROLINK_READ_WRITE_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.SPIROMETER_GENERIC_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.SPIROMETER_MAIN_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.WEIGHT_SCALE_GENERIC_SERVICE
import com.medwand.clientapp.bluetooth.MwBleConstants.WEIGHT_SCALE_MEASUREMENT_CHARACTERISTIC

enum class DeviceCategory {
    BLOOD_PRESSURE,
    GLUCOMETER,
    WEIGHT_SCALE,
    SPIROMETER,
    UNKNOWN;

    fun getScanFilters() : List<ScanFilter> {
        val scanFilters = arrayListOf<ScanFilter>()
        when (this) {
            BLOOD_PRESSURE -> {
                //scanFilters.add(ScanFilter.Builder().setServiceUuid(DEVICE_INFORMATION_SERVICE).build())
                scanFilters.add(ScanFilter.Builder().setServiceUuid(BLOOD_PRESSURE_SERVICE).build())
            }
            GLUCOMETER -> {
                //scanFilters.add(ScanFilter.Builder().setServiceUuid(DEVICE_INFORMATION_SERVICE).build())
                scanFilters.add(ScanFilter.Builder()
                    .setServiceUuid(GLUCOMETER_SERVICE)
                    //.setServiceUuid(GENERIC_ATTRIBUTE_SERVICE)
                    .build()
                )
            }
            WEIGHT_SCALE -> {
                //scanFilters.add(ScanFilter.Builder().setServiceUuid(DEVICE_INFORMATION_SERVICE).build())
                scanFilters.add(ScanFilter.Builder().setServiceUuid(WEIGHT_SCALE_GENERIC_SERVICE).build())
            }
            SPIROMETER -> {
                //scanFilters.add(ScanFilter.Builder().setServiceUuid(DEVICE_INFORMATION_SERVICE).build())
                scanFilters.add(ScanFilter.Builder().setServiceUuid(SPIROMETER_MAIN_SERVICE).build())
                scanFilters.add(ScanFilter.Builder().setServiceUuid(SPIROMETER_GENERIC_SERVICE).build())
            }
            UNKNOWN -> {}
        }
        return scanFilters
    }
    fun getNotifyCharacteristics(gatt: BluetoothGatt) : MutableSet<BluetoothGattCharacteristic> {
        val characteristics = mutableSetOf<BluetoothGattCharacteristic>()
        when (this) {
            BLOOD_PRESSURE -> {
                gatt.findCharacteristic(BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC)?.let { characteristics.add(it) }
                //gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { characteristics.add(it) }
            }
            GLUCOMETER -> {
                gatt.findCharacteristic(GLUCOSE_MEASUREMENT_CHARACTERISTIC)?.let { characteristics.add(it) }
                gatt.findCharacteristic(GLUCOSE_MEASUREMENT_CONTEXT_CHARACTERISTIC)?.let { characteristics.add(it) }
                //gatt.findCharacteristic(GLUCOSE_RACP_CHARACTERISTIC)?.let { characteristics.add(it) }
            }
            WEIGHT_SCALE -> {
                gatt.findCharacteristic(WEIGHT_SCALE_MEASUREMENT_CHARACTERISTIC)?.let { characteristics.add(it) }
            }
            SPIROMETER -> {
                gatt.findCharacteristic(SPIROLINK_READ_WRITE_CHARACTERISTIC)?.let { characteristics.add(it) }
            }
            UNKNOWN -> {
                Log.e("DeviceCategory", "Unknown Device Type")
            }
        }
        return characteristics
    }

    companion object {
        fun getDeviceCategory(mwBleObject: MwBleObject) : DeviceCategory {
            when (mwBleObject.appearance) {
                in 0x0380..0x03BF -> return BLOOD_PRESSURE
                in 0x0400..0x043F -> return GLUCOMETER
                in 0x0C80..0x0CBF -> return WEIGHT_SCALE
                in 0x0DC0..0x0DFF -> return SPIROMETER
                else -> {
                    Log.d("DeviceCategory", "deviceName = ${mwBleObject.deviceName}")
                    // Fora Premium V10 does not set its appearance property correctly, so use its device name
                    if (mwBleObject.deviceName == "FORA PREMIUM V10") return GLUCOMETER
                    else if (mwBleObject.isForaP20bBloodPressure()) return BLOOD_PRESSURE
                    else if (mwBleObject.isSpiroLinkSpirometer()) return SPIROMETER
                    return UNKNOWN
                }
            }
        }
    }
}