package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothDevice;

public interface BroadcastReceiveListener {
    void onReceive(BluetoothDevice device, String action, int state);
}
