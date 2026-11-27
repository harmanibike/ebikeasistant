package com.ebikeassistant.app

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import java.util.UUID

class SensorBleManager(
    context: Context,
    private val listener: Listener
) {
    interface Listener {
        fun onStatus(message: String)
        fun onDeviceFound(device: BluetoothDevice, displayName: String)
        fun onPayload(payload: String)
        fun onError(message: String)
    }

    companion object {
        // UUID khusus proyek E-Bike Assistant; firmware ESP32 harus memakai UUID yang sama.
        val SERVICE_UUID: UUID = UUID.fromString("0000FFE0-0000-1000-8000-00805F9B34FB")
        val DATA_UUID: UUID = UUID.fromString("0000FFE1-0000-1000-8000-00805F9B34FB")
        private val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")
    }

    private val appContext = context.applicationContext
    private val bluetoothManager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter get() = bluetoothManager.adapter
    private var scannerCallback: ScanCallback? = null
    private var gatt: BluetoothGatt? = null
    private var dataCharacteristic: BluetoothGattCharacteristic? = null

    @SuppressLint("MissingPermission")
    fun startScan() {
        val bluetoothAdapter = adapter
        if (bluetoothAdapter == null) {
            listener.onError("Perangkat ini tidak mendukung Bluetooth.")
            return
        }
        if (!bluetoothAdapter.isEnabled) {
            listener.onError("Aktifkan Bluetooth terlebih dahulu.")
            return
        }
        val scanner = bluetoothAdapter.bluetoothLeScanner
        if (scanner == null) {
            listener.onError("Pemindai BLE tidak tersedia pada perangkat ini.")
            return
        }
        stopScan()
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device
                val name = try { device.name?.takeIf { it.isNotBlank() } ?: "ESP32 / Sensor BLE" }
                    catch (_: SecurityException) { "ESP32 / Sensor BLE" }
                listener.onDeviceFound(device, name)
            }

            override fun onScanFailed(errorCode: Int) {
                listener.onError("Pemindaian BLE gagal (kode $errorCode). Coba ulangi.")
            }
        }
        scannerCallback = callback
        val filter = ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE_UUID)).build()
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        try {
            scanner.startScan(listOf(filter), settings, callback)
            listener.onStatus("Memindai perangkat BLE E-Bike Assistant…")
        } catch (_: SecurityException) {
            listener.onError("Izin Bluetooth belum diberikan.")
        } catch (e: Exception) {
            listener.onError("Tidak dapat memulai pemindaian: ${e.message ?: "kesalahan BLE"}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        val callback = scannerCallback ?: return
        try { adapter?.bluetoothLeScanner?.stopScan(callback) } catch (_: Exception) { }
        scannerCallback = null
    }

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice) {
        stopScan()
        disconnect()
        listener.onStatus("Menghubungkan ke perangkat sensor…")
        try {
            gatt = device.connectGatt(appContext, false, gattCallback)
        } catch (_: SecurityException) {
            listener.onError("Izin Bluetooth untuk koneksi belum diberikan.")
        } catch (e: Exception) {
            listener.onError("Koneksi gagal: ${e.message ?: "kesalahan BLE"}")
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        try { gatt?.disconnect() } catch (_: Exception) { }
        try { gatt?.close() } catch (_: Exception) { }
        gatt = null
        dataCharacteristic = null
    }

    fun close() {
        stopScan()
        disconnect()
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                listener.onError("Koneksi BLE terputus (status $status).")
                gatt.close()
                return
            }
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                listener.onStatus("Terhubung. Memeriksa layanan sensor…")
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                listener.onStatus("Perangkat sensor terputus.")
                gatt.close()
                if (this@SensorBleManager.gatt == gatt) {
                    this@SensorBleManager.gatt = null
                    dataCharacteristic = null
                }
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                listener.onError("Layanan BLE tidak dapat dibaca.")
                return
            }
            val service = gatt.getService(SERVICE_UUID)
            val characteristic = service?.getCharacteristic(DATA_UUID)
            if (characteristic == null) {
                listener.onError("Karakteristik data tidak ditemukan. Periksa firmware ESP32.")
                return
            }
            val supportsNotify = (characteristic.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0
            val supportsIndicate = (characteristic.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
            if (!supportsNotify && !supportsIndicate) {
                listener.onError("Karakteristik sensor tidak mendukung notifikasi data.")
                return
            }
            dataCharacteristic = characteristic
            if (!gatt.setCharacteristicNotification(characteristic, true)) {
                listener.onError("Notifikasi sensor tidak dapat diaktifkan.")
                return
            }
            val descriptor = characteristic.getDescriptor(CCCD_UUID)
            if (descriptor == null) {
                listener.onError("Descriptor notifikasi BLE tidak ditemukan.")
                return
            }
            descriptor.value = if (supportsNotify) BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                else BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            if (gatt.writeDescriptor(descriptor) != BluetoothGatt.GATT_SUCCESS) {
                listener.onError("Gagal mengaktifkan kanal data sensor.")
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (descriptor.uuid == CCCD_UUID) {
                if (status == BluetoothGatt.GATT_SUCCESS) listener.onStatus("Sensor terhubung. Menunggu data…")
                else listener.onError("Gagal mengaktifkan notifikasi sensor.")
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == DATA_UUID) {
                characteristic.value?.let { listener.onPayload(String(it, Charsets.UTF_8).trim()) }
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            if (characteristic.uuid == DATA_UUID) {
                listener.onPayload(String(value, Charsets.UTF_8).trim())
            }
        }
    }
}
