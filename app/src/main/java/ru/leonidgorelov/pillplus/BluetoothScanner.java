package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothSocket;

public class BluetoothScanner implements DeviceConnectListener {
    private BluetoothAdapter adapter;
    private BluetoothClassicConnector bluetoothClassicConnector;


    public void init(BluetoothAdapter adapter, BluetoothClassicConnector bluetoothClassicConnector) {
        this.adapter = adapter;
        this.bluetoothClassicConnector = bluetoothClassicConnector;
    }

    public void startScan() {
        if (adapter == null || !adapter.isEnabled() || bluetoothClassicConnector.isConnected()) {
            return;
        }

        adapter.startDiscovery();
    }

    public void stopScan() {
        if (adapter == null || !adapter.isEnabled()) {
            return;
        }

        adapter.cancelDiscovery();
    }


    @Override
    public void onConnect(BluetoothSocket bluetoothSocket) {
        stopScan();
    }
}
