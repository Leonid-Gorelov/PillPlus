package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;

import java.util.ArrayList;
import java.util.UUID;

public class BluetoothClassicConnector implements Connectable, DeviceConnectListener, DeviceDisconnectListener, BroadcastReceiveListener {
    private final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    public static final String TARGET_NAME = "SmartPill_ESP32";
    private BluetoothDevice deviceToConnect;
    private boolean isConnected;
    private boolean isConnecting;
    private BluetoothSocket socket;

    private DeviceConnectListener[] deviceConnectListeners;
    private DeviceDisconnectListener[] deviceDisconnectListeners;

    public void init(DeviceConnectListener[] deviceConnectListeners, DeviceDisconnectListener[] deviceDisconnectListeners) {
        this.deviceConnectListeners = deviceConnectListeners;
        this.deviceDisconnectListeners = deviceDisconnectListeners;
    }

    @Override
    public boolean isConnected() {
        return isConnected;
    }

    @Override
    public boolean isConnecting() {
        return isConnecting;
    }

    @Override
    public void connect(BluetoothDevice device) {
        if (isConnected || isConnecting) {
            return;
        }

        deviceToConnect = device;

        isConnecting = true;

        new Thread(() -> {
            BluetoothSocket bluetoothSocket = trySpp(device);

            if (bluetoothSocket != null) {
                for (DeviceConnectListener connectedListener : deviceConnectListeners) {
                    connectedListener.onConnect(bluetoothSocket);
                }
            }

            isConnecting = false;
        }).start();
    }

    private BluetoothSocket trySpp(BluetoothDevice device) {
        try {
            BluetoothSocket bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);

            bluetoothSocket.connect();

            return bluetoothSocket;
        } catch (Exception exception) {
            return null;
        }
    }

    @Override
    public void connectOrPair(BluetoothDevice device) {
        deviceToConnect = device;

        if (device.getBondState() == BluetoothDevice.BOND_NONE) {
            device.createBond();
            return;
        }

        connect(device);
    }

    @Override
    public void disconnect() {
        for (DeviceDisconnectListener deviceDisconnectListener : deviceDisconnectListeners) {
            deviceDisconnectListener.onDisconnect();
        }
    }

    @Override
    public void onConnect(BluetoothSocket bluetoothSocket) {
        isConnected = true;
        isConnecting = false;
        socket = bluetoothSocket;
    }

    @Override
    public void onReceive(BluetoothDevice device, String action, int state) {
        if(device != null){
            connectOrPair(device);
        }
    }

    public boolean isDeviceEquals(BluetoothDevice device) {
        return deviceToConnect != null && device != null && deviceToConnect.getAddress().equals(device.getAddress());
    }

    @Override
    public void onDisconnect() {
        isConnected = false;
        isConnecting = false;

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception exception) {

        }

        socket = null;
    }
}
