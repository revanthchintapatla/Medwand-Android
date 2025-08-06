package com.medwand.clientapp.ui.fragments.remoteexam;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;

import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentRemoteExamPermissionBinding;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 12/27/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamPermissionFragment extends BaseExamFragment {
    private FragmentRemoteExamPermissionBinding binding;
    private ExamRoomPatientEntryResponse patientEntryResponse;

    private BluetoothAdapter bluetoothAdapter;

    private int REQUEST_ENABLE_BLUETOOTH = 6;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemoteExamPermissionBinding.inflate(inflater, container, false);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        super.initView();

        initPatientRecord();

        this.patientEntryResponse = RemoteExamPermissionFragmentArgs.fromBundle(getArguments()).getPatientEntry();

        binding.setCameraPermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED);
        binding.setMicrophonePermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        binding.setPhonePermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED);
        boolean bluetoothGranted;
        boolean locationGranted;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean requestBluetoothConnect = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
            boolean requestBluetoothScan = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED;
            bluetoothGranted = isBluetoothEnable() && !requestBluetoothConnect && !requestBluetoothScan;
            locationGranted = true;
        } else {
            boolean isCoarseLocationGranted = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean isFineLocationGranted = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean isLocationEnabled = UtilityManager.isLocationEnabled(getContext());
            locationGranted = isCoarseLocationGranted  && isFineLocationGranted && isLocationEnabled;
            bluetoothGranted = isBluetoothEnable();
        }

        binding.setLocationPermissionGranted(locationGranted);
        binding.setBluetoothPermissionGranted(bluetoothGranted);

        binding.setOtoscopePermissionGranted(true);

        binding.buttonContinue.setOnClickListener((v)->{
            requestMissingPermission();
        });

        binding.buttonExit.setOnClickListener((v)->{
            Navigation.findNavController(requireView()).navigateUp();
        });

    }

    @Override
    public void onStart() {
        super.onStart();
        checkIfAllPermissionAreGranted();
    }

    public void checkIfAllPermissionAreGranted(){
        boolean allGranted = false;
        boolean bluetoothPermission = true;
        boolean locationPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            bluetoothPermission = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(getContext(), Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
        else {
            locationPermission = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }

        allGranted = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
                bluetoothPermission && locationPermission && isBluetoothEnable();

        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.S && !UtilityManager.isLocationEnabled(getContext())){
            showPermissionErrorDialog(getString(R.string.location_service_is_disable));
            return;
        }

        if(allGranted){
            navigateToRemoteExam();
        }
    }

    public void requestMissingPermission(){
        binding.setCameraPermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED);
        binding.setMicrophonePermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        binding.setPhonePermissionGranted(ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED);

        boolean bluetoothGranted;
        boolean locationGranted;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean requestBluetoothConnect = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
            boolean requestBluetoothScan = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED;
            bluetoothGranted = isBluetoothEnable() && !requestBluetoothConnect && !requestBluetoothScan;
            locationGranted = true; // Set to true so that location doesn't appear (>= API 31)
        } else {
            bluetoothGranted = isBluetoothEnable();
            locationGranted = ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
        binding.setLocationPermissionGranted(locationGranted);
        binding.setBluetoothPermissionGranted(bluetoothGranted);

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, 1);
            return;
        }
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 2);
            return;
        }

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, 3);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean requestBluetoothConnect = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
            boolean requestBluetoothScan = ContextCompat.checkSelfPermission((getContext()), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED;
            if (requestBluetoothConnect || requestBluetoothScan) {
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN}, 4);
                return;
            }
        } else {
            // Check that location is ON
            if(!UtilityManager.isLocationEnabled(getContext())){
                showPermissionErrorDialog(getString(R.string.location_service_is_disable));
                return;
            }
            // Check that Location is allowed
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION}, 5);
                return;
            }
        }

        // Check that bluetooth is ON
        if (!isBluetoothEnable()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BLUETOOTH);
            return;
        }

        navigateToRemoteExam();
    }

    public boolean isBluetoothEnable(){
        return getBluetoothAdapter() != null && getBluetoothAdapter().isEnabled();
    }

    public BluetoothAdapter getBluetoothAdapter() {
        if(bluetoothAdapter == null) {
            final BluetoothManager bluetoothManager = (BluetoothManager) getActivity().getSystemService(Context.BLUETOOTH_SERVICE);
            bluetoothAdapter = bluetoothManager.getAdapter();
        }
        return bluetoothAdapter;
    }

    public void navigateToRemoteExam(){
        switch (UtilityManager.examType){
            case REMOTE:
//                UtilityManager.setGlobalAutoPlayVideo(false);
                Navigation.findNavController(requireView()).navigate(RemoteExamPermissionFragmentDirections.actionRemoteExamPermissionFragmentToRemoteExamFragment(this.patientEntryResponse));
                break;
            case ON_SITE:
                medWandViewModel.notifyThatPatientEnteredTheExamRoom();
//                UtilityManager.setGlobalAutoPlayVideo(false);
                Navigation.findNavController(requireView()).navigate(RemoteExamPermissionFragmentDirections.actionRemoteExamPermissionFragmentToSelfExamFragment(false, this.patientEntryResponse));
                break;
            case PCC_EXAM:
                medWandViewModel.notifyThatPatientEnteredTheExamRoom();
                Navigation.findNavController(requireView()).navigate(RemoteExamPermissionFragmentDirections.actionRemoteExamPermissionFragmentToSelfExamFragment(false, this.patientEntryResponse));
                break;
            case PATIENT:
//                UtilityManager.setGlobalAutoPlayVideo(true);
                medWandViewModel.notifyThatPatientEnteredTheExamRoom();
                Navigation.findNavController(requireView()).navigate(RemoteExamPermissionFragmentDirections.actionRemoteExamPermissionFragmentToSelfExamFragment(false, this.patientEntryResponse));
                break;
            default:
                Navigation.findNavController(requireView()).navigate(RemoteExamPermissionFragmentDirections.actionRemoteExamPermissionFragmentToSelfExamFragment(false, this.patientEntryResponse));
                break;
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode >0 && requestCode < 6) {
            boolean permissionsGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    permissionsGranted = false;
                }
            }
            if(permissionsGranted == true){
                requestMissingPermission();
            }else{
                boolean isBlocked = false;
                switch (requestCode){
                    case 1:
                        isBlocked = shouldShowRequestPermissionRationale(Manifest.permission.CAMERA);
                        break;
                    case 2:
                        isBlocked = shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO);
                        break;
                    case 3:
                        isBlocked = shouldShowRequestPermissionRationale(Manifest.permission.READ_PHONE_STATE);
                        break;
                    case 4:
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                            isBlocked = shouldShowRequestPermissionRationale(Manifest.permission.BLUETOOTH_CONNECT);
                        break;
                    case 5:
                        isBlocked = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION);
                        break;
                }
                if (!isBlocked) {
                    showPermissionErrorDialog(getString(R.string.go_to_your_settings_to_grant_permission));
                }else
                    showPermissionErrorDialog(getString(R.string.all_permissions_are_required));
            }
        }
    }

    public void showPermissionErrorDialog(String message){
        GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                getActivity(),
                getString(R.string.permission_denied),
                message,
                getString(R.string.ok),
                (v)->{
                    if(isAdded() && selfExamFragment != null)
                        selfExamFragment.switchToHome(null);
                    },
                null,
                null
        );

        customAlertDialog.show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == REQUEST_ENABLE_BLUETOOTH){
            if(resultCode == Activity.RESULT_OK){
                requestMissingPermission();
            }else{
                showPermissionErrorDialog(getString(R.string.all_permissions_are_required));
            }
        }

    }

}
