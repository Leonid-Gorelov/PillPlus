package ru.leonidgorelov.pillplus;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class BluetoothService implements BroadcastReceiveListener {
    private BluetoothClassicConnector bluetoothClassicConnector;
    private BluetoothScanner bluetoothScanner;
    private BluetoothDataChannel bluetoothDataChannel;
    CurrentTimeSender currentTimeSender;
    private Context context;

    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            for (BroadcastReceiveListener broadcastReceiveListener : broadcastReceiveListeners) {
                broadcastReceiveListener.onReceive(device, intent.getAction(), intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR));
            }

//            switch (intent.getAction()) {
//                case BluetoothDevice.ACTION_FOUND:
//                    if ("SmartPill_ESP32".equals(device.getName())) {
////                        SharedPreferences sharedPreferences = getSharedPreferences("s", MODE_PRIVATE);
////
////                        sharedPreferences.edit().putString("device", device.getAddress()).apply();
//
//
//                    }
//                    break;
//
//                case BluetoothDevice.ACTION_BOND_STATE_CHANGED:
//                    int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR);
//
//                    if (deviceToConnect != null && deviceToConnect.getAddress().equals(device.getAddress())) {
//                        handleBondState(device, state);
//                    }
//            }
        }
    };
    private BluetoothAdapter adapter;
    private BroadcastReceiveListener[] broadcastReceiveListeners;

    public void init(Context context) {
        this.context = context;
        this.broadcastReceiveListeners = broadcastReceiveListeners;

        registerBluetoothReceiver();
        adapter = BluetoothAdapter.getDefaultAdapter();

        bluetoothClassicConnector = new BluetoothClassicConnector();
        bluetoothScanner = new BluetoothScanner();
        bluetoothDataChannel = new BluetoothDataChannel();
        currentTimeSender = new CurrentTimeSender();

        broadcastReceiveListeners = new BroadcastReceiveListener[]{bluetoothClassicConnector, this};

        bluetoothClassicConnector.init(new DeviceConnectListener[]{bluetoothClassicConnector, bluetoothScanner, bluetoothDataChannel, currentTimeSender}, new DeviceDisconnectListener[]{bluetoothClassicConnector, bluetoothDataChannel});
        bluetoothScanner.init(adapter, bluetoothClassicConnector);
        currentTimeSender.init(this);


        for (BluetoothDevice device : adapter.getBondedDevices()) {
            if (BluetoothClassicConnector.TARGET_NAME.equals(device.getName())) {
                bluetoothClassicConnector.connectOrPair(device);
            }
        }
    }

    private void registerBluetoothReceiver() {
        IntentFilter intentFilter = new IntentFilter();

        intentFilter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        intentFilter.addAction(BluetoothDevice.ACTION_FOUND);
        intentFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        intentFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.registerReceiver(context, bluetoothReceiver, intentFilter, ContextCompat.RECEIVER_EXPORTED);
//        } else {
        //ContextCompat.registerReceiver(bluetoothReceiver, intentFilter);
        //}
    }

    @Override
    public void onReceive(BluetoothDevice device, String action, int state) {
        if (bluetoothClassicConnector.isDeviceEquals(device)) {
            handleBondState(device, state);
        }
    }

    private void handleBondState(BluetoothDevice device, int state) {
        if (bluetoothClassicConnector.isConnected() || bluetoothClassicConnector.isConnecting() || state != BluetoothDevice.BOND_BONDED) {
            return;
        }

        bluetoothClassicConnector.connect(device);
    }

    public void startScan() {
        bluetoothScanner.startScan();
    }

    public void sendData(String data) {
        bluetoothDataChannel.sendData(data);
    }

    public void onDestroy() {
        context.unregisterReceiver(bluetoothReceiver);
        bluetoothClassicConnector.disconnect();
    }
}
