package com.medwand.clientapp.bluetooth

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_FIRMWARE_VERSION
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_MANUFACTURER_NAME
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_MODEL_NUMBER
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_SERIAL_NUMBER
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_SYSTEM_ID
import com.medwand.clientapp.bluetooth.MwBleConstants.GAS_APPEARANCE
import com.medwand.clientapp.bluetooth.MwBleConstants.GAS_DEVICE_NAME
import java.util.concurrent.TimeUnit

data class MwBleObject(
    val address: String,
    var device: BluetoothDevice,
    @Transient
    var gatt: BluetoothGatt? = null,
    @Transient
    var pendingReadCharacteristics: MutableSet<BluetoothGattCharacteristic>? = null,
    @Transient
    var pendingNotifyCharacteristics: MutableSet<BluetoothGattCharacteristic>? = null,
    var connectionState: ConnectionState = ConnectionState.OFFLINE,
    var unBondedTime: Long? = null,
    // Device Information Service properties
    var systemId: Int? = null,
    var modelNumber: String? = null,
    var serialNumber: String? = null,
    var firmwareVersion: String? = null,
    var manufacturerName: String? = null,
    // Other properties
    var deviceName: String? = null,
    var appearance: Int? = null,
) {

    fun createPendingReadCharacteristics(gatt: BluetoothGatt) : MutableSet<BluetoothGattCharacteristic> {
        val characteristics: MutableSet<BluetoothGattCharacteristic> = mutableSetOf()
        gatt.findCharacteristic(DIS_SYSTEM_ID)?.let { characteristics.add(it) }
        gatt.findCharacteristic(DIS_MODEL_NUMBER)?.let { characteristics.add(it) }
        gatt.findCharacteristic(DIS_SERIAL_NUMBER)?.let { characteristics.add(it) }
        gatt.findCharacteristic(DIS_FIRMWARE_VERSION)?.let { characteristics.add(it) }
        gatt.findCharacteristic(DIS_MANUFACTURER_NAME)?.let { characteristics.add(it) }
        gatt.findCharacteristic(GAS_DEVICE_NAME)?.let { characteristics.add(it) }
        gatt.findCharacteristic(GAS_APPEARANCE)?.let { characteristics.add(it) }
        return characteristics
    }

    override fun equals(other: Any?): Boolean {
        if (other !is MwBleObject) return false
        return this.address == other.address &&
                this.systemId == other.systemId &&
                this.modelNumber == other.modelNumber &&
                this.serialNumber == other.serialNumber &&
                this.firmwareVersion == other.firmwareVersion &&
                this.manufacturerName == other.manufacturerName &&
                this.deviceName == other.deviceName &&
                this.appearance == other.appearance
    }

    enum class ConnectionState {
        OFFLINE,
        UNBONDED,
        CONNECTING,
        ONLINE,
    }

    fun hasDeviceExpired(): Boolean = unBondedTime?.let {(System.currentTimeMillis() - it) > TimeUnit.DAYS.toMillis(30)} ?: false

    fun isSpiroLinkSpirometer(): Boolean = manufacturerName == "Dialog Semi" && modelNumber == "DA14531"

    fun isForaP20bBloodPressure(): Boolean = deviceName == "FORA P20"

    fun isOmronBloodPressure(): Boolean = modelNumber == "BP7000" || modelNumber == "EVOLV" || modelNumber == "HEM-7600T" || modelNumber == "M4 Intelli IT"

    fun isForaTngScale550(): Boolean = deviceName == "TNG SCALE"

    fun isForaV10Glucometer(): Boolean = deviceName == "FORA PREMIUM V10"
}