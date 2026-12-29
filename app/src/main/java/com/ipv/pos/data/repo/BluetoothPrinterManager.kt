package com.ipv.pos.data.repo

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import java.io.OutputStream
import java.util.UUID

object BluetoothPrinterManager {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun getPairedPrinters(): List<BluetoothDevice> {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
        return adapter.bondedDevices?.toList() ?: emptyList()
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun printTicket(deviceAddress: String, ticketText: String): Result<Unit> {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return Result.failure(Exception("Bluetooth no disponible"))
        val device: BluetoothDevice = adapter.getRemoteDevice(deviceAddress) ?: return Result.failure(Exception("Dispositivo Bluetooth no encontrado"))

        var socket: BluetoothSocket? = null
        var outputStream: OutputStream? = null
        return try {
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            adapter.cancelDiscovery()
            socket.connect()
            outputStream = socket.outputStream

            val init = byteArrayOf(0x1B, 0x40)
            val alignCenter = byteArrayOf(0x1B, 0x61, 0x01)
            val alignLeft = byteArrayOf(0x1B, 0x61, 0x00)
            val boldOn = byteArrayOf(0x1B, 0x45, 0x01)
            val boldOff = byteArrayOf(0x1B, 0x45, 0x00)
            val cutPaper = byteArrayOf(0x1D, 0x56, 0x41, 0x10)

            outputStream.write(init)
            outputStream.write(alignCenter)
            outputStream.write(boldOn)
            outputStream.write("IPV POS - TICKET\n".toByteArray(Charsets.UTF_8))
            outputStream.write(boldOff)
            outputStream.write(alignLeft)
            outputStream.write("--------------------------------\n".toByteArray(Charsets.UTF_8))
            outputStream.write(ticketText.toByteArray(Charsets.UTF_8))
            outputStream.write("\n--------------------------------\n".toByteArray(Charsets.UTF_8))
            outputStream.write("¡Gracias por su compra!\n\n\n".toByteArray(Charsets.UTF_8))
            outputStream.write(cutPaper)
            outputStream.flush()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try {
                outputStream?.close()
                socket?.close()
            } catch (_: Exception) {
            }
        }
    }
}
