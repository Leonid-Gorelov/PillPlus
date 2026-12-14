package ru.leonidgorelov.pillplus;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.UUID;

import ru.leonidgorelov.pillplus.databinding.ActivityPillConnectionBinding;
import ru.leonidgorelov.pillplus.databinding.DialogTimePickerBinding;

public class PillConnectionActivity extends AppCompatActivity {

    private final String TAG = "PillConnectionActivity";
    private final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final int REQUEST_PERMISSIONS = 67;
//    private final BroadcastReceiver bluetoothReceiver = new BroadcastReceiver() {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
//
//            switch (intent.getAction()) {
//                case BluetoothDevice.ACTION_FOUND:
//                    if ("SmartPill_ESP32".equals(device.getName())) {
////                        SharedPreferences sharedPreferences = getSharedPreferences("s", MODE_PRIVATE);
////
////                        sharedPreferences.edit().putString("device", device.getAddress()).apply();
//
//                        connectOrPair(device);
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
//        }
//    };
    private BluetoothAdapter adapter;
    private BluetoothSocket socket;
    private InputStream input;
    private OutputStream output;
    private boolean isConnected;
    private boolean isConnecting;
    private BluetoothDevice deviceToConnect;
    private BluetoothService bluetoothService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!hasPermissions()) {
            ActivityCompat.requestPermissions(this, neededPermissions(), REQUEST_PERMISSIONS);
        }

        adapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothService = new BluetoothService();
        bluetoothService.init(this, new BluetoothFactory());

        //registerBluetoothReceiver();

        ActivityPillConnectionBinding binding = ActivityPillConnectionBinding.inflate(getLayoutInflater());

        setContentView(binding.getRoot());

        Log.d(TAG, "Test");

//        for (BluetoothDevice device : adapter.getBondedDevices()) {
//            if ("SmartPill_ESP32".equals(device.getName())) {
//                connectOrPair(device);
//
//                Log.d(TAG, "Connect to bounded device");
//            }
//        }

        binding.connectButton.setOnClickListener(view -> {
             bluetoothService.startScan();
        });

//        binding.test.setOnClickListener(view -> {
//            //sendData("setCurrentTime 11111111111");
//        });

//        binding.hourPicker.setMaxValue(23);
//        binding.hourPicker.setMinValue(0);
//        binding.minutePicker.setMaxValue(59);
//        binding.minutePicker.setMinValue(0);

        DialogTimePickerBinding dialogTimePickerBinding = DialogTimePickerBinding.inflate(getLayoutInflater());

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);

        bottomSheetDialog.setContentView(dialogTimePickerBinding.getRoot());

        dialogTimePickerBinding.hourPicker.setMinValue(0);
        dialogTimePickerBinding.hourPicker.setMaxValue(23);
        dialogTimePickerBinding.minutePicker.setMinValue(0);
        dialogTimePickerBinding.minutePicker.setMaxValue(59);

        binding.setTimeButton.setOnClickListener(view -> {
            bottomSheetDialog.show();
        });

        dialogTimePickerBinding.setTimeButton.setOnClickListener(view -> {
            int hour = dialogTimePickerBinding.hourPicker.getValue();
            int minute = dialogTimePickerBinding.minutePicker.getValue();

            bluetoothService.sendData("setDay " + Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + " " + (hour * 100 + minute) + "\n");

            bottomSheetDialog.cancel();
        });

        //bottomSheetDialog.show();

//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_pill_connection);

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        bluetoothService.onDestroy();
        //disconnect();
        //unregisterReceiver(bluetoothReceiver);
    }

    private String[] neededPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN};
        }

        return new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION};
    }

    private boolean hasPermissions() {
        for (String permission : neededPermissions()) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }

        return true;
    }

//    private void registerBluetoothReceiver() {
//        IntentFilter intentFilter = new IntentFilter();
//
//        intentFilter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
//        intentFilter.addAction(BluetoothDevice.ACTION_FOUND);
//        intentFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
//        intentFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            registerReceiver(bluetoothReceiver, intentFilter, Context.RECEIVER_EXPORTED);
//        } else {
//            registerReceiver(bluetoothReceiver, intentFilter);
//        }
//    }

//    private void handleBondState(BluetoothDevice device, int state) {
//        if (isConnected || isConnecting || state != BluetoothDevice.BOND_BONDED) {
//            return;
//        }
//
//        connect(device);
//    }

//    private void connectOrPair(BluetoothDevice device) {
//        deviceToConnect = device;
//
//        if (device.getBondState() == BluetoothDevice.BOND_NONE) {
//            device.createBond();
//            return;
//        }
//
//        Log.d(TAG, "Connected");
//
//        connect(device);
//    }

//    private void connect(BluetoothDevice device) {
//        if (isConnected || isConnecting) {
//            return;
//        }
//
//        isConnecting = true;
//
//        adapter.cancelDiscovery();
//
//        new Thread(() -> {
//            BluetoothSocket bluetoothSocket = trySpp(device);
//
//            if (bluetoothSocket != null) {
//                onSppConnected(device, bluetoothSocket);
//                Log.d(TAG, "Soc created");
//            }
//
//            isConnecting = false;
//        }).start();
//    }

//    private BluetoothSocket trySpp(BluetoothDevice device) {
//        try {
//            BluetoothSocket bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
//
//            bluetoothSocket.connect();
//
//            return bluetoothSocket;
//        } catch (Exception exception) {
//            Log.e(TAG, "Error in connection");
//            return null;
//        }
//    }

//    private void onSppConnected(BluetoothDevice device, BluetoothSocket bluetoothSocket) {
//        try {
//            Log.d(TAG, "Connection soc");
//            socket = bluetoothSocket;
//            input = socket.getInputStream();
//            output = socket.getOutputStream();
//            isConnected = true;
//            isConnecting = false;
//
//            sendData("setCurrentTime " + (System.currentTimeMillis() + TimeZone.getDefault().getOffset(System.currentTimeMillis())) / 1000L);
//
//            Log.d(TAG, "Is nullable " + (output == null));
//
//            startRead();
//        } catch (Exception exception) {
//
//        }
//    }

//    private void startScan() {
//        if (adapter == null || !adapter.isEnabled() || isConnected) {
//            return;
//        }
//
//        adapter.startDiscovery();
//    }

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
//
//    private void sendData(String data) {
//        byte[] payload = (data + "\n").getBytes(StandardCharsets.UTF_8);
//
//        try {
//            output.write(payload);
//            Log.d(TAG, "Send data: " + data);
//            output.flush();
//        } catch (Exception exception) {
//            Log.d(TAG, "Error " + exception.getMessage());
//        }
//    }

//    private void disconnect() {
//        isConnecting = false;
//        isConnected = false;
//
//        try {
//            if (socket != null) {
//                socket.close();
//            }
//
//            socket = null;
//            input = null;
//            output = null;
//        } catch (Exception exception) {
//
//        }
//    }
}