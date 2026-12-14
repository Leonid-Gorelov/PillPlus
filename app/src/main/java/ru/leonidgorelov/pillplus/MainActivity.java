package ru.leonidgorelov.pillplus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.Calendar;

import ru.leonidgorelov.pillplus.databinding.ActivityMainBinding;
import ru.leonidgorelov.pillplus.databinding.DialogTimePickerBinding;

public class MainActivity extends AppCompatActivity {
    private final int REQUEST_PERMISSIONS_CODE = 67;
    private BluetoothService bluetoothService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());

        //setContentView(binding.getRoot());

        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (!hasPermissions()) {
            ActivityCompat.requestPermissions(this, neededPermissions(), REQUEST_PERMISSIONS_CODE);
        } else {
            createBluetoothService();
        }

        binding.connectButton.setOnClickListener(view -> {
            bluetoothService.startScan();
        });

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
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        bluetoothService.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

        if (requestCode == REQUEST_PERMISSIONS_CODE) {
            createBluetoothService();
        }
    }

    private void createBluetoothService() {
        BluetoothFactory bluetoothFactory = new BluetoothFactory();

        bluetoothService = new BluetoothService();
        bluetoothService.init(this, bluetoothFactory);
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
}
