package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothDevice;

public interface Connectable extends DeviceConnectListener, DeviceDisconnectListener, BroadcastReceiveListener {
    void init(DeviceConnectListener[] deviceConnectListeners, DeviceDisconnectListener[] deviceDisconnectListeners);

    boolean isConnected();

    boolean isConnecting();

    boolean isDeviceEquals(BluetoothDevice device);

    void connect(BluetoothDevice device);

    void connectOrPair(BluetoothDevice device);

    void disconnect();
}
