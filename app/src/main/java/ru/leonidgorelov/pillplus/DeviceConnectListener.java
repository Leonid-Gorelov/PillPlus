package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothSocket;

public interface DeviceConnectListener {
    void onConnect(BluetoothSocket bluetoothSocket);
}

