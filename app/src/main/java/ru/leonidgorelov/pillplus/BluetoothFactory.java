package ru.leonidgorelov.pillplus;

public class BluetoothFactory {
    public Connectable createConnector() {
        return new BluetoothClassicConnector();
    }

    public BluetoothScanner createScanner() {
        return new BluetoothScanner();
    }

    public BluetoothDataChannel createDataChannel() {
        return new BluetoothDataChannel();
    }

    public CurrentTimeSender createCurrentTimeSender() {
        return new CurrentTimeSender();
    }
}
