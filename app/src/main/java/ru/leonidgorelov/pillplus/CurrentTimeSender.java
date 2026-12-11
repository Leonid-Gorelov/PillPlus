package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothSocket;

import java.util.TimeZone;

public class CurrentTimeSender implements DeviceConnectListener {
    private BluetoothService bluetoothService;

    public void init(BluetoothService bluetoothService) {
        this.bluetoothService = bluetoothService;
    }

    @Override
    public void onConnect(BluetoothSocket bluetoothSocket) {
        bluetoothService.sendData("setCurrentTime " + (System.currentTimeMillis() + TimeZone.getDefault().getOffset(System.currentTimeMillis())) / 1000L);
    }
}
