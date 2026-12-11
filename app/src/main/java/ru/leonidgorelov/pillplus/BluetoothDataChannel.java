package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class BluetoothDataChannel implements DeviceConnectListener, DeviceDisconnectListener {
    private InputStream input;
    private OutputStream output;

    @Override
    public void onConnect(BluetoothSocket bluetoothSocket) {
        try {
            input = bluetoothSocket.getInputStream();
            output = bluetoothSocket.getOutputStream();
        } catch (Exception exception) {

        }
    }

    @Override
    public void onDisconnect() {
        input = null;
        output = null;
    }

    public void sendData(String data) {
        byte[] payload = (data + "\n").getBytes(StandardCharsets.UTF_8);

        try {
            output.write(payload);
            output.flush();
        } catch (Exception exception) {
        }
    }

//    private void startRead() {
//        new Thread(() -> {
//            byte[] buffer = new byte[256];
//
//            while (isConnected) {
//                try {
//                    int length = input.read(buffer);
//
//                    if (length > 0) {
//                        String result = new String(buffer, 0, length, StandardCharsets.UTF_8).trim();
//                    }
//                } catch (Exception exception) {
//                    disconnect();
//                }
//            }
//
//            isConnected = false;
//        }).start();
//    }
}
