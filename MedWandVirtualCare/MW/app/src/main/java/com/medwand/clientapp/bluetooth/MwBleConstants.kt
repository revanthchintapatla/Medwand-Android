package com.medwand.clientapp.bluetooth

import android.os.ParcelUuid
import java.util.*

object MwBleConstants {

    // Services
    val DEVICE_INFORMATION_SERVICE = ParcelUuid.fromString("0000180a-0000-1000-8000-00805f9b34fb")
    val GENERIC_ATTRIBUTE_SERVICE = ParcelUuid.fromString("00001800-0000-1000-8000-00805f9b34fb")
    val GLUCOMETER_SERVICE = ParcelUuid.fromString("00001808-0000-1000-8000-00805f9b34fb")
    val SPIROMETER_GENERIC_SERVICE = ParcelUuid.fromString("00001801-0000-1000-8000-00805f9b34fb")
    val SPIROMETER_MAIN_SERVICE = ParcelUuid.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")
    val BLOOD_PRESSURE_SERVICE = ParcelUuid.fromString("00001810-0000-1000-8000-00805f9b34fb")
    val WEIGHT_SCALE_GENERIC_SERVICE = ParcelUuid.fromString("0000181d-0000-1000-8000-00805f9b34fb")

    // Characteristics
    val DIS_SYSTEM_ID = UUID.fromString("00002a23-0000-1000-8000-00805f9b34fb")
    val DIS_MODEL_NUMBER = UUID.fromString("00002a24-0000-1000-8000-00805f9b34fb")
    val DIS_SERIAL_NUMBER = UUID.fromString("00002a25-0000-1000-8000-00805f9b34fb")
    val DIS_FIRMWARE_VERSION = UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb")
    val DIS_MANUFACTURER_NAME = UUID.fromString("00002a29-0000-1000-8000-00805f9b34fb")
    val GAS_DEVICE_NAME = UUID.fromString("00002a00-0000-1000-8000-00805f9b34fb")
    val GAS_APPEARANCE = UUID.fromString("00002a01-0000-1000-8000-00805f9b34fb")
    val GLUCOSE_MEASUREMENT_CHARACTERISTIC = UUID.fromString("00002a18-0000-1000-8000-00805f9b34fb")
    val GLUCOSE_MEASUREMENT_CONTEXT_CHARACTERISTIC = UUID.fromString("00002a34-0000-1000-8000-00805f9b34fb")
    val GLUCOSE_RACP_CHARACTERISTIC = UUID.fromString("00002a52-0000-1000-8000-00805f9b34fb")
    val BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC = UUID.fromString("00002a35-0000-1000-8000-00805f9b34fb")
    val WEIGHT_SCALE_MEASUREMENT_CHARACTERISTIC = UUID.fromString("00002a9d-0000-1000-8000-00805f9b34fb")
    // Fora only
    val FORA_CUSTOM_CHARACTERISTIC = UUID.fromString("00001524-1212-efde-1523-785feabcd123")
    // SpiroLink
    val SPIROLINK_READ_WRITE_CHARACTERISTIC = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    // Fora Commands
    val COMMAND_GET_MODEL = byteArrayOf(81, (0x24).toByte(), 0, 0, 0, 0, 163.toByte(), (0x18).toByte())
    val COMMAND_SERIAL_NUMBER_1 = byteArrayOf(81.toByte(), 0x27.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 163.toByte(), 27.toByte())
    val COMMAND_SERIAL_NUMBER_2 = byteArrayOf(81.toByte(), 0x28.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 163.toByte(), 28.toByte())
    val COMMAND_GET_RECORDS = byteArrayOf(81.toByte(), 43.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 163.toByte(), 31.toByte())
    val COMMAND_TURN_OFF = byteArrayOf(81.toByte(), 80.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 0.toByte(), 163.toByte(), 68.toByte())
    val COMMAND_CLEAR_MEMORY = byteArrayOf(0x51.toByte(), 0x52.toByte(), 0x1.toByte(), 0x00.toByte(), 0x00.toByte(), 0x00, 163.toByte(), 0x47.toByte())
    val COMMAND_P20B_RECORD_DATA = byteArrayOf(81.toByte(), 38.toByte(), 0, 0, 0, 0, 163.toByte(), 26.toByte())
    val COMMAND_TNG_SCALE_550_RECORD_DATA = byteArrayOf(81.toByte(), 113.toByte(), 2.toByte(), 0, 0, 163.toByte(), 103.toByte())
}