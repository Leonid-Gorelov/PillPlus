package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothDevice;

public interface Connectable {
    boolean isConnected();

    boolean isConnecting();

    void connect(BluetoothDevice device);

    void connectOrPair(BluetoothDevice device);
    void disconnect();
}
