package com.medwand.clientapp.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.medwand.clientapp.bluetooth.MwBleConstants.BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_CLEAR_MEMORY
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_GET_MODEL
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_GET_RECORDS
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_P20B_RECORD_DATA
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_SERIAL_NUMBER_1
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_SERIAL_NUMBER_2
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_TNG_SCALE_550_RECORD_DATA
import com.medwand.clientapp.bluetooth.MwBleConstants.COMMAND_TURN_OFF
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_FIRMWARE_VERSION
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_MANUFACTURER_NAME
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_MODEL_NUMBER
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_SERIAL_NUMBER
import com.medwand.clientapp.bluetooth.MwBleConstants.DIS_SYSTEM_ID
import com.medwand.clientapp.bluetooth.MwBleConstants.FORA_CUSTOM_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.GAS_APPEARANCE
import com.medwand.clientapp.bluetooth.MwBleConstants.GAS_DEVICE_NAME
import com.medwand.clientapp.bluetooth.MwBleConstants.GLUCOSE_MEASUREMENT_CHARACTERISTIC
import com.medwand.clientapp.bluetooth.MwBleConstants.SPIROLINK_READ_WRITE_CHARACTERISTIC
import com.medwand.clientapp.ui.fragments.bluetooth.GlucometerReading
import com.medwand.clientapp.ui.fragments.bluetooth.readingtype.BloodPressureReading
import com.medwand.clientapp.ui.fragments.bluetooth.readingtype.SpirometerReading
import com.medwand.clientapp.ui.fragments.bluetooth.readingtype.WeightScaleReading
import com.medwand.clientapp.utility.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.pow

@SuppressLint("MissingPermission")
class MwBleManager(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    val bleScanner = bluetoothAdapter.bluetoothLeScanner
    private var callbacks: MutableSet<Callback> = mutableSetOf()
    var knownDevices: HashMap<String, MwBleObject> = getKnownDevicesHashMap()
    var currentDevice: MwBleObject? = null
        private set
    var isScanning = false
    var isFirstScanDeviceFound = false
    var isClearingPendingReadings = false
    var isDisconnectingForCheckDevice = false
    var scanCallback : ScanCallback? = null
    var isReceivingMultipleBuffers : Boolean = false
    var appendableReadingByteList : MutableList<Byte>? = null
    var isWaitingForDisconnect : Boolean = false
    private var currentState : BleManagerState = BleManagerState.CONNECTING_KNOWN_DEVICES
    enum class BleManagerState {
        CONNECTING_KNOWN_DEVICES,
        CONNECTING_NEW_DEVICE,
        CONNECTING_FOR_READING
    }

    private val connectionEventListener = ConnectionEventListener()

    init {
        connectionEventListener.onConnectionSetupComplete = { gatt -> handleConnectionSetupComplete(gatt) }
        connectionEventListener.onDisconnect = { device -> handleDisconnectedDevice(device) }
        connectionEventListener.onDisconnectNotConnected = { device -> handleDisconnectedDevice(device) }
        connectionEventListener.onCharacteristicRead = {device, characteristic, value ->
            when (currentState) {
                BleManagerState.CONNECTING_FOR_READING, //-> handleCharacteristicReadForReading(device, characteristic, value)
                BleManagerState.CONNECTING_KNOWN_DEVICES -> handleCharacteristicRead(device, characteristic, value)
                BleManagerState.CONNECTING_NEW_DEVICE -> handleCharacteristicReadInfoOnly(device, characteristic, value)
            }
        }
        connectionEventListener.onNotificationsEnabled = {device, characteristic ->
            when (currentState) {
                BleManagerState.CONNECTING_FOR_READING,
                BleManagerState.CONNECTING_KNOWN_DEVICES -> handleNotificationEnabledKnownDevice(device, characteristic)
                BleManagerState.CONNECTING_NEW_DEVICE -> handleNotificationEnabledNewDevice(device, characteristic)
            }
        }
        connectionEventListener.onCharacteristicChanged = { device, characteristic, value -> handleCharacteristicChanged(device, characteristic, value)  }
        connectionEventListener.onStatusCode = { status -> callbacks.forEach { callback -> callback.onStatusCode?.invoke(status) }}
        connectionEventListener.onBondStateChanged = { device, bondState -> handleBondStateChanged(device, bondState)}
        ConnectionManager.registerListener(connectionEventListener)

        // Remove expired devices from cache
        knownDevices.forEach { if (it.value.hasDeviceExpired()) removeKnownDeviceFromCache(it.value) }
        // Remove expired devices from knownDevices
        knownDevices.values.removeIf { it.hasDeviceExpired() }
        // Populate device property, and mark unbonded devices
        knownDevices.forEach {
            it.value.device = bluetoothAdapter.getRemoteDevice(it.value.address)
            if (!bluetoothAdapter.bondedDevices.contains(it.value.device)) {
                it.value.connectionState = MwBleObject.ConnectionState.UNBONDED
                if (it.value.unBondedTime == null) it.value.unBondedTime = System.currentTimeMillis()
                addKnownDeviceToCache(it.value)
                Log.d("KnownDevice", "Updated UNBONDED status in cache for ${it.value.address}")
            }
        }
    }

//    private fun isBluetoothEnabled(): Boolean {
//        val permissions = UtilityManager.getBlePermissionListForApiLevel()
//        return bluetoothAdapter.isEnabled && UtilityManager.hasPermissions(context, permissions)
//    }

    fun searchForKnownDevices(timeoutSeconds: Int, deviceCategory: DeviceCategory?) {
        currentState = BleManagerState.CONNECTING_KNOWN_DEVICES
        currentDevice = null
        CoroutineScope(Dispatchers.IO).launch {
            var isTimedOut = false
            val startTime = System.currentTimeMillis()
            isScanning = true
            var lastScannedTime : Long? = null
            while (!isTimedOut && isScanning) {
                if (lastScannedTime == null || System.currentTimeMillis() - lastScannedTime > 10000) {
                    Log.d("KnownDevices", "Starting Search...")
                    lastScannedTime = System.currentTimeMillis()

                    knownDevices
                        .filter {
                            when (deviceCategory) {
                                DeviceCategory.BLOOD_PRESSURE -> it.value.isForaP20bBloodPressure()
                                DeviceCategory.WEIGHT_SCALE -> it.value.isForaTngScale550()
                                DeviceCategory.SPIROMETER -> it.value.isSpiroLinkSpirometer()
                                DeviceCategory.GLUCOMETER -> it.value.isForaV10Glucometer()
                                DeviceCategory.UNKNOWN -> false
                                null -> false
                            } || it.value.appearance.let { appearance -> DeviceCategory.getDeviceCategory(it.value) } == deviceCategory
                        }
                        .forEach {
                            Log.d("MwBleManager", "Trying to connect to ${it.value.deviceName}")
                            when (it.value.connectionState) {
                                MwBleObject.ConnectionState.OFFLINE -> {
                                    it.value.connectionState = MwBleObject.ConnectionState.CONNECTING
                                    ConnectionManager.connect(it.value.device, context)
                                }

                                MwBleObject.ConnectionState.UNBONDED -> {
                                    callbacks.forEach { callback -> callback.onUnBondedDeviceFound?.invoke(it.value) }
                                }

                                else -> {/* Do Nothing */ }
                            }
                        }
                }
                val timerCount : Int = timeoutSeconds - ((System.currentTimeMillis() - startTime) / 1000).toInt()
                callbacks.forEach { it.onKnownDevicesTimerTick?.invoke(timerCount) }
                isTimedOut = (System.currentTimeMillis() - startTime) > (timeoutSeconds * 1000)
                delay(100)
            }
            Log.d("KnownDevices", "Stopped Search...")
            if (isTimedOut) callbacks.forEach { it.onSearchTimeOut?.invoke() }
        }
    }

    fun searchForNewDevices(deviceCategory: DeviceCategory?, excludedDevices: List<MwBleObject>) {
        currentState = BleManagerState.CONNECTING_NEW_DEVICE
        isFirstScanDeviceFound = false
        val scanFilters = deviceCategory?.getScanFilters()
        val scanSettings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        scanCallback = object:ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                super.onScanResult(callbackType, result)
                Log.d("MwBleManager", "onScanResult() device name: " + result?.device?.name)
                result?.device?.let {
                    if (isFirstScanDeviceFound) return
                    val foundDevice = MwBleObject(it.address, it)
                    if (excludedDevices.contains(foundDevice)) return
                    stopScanning()
                    isFirstScanDeviceFound = true
                    currentDevice = foundDevice
                    Log.d("MwBleManager", "isDisconnectingForCheckDevice = true")
                    isDisconnectingForCheckDevice = true // For Omron BP7000 disconnect - other devices ignore this
                    ConnectionManager.connect(it, context)
                }
            }

            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                callbacks.forEach { callback -> callback.onScanFailed?.invoke() }
            }
        }
        isScanning = true
        bleScanner.startScan(scanFilters, scanSettings, scanCallback)
    }

    fun connectDevice() {
        currentState = BleManagerState.CONNECTING_FOR_READING
        if (currentDevice == null) return
        isFirstScanDeviceFound = false
        val scanFilters = arrayListOf<ScanFilter>()
        scanFilters.add(ScanFilter.Builder().setDeviceAddress(currentDevice!!.address).build())
        val scanSettings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
        scanCallback = object:ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult?) {
                super.onScanResult(callbackType, result)
                result?.device?.let {
                    if (isFirstScanDeviceFound) return
                    stopScanning()
                    isFirstScanDeviceFound = true
                    currentDevice = knownDevices[it.address]
                    ConnectionManager.connect(it, context)
                }
            }

            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                callbacks.forEach { callback -> callback.onScanFailed?.invoke() }
            }
        }
        isScanning = true
        bleScanner.startScan(scanFilters, scanSettings, scanCallback)
    }

    fun disconnectDevice(mwBleObject: MwBleObject?) {
        mwBleObject?.device?.let { ConnectionManager.teardownConnection(it) }
    }

    fun stopScanning() {
        //if (!isScanning) return
        isScanning = false
        bleScanner.stopScan(scanCallback)
        scanCallback = null
    }

    fun stopSearchingKnownDevices() {
        if (!isScanning) return
        isScanning = false
    }

    fun finishPairingDevice(mwBleObject: MwBleObject?) {
        currentDevice = mwBleObject

        // Only for Omron BP700
        if (currentDevice?.isOmronBloodPressure() == true) {
            if (!bluetoothAdapter.bondedDevices.contains(currentDevice!!.device)) {
                // If it is not paired then reconnect
                ConnectionManager.connect(currentDevice!!.device, context)
                return
            } else {
                // If it is already paired then enable the notify characteristics
                val gatt = currentDevice!!.gatt
                if (gatt != null) currentDevice!!.pendingNotifyCharacteristics = DeviceCategory.getDeviceCategory(currentDevice!!).getNotifyCharacteristics(gatt)
                currentDevice!!.pendingNotifyCharacteristics!!.forEach { characteristic -> ConnectionManager.enableNotificationsClearable(currentDevice!!.device, characteristic) }
                return
            }
        }

        val gatt = mwBleObject?.gatt
        if (gatt != null) mwBleObject.pendingNotifyCharacteristics = DeviceCategory.getDeviceCategory(mwBleObject).getNotifyCharacteristics(gatt)
        if (mwBleObject?.pendingNotifyCharacteristics.isNullOrEmpty()) {
            // We have no notify characteristics to enable - we are done
            mwBleObject?.connectionState = MwBleObject.ConnectionState.ONLINE
            if (mwBleObject != null) callbacks.forEach {
                    callback -> callback.onNewDeviceConnected?.invoke(mwBleObject)
            }
        } else {
            // We have notify characteristics to enable - trigger each of them
            mwBleObject?.pendingNotifyCharacteristics!!.forEach { ConnectionManager.enableNotificationsClearable(mwBleObject.device, it) }
        }
    }

    fun registerCallback(callback: Callback) {
        if (callbacks.map { it }.contains(callback)) { return }
        callbacks.add(callback)
        callbacks = callbacks.toMutableSet()
    }

    fun unregisterCallback(callback: Callback) {
        // Removing elements while in a loop results in a java.util.ConcurrentModificationException
        var toRemove: Callback? = null
        callbacks.forEach { if (it == callback) toRemove = it }
        toRemove?.let { callbacks.remove(it) }
    }

    fun hasPairedWithWeightScale() : Boolean = knownDevices.filter { it.value.isForaTngScale550() }.isNotEmpty()
    fun getNumberOfKnownDevices(deviceCategory: DeviceCategory?) : Int = knownDevices.filter { DeviceCategory.getDeviceCategory(it.value) == deviceCategory }.size

    private fun handleConnectionSetupComplete(gatt: BluetoothGatt) {
        // Set gatt here so we can use it in handleCharacteristicRead()
        val mwBleObject = when (currentState) {
            BleManagerState.CONNECTING_KNOWN_DEVICES -> knownDevices[gatt.device.address]
            BleManagerState.CONNECTING_NEW_DEVICE,
            BleManagerState.CONNECTING_FOR_READING -> currentDevice
        }
        if (currentState == BleManagerState.CONNECTING_FOR_READING) {
            if (mwBleObject?.isForaV10Glucometer() == true){
                mwBleObject.apply {
                    this.gatt = gatt

                    val userPosition = 1
                    val commandArray = appendOneByteCheckSumToCmd(intArrayOf(81, 38, userPosition, 0, 0, 0, 163))
                    val command = ByteArray(commandArray.size)
                    for (i in commandArray.indices) command[i] = commandArray[i].toByte()

                    gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                        ConnectionManager.enableNotifications(gatt.device, it)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_GET_MODEL)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_SERIAL_NUMBER_1)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_SERIAL_NUMBER_2)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_GET_RECORDS)
                        ConnectionManager.writeCharacteristic(gatt.device, it, command) // request records
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_TURN_OFF)
                    }
                }
            }
            else if (mwBleObject?.isForaP20bBloodPressure() == true) {
                mwBleObject.apply {
                    this.gatt = gatt
                    // Enable notifications and send model command to start series of commands
                    gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                        ConnectionManager.enableNotifications(gatt.device, it)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_GET_MODEL)
                    }
                }
            }
            else if (mwBleObject?.isSpiroLinkSpirometer() == true) {
                mwBleObject.apply {
                    this.gatt = gatt
                    gatt.findCharacteristic(SPIROLINK_READ_WRITE_CHARACTERISTIC)?.let { ConnectionManager.enableNotifications(gatt.device, it)}
                }
            }
            else if (mwBleObject?.isOmronBloodPressure() == true) {
                mwBleObject.apply {
                    this.gatt = gatt
                    gatt.findCharacteristic(BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC)?.let { ConnectionManager.enableNotifications(gatt.device, it)}
                }
            }
            else if (mwBleObject?.isForaTngScale550() == true) {
                mwBleObject.apply {
                    this.gatt = gatt
                    // Enable notifications and send request records command
                    gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                        ConnectionManager.enableNotifications(gatt.device, it)
                        ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_GET_RECORDS)
                    }
                }
            }
            else mwBleObject?.apply {
                this.gatt = gatt
                gatt.findCharacteristic(GLUCOSE_MEASUREMENT_CHARACTERISTIC)?.let { ConnectionManager.enableNotifications(gatt.device, it) }
            }
        }
        else {
            Log.d("MwBleManager", "handleConnectionSetupComplete() isDisconnectingForCheckDevice = $isDisconnectingForCheckDevice")
            if (mwBleObject?.isForaV10Glucometer() == true && currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) {
                currentDevice = mwBleObject
                gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_TURN_OFF) }
                //mwBleObject.let { callbacks.forEach { callback -> callback.onKnownDeviceConnected?.invoke(it) } }
            }
            else if (mwBleObject?.isForaP20bBloodPressure() == true && currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) {
                currentDevice = mwBleObject
                currentDevice?.gatt = gatt
                // Enable notifications and send model command to start series of commands
                gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                    ConnectionManager.enableNotifications(gatt.device, it)
                    ConnectionManager.writeCharacteristic(gatt.device, it, COMMAND_CLEAR_MEMORY)
                }
            }
            else if (mwBleObject?.isOmronBloodPressure() == true && !isDisconnectingForCheckDevice && currentState == BleManagerState.CONNECTING_NEW_DEVICE) {
                ConnectionManager.listenToBondStateChanges(context)
                mwBleObject.device.createBond()
            }
            else mwBleObject?.apply {
                this.gatt = gatt
                this.pendingReadCharacteristics = createPendingReadCharacteristics(gatt)
                this.pendingReadCharacteristics?.forEach { characteristic ->
                    run {
                        Log.d("MwBleManager", "Queue readCharacteristic ${characteristic.uuid}")
                        ConnectionManager.readCharacteristic(gatt.device, characteristic)
                    }
                }
            }
        }
    }

    private fun handleCharacteristicRead(device: BluetoothDevice, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
        Log.d("MwBleManager", "Read Characteristic: " + characteristic.uuid)
        val connectingDevice: MwBleObject? = knownDevices[device.address]
        connectingDevice?.device = device
        val valueUtf8 = value.toString(Charsets.UTF_8)
        val valueInt = value.toInt()
        when (characteristic.uuid) {
            DIS_SYSTEM_ID -> { connectingDevice?.systemId = valueInt }
            DIS_MODEL_NUMBER -> { connectingDevice?.modelNumber = valueUtf8 }
            DIS_SERIAL_NUMBER -> { connectingDevice?.serialNumber = valueUtf8 }
            DIS_FIRMWARE_VERSION -> { connectingDevice?.firmwareVersion = valueUtf8 }
            DIS_MANUFACTURER_NAME -> { connectingDevice?.manufacturerName = valueUtf8 }
            GAS_DEVICE_NAME -> { connectingDevice?.deviceName = valueUtf8 }
            GAS_APPEARANCE -> { connectingDevice?.appearance = valueInt }
        }
        // Remove characteristic we just read from pending list
        connectingDevice?.pendingReadCharacteristics?.remove(characteristic)
        // If we are done reading characteristics, handle enabling notification characteristics
        if (connectingDevice?.pendingReadCharacteristics?.isEmpty() == true) {
            val gatt = knownDevices[device.address]?.gatt
            if (gatt != null) {
                connectingDevice.pendingNotifyCharacteristics = DeviceCategory.getDeviceCategory(connectingDevice).getNotifyCharacteristics(gatt)
                gatt.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { connectingDevice.pendingNotifyCharacteristics!!.add(it) }
            }
            if (connectingDevice.pendingNotifyCharacteristics.isNullOrEmpty()) {
                // We have no notify characteristics to enable - we are done
                connectingDevice.connectionState = MwBleObject.ConnectionState.ONLINE
                if (knownDevices[device.address] != null) callbacks.forEach { callback -> callback.onKnownDeviceComplete?.invoke(connectingDevice) }
            } else {
                // We have notify characteristics to enable - trigger each of them
                connectingDevice.pendingNotifyCharacteristics!!.forEach { ConnectionManager.enableNotifications(device, it) }
            }
        }
    }

    private fun handleCharacteristicReadInfoOnly(device: BluetoothDevice, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
        currentDevice?.device = device
        val valueUtf8 = value.toString(Charsets.UTF_8)
        val valueInt = value.toInt()
        when (characteristic.uuid) {
            DIS_SYSTEM_ID -> { currentDevice?.systemId = valueInt }
            DIS_MODEL_NUMBER -> { currentDevice?.modelNumber = valueUtf8 }
            DIS_SERIAL_NUMBER -> { currentDevice?.serialNumber = valueUtf8 }
            DIS_FIRMWARE_VERSION -> { currentDevice?.firmwareVersion = valueUtf8 }
            DIS_MANUFACTURER_NAME -> { currentDevice?.manufacturerName = valueUtf8 }
            GAS_DEVICE_NAME -> { currentDevice?.deviceName = valueUtf8 }
            GAS_APPEARANCE -> { currentDevice?.appearance = valueInt }
        }
        // Remove characteristic we just read from pending list
        Log.d("MwBleManager", "new device, removing characteristic: ${characteristic.uuid}")
        currentDevice?.pendingReadCharacteristics?.remove(characteristic)
        // If we are done reading characteristics, trigger callback
        if (currentDevice?.pendingReadCharacteristics?.isEmpty() == true) {
            Log.d("MwBleManager", "onScanDiscoveredDevice() callback firing")
            callbacks.forEach { callback -> callback.onScanDiscoveredDevice?.invoke(currentDevice!!.copy())}
            isFirstScanDeviceFound = false

            // Omron BP7000 only - check if we should disconnect and if already paired
            if (currentDevice?.isOmronBloodPressure() == true && isDisconnectingForCheckDevice && !bluetoothAdapter.bondedDevices.contains(currentDevice!!.device)){
                // Disconnect from Omron BP7000 to prevent unwanted pairing request
                Log.d("MwBleManager", "Disconnect Omron BP7000 to prevent pairing request")
                ConnectionManager.teardownConnection(currentDevice!!.device)
            }
            else isDisconnectingForCheckDevice = false
//            Log.d("MwBleManager", "isDisconnectingForCheckDevice = false")
//            isDisconnectingForCheckDevice = false
        }
    }

    private fun handleCharacteristicChanged(device: BluetoothDevice, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
        Log.d("MwBleManager", "handleCharacteristicChanged() uuid:${characteristic.uuid}")
        when(characteristic.uuid) {
            GLUCOSE_MEASUREMENT_CHARACTERISTIC -> {
                val readingValue = bytesToFloat(value[12], value[13])
                val convertedValue : Int = (readingValue * 100000).toInt()
                Log.d("MwBleManager", "read converted value: $convertedValue")
                val reading =
                    GlucometerReading(
                        convertedValue,
                        value.toHexString()
                    )
                callbacks.forEach { callback -> callback.onGlucometerReading?.invoke(reading)}
            }
            FORA_CUSTOM_CHARACTERISTIC -> {
                Log.d("MwBleManager", "Fora Characteristic changed value: ${value.contentToString()}")
                if (currentDevice?.isForaV10Glucometer() == true) {
                    if (value[1] == (0x26).toByte()) { // FORA Glucometer Reading
                        val readingValue = unsignedBytesToInt(value[2], value[3])
                        val reading =
                            GlucometerReading(
                                readingValue,
                                value.toHexString()
                            )
                        callbacks.forEach { callback -> callback.onGlucometerReading?.invoke(reading) }
                    }
                }
                else if (currentDevice?.isForaP20bBloodPressure() == true) {
                    when (value[1]) {
                        (0x052).toByte() -> { // Receive ACK that memory has been cleared -> turn off
                            if (currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) {
                                stopSearchingKnownDevices() // We know we can communicate with the device at this point - stop searching / timer
                                isWaitingForDisconnect = true
                                currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                    ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_TURN_OFF)
                                }
                            }
                        }
                        (84).toByte() -> { // receive deviceModel -> trigger serialNumber1
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_SERIAL_NUMBER_1)
                            }
                        }
                        (39).toByte() -> { // receive serialNumber1 -> trigger serialNumber2
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_SERIAL_NUMBER_2)
                            }
                        }
                        (40).toByte() -> { // receive serialNumber2 -> trigger numRecords
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_GET_RECORDS)
                            }
                        }
                        (43).toByte() -> { // receive numRecords -> trigger readingData
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_P20B_RECORD_DATA)
                            }
                        }
                        (38).toByte() -> { // receive readingData -> parse data -> trigger turnOff
                            val systolic = unsignedByteToInt(value[2])
                            val diastolic = unsignedByteToInt(value[4])
                            val reading = BloodPressureReading(systolic, diastolic)
                            if (currentState == BleManagerState.CONNECTING_FOR_READING) {
                                callbacks.forEach { callback -> callback.onBloodPressureReading?.invoke(reading) }
                                // Turn off device after we have a reading
                                currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                    ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_TURN_OFF)
                                }
                            } else if (currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) {
                                // We only reach this point if the user improperly turned their device on
                                // Close the connection so that they can recover in the long path after short path times out
                                ConnectionManager.teardownConnection(currentDevice!!.device)
                            }
                        }
                    }
                }
                else if (currentDevice?.isForaTngScale550() == true) {
                    if (!isReceivingMultipleBuffers) when (value[1]) {
                        (43).toByte() -> { // receive numRecords -> trigger recordData
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_TNG_SCALE_550_RECORD_DATA)
                            }
                        }
                        (113).toByte() -> {
                            // We are receiving the reading in three separate parts
                            Log.d("MwBleManager", "Receiving Weight Reading")
                            isReceivingMultipleBuffers = true
                            if (appendableReadingByteList == null) appendableReadingByteList = mutableListOf()
                            appendableReadingByteList?.addAll(value.asList())
                        }
                    }
                    else {
                        // When the isReceivingMultipleBuffers flag is true, then append incoming bytes to list
                        appendableReadingByteList!!.addAll(value.asList())
                        // When the list is large enough, then parse out the reading values
                        if (appendableReadingByteList!!.size >= 20) {
                            val kgByte1 : Int = (appendableReadingByteList!![16]).toInt() and 255
                            val kgByte2 : Int = (appendableReadingByteList!![17]).toInt() and 255
                            val weightKg : Double = ((kgByte1 shl 8) + kgByte2).toDouble() * 0.1

                            val lbsByte1 : Int = (appendableReadingByteList!![18]).toInt() and 255
                            val lbsByte2 : Int = (appendableReadingByteList!![19]).toInt() and 255
                            val weightLbs : Double = ((lbsByte1 shl 8) + lbsByte2).toDouble() * 0.1

                            Log.d("MwBleManager", "weightLbs: $weightLbs weightKg: $weightKg")

                            val reading = WeightScaleReading(weightLbs, weightKg)
                            callbacks.forEach { callback -> callback.onWeightScaleReading?.invoke(reading) }
                            // Turn off device after we have a reading
                            currentDevice!!.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let {
                                ConnectionManager.writeCharacteristic(currentDevice!!.device, it, COMMAND_TURN_OFF)
                            }

                            isReceivingMultipleBuffers = false
                            appendableReadingByteList = null
                        }
                    }
                }
            }
            SPIROLINK_READ_WRITE_CHARACTERISTIC -> {
                Log.d("MwBleManager", "SpiroLink Characteristic changed value: ${value.toHexString()}")
                Log.d("MwBleManager", "as string: ${value.toString(Charsets.UTF_8)}")
                val message = value.toString(Charsets.UTF_8)
                if (message.startsWith("#db_sk_b1_ip")){
                    val commandToSend = ("#db_sk_b1_ip,,,,,,,,,,,,,,,,,,,,\r\n")
                    val commandBytes = commandToSend.toByteArray()
                    currentDevice?.gatt?.findCharacteristic(SPIROLINK_READ_WRITE_CHARACTERISTIC)?.let {
                        ConnectionManager.writeCharacteristic(currentDevice!!.device, it, commandBytes)
                    }
                    // If we are connecting a known device and get this message, we are ready to start offloading pending readings
                    if (currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) clearPendingSpirometerReadings()
                } else if (message.startsWith("#db_sk_report_info_b1")) {
                    if (currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) isClearingPendingReadings = true
                    val valuesArray  = message.split(",")
                    val pef = valuesArray[13].toInt()
                    val fev1 = valuesArray[14].toFloat()
                    val fvc = valuesArray[15].toFloat()
                    val commandToSend = "#db_sk_report_info_b1,,,,,11,1," + pef + "," + fev1 + "," + fvc + ",0,\r\n"
                    val commandBytes = commandToSend.toByteArray()
                    currentDevice?.gatt?.findCharacteristic(SPIROLINK_READ_WRITE_CHARACTERISTIC)?.let {
                        ConnectionManager.writeCharacteristic(currentDevice!!.device, it, commandBytes)
                    }
                    Log.d("MwBleManager", "Spirometer Reading PEF:$pef FEV1:$fev1 FVC:$fvc")
                    val spirometerReading = SpirometerReading(pef, fev1, fvc)
                    callbacks.forEach { callback -> callback.onSpirometerReading?.invoke(spirometerReading) }
                }
            }
            BLOOD_PRESSURE_MEASUREMENT_CHARACTERISTIC -> {
                val systolic = bytesToFloat(value[1], value[2])
                val diastolic = bytesToFloat(value[3], value[4])
                val reading = BloodPressureReading(systolic.toInt(), diastolic.toInt())
                callbacks.forEach { callback -> callback.onBloodPressureReading?.invoke(reading) }
            }
        }
    }
    private fun bytesToFloat(b0: Byte, b1: Byte): Float {
        val mantissa: Int = unsignedToSigned(
            unsignedByteToInt(b0)
                    + ((unsignedByteToInt(b1) and 0x0F) shl 8), 12
        )
        val exponent: Int = unsignedToSigned(unsignedByteToInt(b1) shr 4, 4)
        return (mantissa * 10.0.pow(exponent)).toFloat()
    }
    private fun unsignedToSigned(unsigned: Int, size: Int): Int {
        var unsigned = unsigned
        if ((unsigned and (1 shl size - 1)) != 0) {
            unsigned = -1 * ((1 shl size - 1) - (unsigned and ((1 shl size - 1) - 1)))
        }
        return unsigned
    }
    private fun unsignedByteToInt(b: Byte): Int {
        return b.toInt() and 0xFF
    }
    private fun unsignedBytesToInt(b0: Byte, b1: Byte): Int {
        return (unsignedByteToInt(b0) + (unsignedByteToInt(b1) shl 8))
    }

    private fun handleNotificationEnabledKnownDevice(device: BluetoothDevice, characteristic: BluetoothGattCharacteristic) {
        Log.d("MwBleManager", "Notification Enabled Characteristic: " + characteristic.uuid)
        val connectingDevice = knownDevices[device.address]
        connectingDevice?.let {
            it.pendingNotifyCharacteristics?.remove(characteristic)
            if (it.pendingNotifyCharacteristics?.isEmpty() == true) {
                // Try to clear Fora Glucometer records
                if (connectingDevice.isForaV10Glucometer()) {
                    it.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { foraCharacteristic ->
                        ConnectionManager.writeCharacteristic(it.device, foraCharacteristic, COMMAND_TURN_OFF)
                    }
                }
                it.connectionState = MwBleObject.ConnectionState.ONLINE
                addKnownDeviceToCache(it.copy())
                if (knownDevices[device.address] != null) {
                    currentDevice = it
                    // The spirometer/Fora P20b is not done at this point - need to offload pending readings
                    if (!currentDevice!!.isSpiroLinkSpirometer() && !currentDevice!!.isForaP20bBloodPressure())
                        callbacks.forEach { callback -> callback.onKnownDeviceComplete?.invoke(it) }
                }
                knownDevices[it.address] = it
            }
        }
    }

    private fun handleNotificationEnabledNewDevice(device: BluetoothDevice, characteristic: BluetoothGattCharacteristic) {
        currentDevice?.let {
            // When notify characteristic is enabled for Omron BP7000, save to cache and call onNewDeviceConnected()
            if (it.isOmronBloodPressure()) {
                it.connectionState = MwBleObject.ConnectionState.ONLINE
                addKnownDeviceToCache(it.copy())
                // Device is now known
                knownDevices[it.address] = it
                callbacks.forEach { callback -> callback.onNewDeviceConnected?.invoke(it) }
                return
            }
            it.pendingNotifyCharacteristics?.remove(characteristic)
            if (it.pendingNotifyCharacteristics?.isEmpty() == true) {
                // If the device is a SpiroLink spirometer, and is unbonded, then createBond()
                if ((currentDevice!!.isSpiroLinkSpirometer() || currentDevice!!.isForaP20bBloodPressure() || currentDevice!!.isForaTngScale550()) && !bluetoothAdapter.bondedDevices.contains(currentDevice!!.device)) { // Special handling for SpiroLink Spirometer
                    ConnectionManager.listenToBondStateChanges(context)
                    device.createBond()
                }
                else {
                    // Automatically turn Fora TNG Scale off
                    if (it.isForaTngScale550()) {
                        it.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { foraCharacteristic ->
                            ConnectionManager.writeCharacteristic(it.device, foraCharacteristic, COMMAND_TURN_OFF)
                        }
                    }
                    it.connectionState = MwBleObject.ConnectionState.ONLINE
                    addKnownDeviceToCache(it.copy())
                    // Device is now known
                    knownDevices[it.address] = it
                    callbacks.forEach { callback -> callback.onNewDeviceConnected?.invoke(it) }
                }
            }
        }
    }

    // Only used for SpiroLink Spirometer - explicitly calling createBond()
    private fun handleBondStateChanged(device: BluetoothDevice?, bondState: Int) {
        if (device == null) return
        when (bondState) {
            BluetoothDevice.BOND_BONDED -> {
                if (currentDevice?.address == device.address) {
                    // Finished pairing device
                    Log.d("MwBleManager", "Device bonded: ${device.address}")
                    currentDevice?.let {
                        // For Omron BP7000 enable notify characteristic to finish pairing
                        if(it.isOmronBloodPressure()){
                            val gatt = it.gatt
                            if (gatt != null) it.pendingNotifyCharacteristics = DeviceCategory.getDeviceCategory(it).getNotifyCharacteristics(gatt)
                            it.pendingNotifyCharacteristics!!.forEach { characteristic -> ConnectionManager.enableNotificationsClearable(it.device, characteristic) }
                        }
                        // For other devices, add to cache because we are done
                        else {
                            // Automatically turn Fora TNG Scale off
                            if (it.isForaTngScale550()) {
                                it.gatt?.findCharacteristic(FORA_CUSTOM_CHARACTERISTIC)?.let { foraCharacteristic ->
                                    ConnectionManager.writeCharacteristic(it.device, foraCharacteristic, COMMAND_TURN_OFF)
                                }
                            }

                            it.connectionState = MwBleObject.ConnectionState.ONLINE
                            addKnownDeviceToCache(it.copy())
                            // Device is now known
                            knownDevices[it.address] = it
                            ConnectionManager.stopListeningToBondStateChanges(context)
                            callbacks.forEach { callback -> callback.onNewDeviceConnected?.invoke(it) }
                        }
                    }
                }
            }
            BluetoothDevice.BOND_BONDING -> {}
            BluetoothDevice.BOND_NONE -> {}
            else -> return
        }
    }

    private fun handleDisconnectedDevice(device: BluetoothDevice) {
        if (isDisconnectingForCheckDevice) {
            isDisconnectingForCheckDevice = false
            return
        }
        knownDevices[device.address]?.connectionState = MwBleObject.ConnectionState.OFFLINE
        if (currentDevice?.device == device) {
            // If we are expecting a disconnect when searching for a known device, then we are done
            if (isWaitingForDisconnect && currentState == BleManagerState.CONNECTING_KNOWN_DEVICES) {
                callbacks.forEach { callback -> callback.onKnownDeviceComplete?.invoke(currentDevice!!) }
                isWaitingForDisconnect = false
            }
            // Otherwise treat like a normal disconnect and notify observers
            else callbacks.forEach { callback -> callback.onDeviceDisconnected?.invoke(currentDevice!!) }
        }
    }

    private fun addKnownDeviceToCache(device: MwBleObject) {
        if (device.connectionState != MwBleObject.ConnectionState.UNBONDED) device.connectionState = MwBleObject.ConnectionState.OFFLINE
        val cachedDevices: HashMap<String, MwBleObject> = getKnownDevicesHashMap()
        cachedDevices[device.address] = device
        setKnownDevicesHashMap(cachedDevices)
    }

    private fun removeKnownDeviceFromCache(device: MwBleObject) {
        val devices = getKnownDevicesHashMap()
        devices.remove(device.address)
        setKnownDevicesHashMap(devices)
        Log.d("KnownDevice", "Removed from cache: ${device.address}")
    }

    @SuppressLint("ApplySharedPref")
    private fun setKnownDevicesHashMap(knownDevices: HashMap<String, MwBleObject>) {
        val preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE)
        val editor = preferences.edit()
        val json = Gson().toJson(knownDevices)
        editor.putString(Constants.ALL_KNOWN_DEVICES_KEY, json).commit()
    }

    private fun getKnownDevicesHashMap(): HashMap<String, MwBleObject> {
        val preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE)
        val emptyHashMapJson = Gson().toJson(HashMap<String, MwBleObject>())
        val json = preferences.getString(Constants.ALL_KNOWN_DEVICES_KEY, emptyHashMapJson)
        val type = object : TypeToken<HashMap<String?, MwBleObject?>?>() {}.type
        return Gson().fromJson(json, type)
    }

    fun appendOneByteCheckSumToCmd(sourceCmd: IntArray): IntArray {
        val checkSum = calculateOneByteCheckSum(sourceCmd, 0, sourceCmd.size - 1)
        val cmdWithCheckSum = IntArray(sourceCmd.size + 1)
        System.arraycopy(sourceCmd, 0, cmdWithCheckSum, 0, sourceCmd.size)
        cmdWithCheckSum[cmdWithCheckSum.size - 1] = checkSum
        return cmdWithCheckSum
    }

    fun calculateOneByteCheckSum(cmd: IntArray, startIndex: Int, endIndex: Int): Int {
        var checkSum = 0
        for (i in startIndex..endIndex) checkSum += cmd[i]
        return checkSum and 255
    }

    private fun clearPendingSpirometerReadings() {
        // Stop the counter so we can offload pending readings
        stopSearchingKnownDevices()
        Thread(Runnable {
            isClearingPendingReadings = true
            Thread.sleep(5000)
            while (isClearingPendingReadings) {
                isClearingPendingReadings = false
                Thread.sleep(3000)
            }
            // If we haven't gotten a pending reading in 5 seconds then we are done
            currentDevice?.let {
                callbacks.forEach { callback -> callback.onKnownDeviceComplete?.invoke(it) }
            }
        }).start()
    }

    class Callback {
        var onDeviceDisconnected: ((MwBleObject) -> Unit)? = null
        // Known device callbacks
        var onSearchTimeOut: (() -> Unit)? = null
        var onKnownDeviceComplete: ((MwBleObject) -> Unit)? = null
        var onUnBondedDeviceFound: ((MwBleObject) -> Unit)? = null
        var onKnownDevicesTimerTick: ((Int) -> Unit)? = null
        // New device callbacks
        var onScanDiscoveredDevice: ((MwBleObject) -> Unit)? = null
        var onScanFailed: (() -> Unit)? = null
        var onNewDeviceConnected:  ((MwBleObject) -> Unit)? = null
        var onStatusCode: ((Int) -> Unit)? = null
        // Glucometer
        var onGlucometerReading: ((GlucometerReading) -> Unit)? = null
        // Spirometer
        var onSpirometerReading: ((SpirometerReading) -> Unit)? = null
        // Blood Pressure
        var onBloodPressureReading: ((BloodPressureReading) -> Unit)? = null
        // Weight Scale
        var onWeightScaleReading: ((WeightScaleReading) -> Unit)? = null
    }
}