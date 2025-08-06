package com.medwand.clientapp;

import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.gson.Gson;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.response.FirmwareDownloadResponse;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MedWandCommLicense;
import com.medwand.clientapp.utility.UtilityManager;
import com.medwand.clientapp.utility.Version;
import mw.medwandcomm.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MedWandSession {
    private boolean isMedWandAttached = false;
    private MainActivity mainActivity;
    private List<MedWandSessionFirmwareInterface> medWandSessionFirmwareInterfaces;
    private List<IMedWandListener> medWandListeners;
    private List<MedWandSessionInterface> medWandSessionInterfaces;
    private Uri firmwareFileUri;
    private boolean isFirmwareUpdateInProgress = false;
    private boolean isFirmwareUpdateAwaitingReady = false;
    private boolean isStartingFirmwareUpdateFirstTime = true;
    private Controller medWandCommV2 = null;
    public boolean isFirmwareTest = false;
    private MedWandReading lastReceivedReading = null;

    public MedWandSession(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
        medWandSessionFirmwareInterfaces = new ArrayList<>();
        medWandListeners = new ArrayList<>();
        medWandSessionInterfaces = new ArrayList<>();
        // If MedWand is already plugged in then connect to it
        if (UtilityManager.isMedWandDevicePluggedIn(mainActivity)) handleMedWandAttached();
    }

    public void registerMedWandSessionFirmwareInterface(MedWandSessionFirmwareInterface medWandSessionFirmwareInterface) {
        medWandSessionFirmwareInterfaces.add(medWandSessionFirmwareInterface);
    }

    public void unregisterMedWandSessionFirmwareInterface(MedWandSessionFirmwareInterface medWandSessionFirmwareInterface) {
        medWandSessionFirmwareInterfaces.remove(medWandSessionFirmwareInterface);
    }

    public void registerMedWandListener(IMedWandListener medWandListener) {
        medWandListeners.add(medWandListener);
    }

    public void unregisterMedWandListener(IMedWandListener medWandListener) {
        medWandListeners.remove(medWandListener);
    }

    public void unregisterAllMedWandListeners() {
        medWandListeners.clear();
    }

    public void registerMedWandSessionInterface(MedWandSessionInterface medWandSessionInterface) {
        medWandSessionInterfaces.add(medWandSessionInterface);
    }

    public void unregisterMedWandSessionInterface(MedWandSessionInterface medWandSessionInterface) {
        medWandSessionInterfaces.remove(medWandSessionInterface);
    }

    public void handleMedWandAttachEvent(Intent intent) {
        if (Objects.equals(intent.getAction(), UsbManager.ACTION_USB_DEVICE_ATTACHED)){
            if (!isMedWandAttached) handleMedWandAttached();
        }
        else if (Objects.equals(intent.getAction(), UsbManager.ACTION_USB_DEVICE_DETACHED)) {
            if (isMedWandAttached) handleMedWandDetached();
        }
    }

    private void handleMedWandAttached() {
        Log.d("MedWandSession", "handleMedWandAttached()");
        isMedWandAttached = true;
        for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
            medWandSessionFirmwareInterface.onMedWandAttached();
        Intent intent = new Intent(mainActivity, MainActivity.class);
        intent.setPackage(mainActivity.getPackageName());

        Log.d("MedWandSession", "Adding medWandListener: " + medWandListener.toString());
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFirmwareUpdateInProgress) isFirmwareUpdateAwaitingReady = true;
            if (medWandCommV2 != null) {
                Log.d("MedWandSession", "handleMedWandAttached() medWandCommV2 != null");
                medWandCommV2.RemoveEventListener(medWandListener);
                medWandCommV2.Dispose();
                medWandCommV2 = null;
            }
            try {
                medWandCommV2 = new Controller(new MedWandCommLicense(), false, false, mainActivity, intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
            medWandCommV2.AddEventListener(medWandListener);
            Log.d("MedWandSession", "handleMedWandAttached() calling Connect()");
            medWandCommV2.Connect();
        }, 1500);
        //medWandCommV2.Connect();
    }

    private void handleMedWandDetached() {
        Log.d("MedWandSession", "handleMedWandDetached()");
        isMedWandAttached = false;
        disposeMedWandComm();
        for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
            if(!isStartingFirmwareUpdateFirstTime) medWandSessionFirmwareInterface.onMedWandDetached();
        if(isFirmwareUpdateInProgress) return;
        for (IMedWandListener medWandListener: medWandListeners)
            medWandListener.OnDeviceDetached();
    }

    public boolean isMedWandAttached() {
        return isMedWandAttached;
    }

    public boolean isMedWandConnected() {
        if (medWandCommV2 == null) return false;
        return medWandCommV2.IsConnected;
    }

    public MedWandStatus getMedWandStatus() {
        if (medWandCommV2 == null) return null;
        else return medWandCommV2.Status;
    }

    public DeviceInformation getMedWandDeviceInformation() {
        DeviceInformation deviceInformation = new DeviceInformation();
        deviceInformation.deviceName = Constants.MEDWAND_DEVICE_NAME;
        deviceInformation.deviceModel = medWandCommV2 != null ? medWandCommV2.Generation().name() : "";
        deviceInformation.deviceSerialNumber = medWandCommV2 != null ? medWandCommV2.Udi() : "";
        deviceInformation.deviceFirmware = medWandCommV2 != null ? medWandCommV2.FirmwareVersion.toString() : "";
        deviceInformation.deviceSensorId = medWandCommV2 != null ? medWandCommV2.DeviceId : "";
        return deviceInformation;
    }

    public void stopSensor() {
        try {
            if(medWandCommV2 != null) medWandCommV2.StopSensor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startSensor(MedWandSensor medWandSensor) {
        medWandCommV2.StartSensor(medWandSensor);
    }

    public void setLedWhiteIntensity(int value) {
        try {
            if(medWandCommV2 != null)
                medWandCommV2.LedWhiteIntensity(value);
        } catch (Exception e) {}
    }

    public void setStethoscopeSensitivity(int value) {
        if(medWandCommV2 != null) {
            try {
                medWandCommV2.SetStethoscopeSensitivity(value);
            } catch (Exception e) {}
        }
    }

    public void setStethoscopeFilter(StethoscopeFilter stethoscopeFilter) {
        if(medWandCommV2 != null) medWandCommV2.StethoscopeFilter(stethoscopeFilter);
    }

    public mw.stethoscopecomm.Controller getStethoscopeComm(Context context) {
        try {
            return new mw.stethoscopecomm.Controller(context, medWandCommV2);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public StethoscopeFilter getActiveFilter() {
        if (medWandCommV2 == null) return null;
        return medWandCommV2.ActiveFilter;
    }

    public MedWandReading getLastReceivedReading() { return lastReceivedReading; }

    public void startFirmwareUpdate() {
        isStartingFirmwareUpdateFirstTime = true; // Prevents MedWand disconnected message after bootloader mode
        for (MedWandSessionInterface medWandSessionInterface: medWandSessionInterfaces)
            medWandSessionInterface.onNotifyFirmwareUpdateStarted();
        // Get the firmware JSON and save it as a file
        String localFirmwareJson = UtilityManager.inputStreamToString(mainActivity.getFirmwareInputStream());
        FirmwareDownloadResponse localFirmwareUpdate = new Gson().fromJson(localFirmwareJson, FirmwareDownloadResponse.class);
        if(localFirmwareUpdate == null || localFirmwareUpdate.getValue() == null || localFirmwareUpdate.getValue().isEmpty()) return;
        String filePath = UtilityManager.saveFirmwareBase64ToFile(localFirmwareUpdate.getValue());
        firmwareFileUri = Uri.fromFile(new File(filePath));
        // Start the firmware update
        Log.d("MedWandSession", "startFirmwareUpdate()");
        new Handler(Looper.getMainLooper()).post(() -> medWandCommV2.StartFirmwareUpdate(firmwareFileUri, firmwareUpdateListener));
        //medWandCommV2.StartFirmwareUpdate(firmwareFileUri, firmwareUpdateListener);
        isFirmwareUpdateInProgress = true;
    }

    private void handleCheckFirmware() {
        MWVersionInfo firmwareVersion = medWandCommV2.FirmwareVersion;
        Log.d("MedWandSession", "Firmware Version: " + firmwareVersion.toString());
        if (medWandCommV2.IsBootloaderMode || isFirmwareTest) {
            isFirmwareTest = false;
            // MedWand is in bootloader mode -> Recovery Mode
            for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
                if (!isFirmwareUpdateInProgress) medWandSessionFirmwareInterface.showFirmwareUpdate();
            return;
        }
        Version minVersion = new Version(Constants.CURRENT_FIRMWARE_VERSION);
        Version medWandVersion = new Version(firmwareVersion.toString());
        if (minVersion.compareTo(medWandVersion) > 0) {
            // MedWand firmware is outdated, MedWand is not in bootloader mode
            for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
                if (!isFirmwareUpdateInProgress) medWandSessionFirmwareInterface.showFirmwareUpdate();
            return;
        }
        // No firmware update - notify that MedWand is available
        Log.d("BaseExamFragment", "Triggering onMedWandAvailable()");
        for (MedWandSessionInterface medWandSessionInterface: medWandSessionInterfaces)
            medWandSessionInterface.onMedWandAvailable();
    }

    private void disposeMedWandComm() {
        Log.d("MedWandSession","disposeMedWandComm() medWandListener: " + medWandListener.toString());
        if (medWandCommV2 == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            medWandCommV2.RemoveEventListener(medWandListener);
            medWandCommV2.Dispose();
            medWandCommV2 = null;
        });
    }

    private IMedWandListener medWandListener = new IMedWandListener() {
        @Override
        public void DeviceErrorReceived(Exception e) {
            if(isFirmwareUpdateInProgress) return;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.DeviceErrorReceived(e);
        }

        @Override
        public void ReadingReceived(MedWandReading medWandReading) {
            if(isFirmwareUpdateInProgress) return;
            lastReceivedReading = medWandReading;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.ReadingReceived(medWandReading);
        }

        @Override
        public void StatusChanged(MedWandStatus medWandStatus) {
            Log.d("MedWandSession", "StatusChanged: " + medWandStatus);
            if (medWandStatus.equals(MedWandStatus.Ready) && !isFirmwareUpdateInProgress){
                String firmwareVersion = medWandCommV2.FirmwareVersion.toString();
                for (MedWandSessionInterface medWandSessionInterface : medWandSessionInterfaces)
                    medWandSessionInterface.onMedWandFirmwareVersion(firmwareVersion);
                handleCheckFirmware();
            }
            else if (medWandStatus.equals(MedWandStatus.Ready) && isFirmwareUpdateAwaitingReady) {
                isFirmwareUpdateAwaitingReady = false;
                // MedWand reconnect during firmware update
                // 1200 delay prevents errors that make firmware update stuck
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    isStartingFirmwareUpdateFirstTime = false;
                    Log.d("MedWandSession", "StatusChanged - starting firmware update");
                    medWandCommV2.StartFirmwareUpdate(firmwareFileUri, firmwareUpdateListener);
                }, 3000);
            }

            if(isFirmwareUpdateInProgress) return;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.StatusChanged(medWandStatus);
        }

        @Override
        public void OnDeviceAttached() {
            if(isFirmwareUpdateInProgress) return;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.OnDeviceAttached();
        }

        @Override
        public void OnDeviceDetached() {
            // ignore
        }

        @Override
        public void OnPermissionChanged(boolean granted) {
            //if (!granted) handleMedWandDetached();
            if(isFirmwareUpdateInProgress) return;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.OnPermissionChanged(granted);
        }

        @Override
        public void OnRequestedPermission() {
            if(isFirmwareUpdateInProgress) return;
            for (IMedWandListener medWandListener: medWandListeners)
                medWandListener.OnRequestedPermission();
        }
    };

    private MWFirmwareUpdateListener firmwareUpdateListener = new MWFirmwareUpdateListener() {
        @Override
        public void onProgressUpdate(UpdaterStatus updaterStatus, int progress) {
            Log.d("MedWandSession", "onProgressUpdate() updaterStatus: " + updaterStatus + " progress: " + progress);
            for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
                medWandSessionFirmwareInterface.onProgressUpdate(updaterStatus, progress);
            if(updaterStatus == UpdaterStatus.DONE && progress >= 100) {
                UtilityManager.deleteFile(firmwareFileUri.getPath());
                //medWandCommV2.Dispose();
                isFirmwareUpdateInProgress = false;
                for (MedWandSessionFirmwareInterface medWandSessionFirmwareInterface : medWandSessionFirmwareInterfaces)
                    medWandSessionFirmwareInterface.onFirmwareUpdateComplete();
            }
        }

        @Override
        public void onError(Exception e) {
            Log.d("MedWandSession", "onError: " + e.toString());
            e.printStackTrace();
            //if (isFirmwareUpdateInProgress && e instanceof IOException) retryFirmwareUpdate();
        }
    };

    public interface MedWandSessionFirmwareInterface {
        void showFirmwareUpdate();
        // For Firmware Update Dialog
        void onProgressUpdate(UpdaterStatus updaterStatus, int progress);
        void onFirmwareUpdateComplete();
        void onMedWandDetached();
        void onMedWandAttached();
    }

    public interface MedWandSessionInterface {
        void onMedWandFirmwareVersion(String version);
        void onMedWandAvailable();
        void onNotifyFirmwareUpdateStarted();
    }

    public MedWandInfo getMedWandInfo() {
        if (medWandCommV2 == null || !medWandCommV2.IsConnected) return null;
        String udi = medWandCommV2.Udi();
        String firmware = medWandCommV2.FirmwareVersion.toString();
        return new MedWandInfo(udi, firmware);
    }

    public static class MedWandInfo {
        String udi;
        String firmware;
        public MedWandInfo(String udi, String firmware) {
            this.udi = udi;
            this.firmware = firmware;
        }

        public String getUdi() { return udi; }
        public String getFirmware() { return firmware; }
    }
}
