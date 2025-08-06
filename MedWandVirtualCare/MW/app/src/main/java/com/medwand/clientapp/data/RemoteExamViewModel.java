package com.medwand.clientapp.data;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.jiangdg.ausbc.camera.CameraUVC;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.MWSettings;
import com.medwand.clientapp.model.RemoteExamData;
import com.medwand.clientapp.R;
import com.medwand.clientapp.liveswitch.LiveSwitch;
import com.medwand.clientapp.model.RunnableContainer;
import com.medwand.clientapp.ui.fragments.sensors.*;
import com.medwand.clientapp.ui.fragments.remoteexam.ContainerRemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteStethoscopeFragment;
import com.medwand.clientapp.utility.CameraMode;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import fm.liveswitch.IAction0;
import fm.liveswitch.SourceInput;
import mw.medwandcomm.MedWandReading;
import mw.medwandcomm.MedWandSensor;
import mw.medwandcomm.StethoscopeFilter;

/**
 * Created by Yadrian Serrano Garcia on 12/7/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamViewModel  extends ViewModel {
    private MutableLiveData<List<IceLinkMessage>> liveDataMessage = new MutableLiveData<>();
    private MutableLiveData<ExamRoomPatientEntryResponse> examRoomPatientEntryResponseMutableLiveData = new MutableLiveData<>();
    private MutableLiveData<Boolean> shouldForceViewPagerToSensorFragment;
    private LiveSwitch liveSwitch;
    private RemoteExamFragment remoteExamFragment;
    //private Controller medWandCommV2;
    private MedWandSensor medWandSensor;
    private ContainerRemoteExamFragment containerRemoteExamFragment;

    private FragmentActivity activity;
    private boolean previousViewIsStethoscope;
    private RemoteStethoscopeFragment remoteStethoscopeFragment;
    private MedWandViewModel medWandViewModel;
    private String lastCommand;
    private String doctorId;

    private long lastFocusChange = 0;

    private boolean isExamEnding = false;

    public RemoteExamViewModel() {
        liveDataMessage.setValue(new LinkedList<>());
    }
    public void initialize(FragmentActivity activity, RemoteExamFragment remoteExamFragment, ContainerRemoteExamFragment containerRemoteExamFragment, MedWandViewModel medWandViewModel){
        this.activity = activity;
        this.remoteExamFragment = remoteExamFragment;
        //this.medWandCommV2 = medWandCommV2;
        this.containerRemoteExamFragment = containerRemoteExamFragment;
        liveSwitch =  LiveSwitch.getInstance(this.activity);
        liveSwitch.remoteExamViewModel = this;
        this.medWandViewModel = medWandViewModel;
    }

    public void savingComplete() {
        remoteStethoscopeFragment.savingComplete();
    }

    public void onChatMessageReceived(IceLinkMessage message){
        activity.runOnUiThread(()->{
            liveDataMessage.getValue().add(message);
            liveDataMessage.setValue(liveDataMessage.getValue());
        });
    }

    public MutableLiveData<Boolean> getShouldForceViewPagerToSensorFragment() {
        if(shouldForceViewPagerToSensorFragment == null)
            shouldForceViewPagerToSensorFragment = new MutableLiveData<>(false);
        return shouldForceViewPagerToSensorFragment;
    }

    public MutableLiveData<ExamRoomPatientEntryResponse> getExamRoomPatientEntryResponseMutableLiveData() {
        if(examRoomPatientEntryResponseMutableLiveData == null)
            examRoomPatientEntryResponseMutableLiveData = new MutableLiveData<>();

        return examRoomPatientEntryResponseMutableLiveData;
    }

    public void updatePatientEntryResponse(ExamRoomPatientEntryResponse patientEntryResponse){
        getExamRoomPatientEntryResponseMutableLiveData().setValue(patientEntryResponse);
        liveSwitch.setExamRoomPatientEntryResponse(patientEntryResponse);
    }

    public ExamRoomPatientEntryResponse getExamRoomPatientEntryResponse(){
        return examRoomPatientEntryResponseMutableLiveData.getValue();
    }

    public MutableLiveData<List<IceLinkMessage>> getLiveDataMessage() {
        return liveDataMessage;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(FragmentActivity activity) {
        this.activity = activity;
    }

    public LiveSwitch getLiveSwitch() {
        if(liveSwitch == null)
            liveSwitch = LiveSwitch.getInstance(activity);
        return liveSwitch;
    }

    public void onCommandReceived(IceLinkMessage iceLinkMessage) {

        try{

            boolean isStethoscope = false;
            String command = iceLinkMessage.getTextMsg().trim();

            if(lastCommand != null && command.equalsIgnoreCase(lastCommand) && (command.contains("Stethoscope") || command.contains("CameraMode")) ){
                if(command.contains("$cmd!StethoscopeFilter")) {//$cmd!StethoscopeFilter|Heart
                    String ackToCommand = command;
                    ackToCommand = ackToCommand.replace("$cmd!StethoscopeFilter", "$cmd!ACK|StethoscopeFilter");
                    liveSwitch.sendCommand(ackToCommand);
                }
                return;
            }
            lastCommand = command;

            if(command.startsWith("$cmd!DoctorId")){
                onDoctorLeftTheSession();
                doctorId = command.substring(command.indexOf("|") + 1, command.length());

                getActivity().runOnUiThread(()->{
                    if(remoteExamFragment == null) return;
//                    medWandViewModel.setGenerateSyncObject(true);
//                    medWandViewModel.sendTemperatureData(remoteExamFragment.getExamRecordViewModel().getPatientRecord());
//                    medWandViewModel.setGenerateSyncObject(false);
                    String commandToSendSync = medWandViewModel.generateSyncJsonString(remoteExamFragment.getExamRecordViewModel().getPatientRecord());
                    liveSwitch.sendCommandData(commandToSendSync);
                });

                return;
            }
            if (command.startsWith("$cmd!Sync")){
                getActivity().runOnUiThread(()->{
                    if(remoteExamFragment == null) return;
                    String commandToSendSync = medWandViewModel.generateSyncJsonString(remoteExamFragment.getExamRecordViewModel().getPatientRecord());
                    liveSwitch.sendCommandData(commandToSendSync);
                });
                return;
            }
            if(command.startsWith("$cmd!LedWhiteIntensity")){
                String[] values = command.split("\\|");
                int value = Integer.parseInt(values[1]);
                ((CameraFragment)remoteExamFragment.getCurrentFragment()).setLedWhiteIntensity(value);
                //medWandViewModel.medWandSession.setLedWhiteIntensity(value);
//                try {
//                    if(medWandCommV2 != null)
//                        medWandCommV2.LedWhiteIntensity(value);
//                } catch (Exception e) {}

                return;
            }
            if(command.startsWith("$cmd!UnitScale|")){
                String[] values = command.split("\\|");
                String unitName = values[1];

                MWSettings settings = UtilityManager.getMWSettings();
                if(unitName.contains("Celsius")){
                    settings.setCurrentReadingThermometerScaleIsCelsius(true);
                    try{
                        ((ThermometerFragment) remoteExamFragment.getCurrentFragment()).setThermometerUnit(true);
                    }catch (Exception exception){}
                }else
                if(unitName.contains("Fahrenheit")){
                    settings.setCurrentReadingThermometerScaleIsCelsius(false);
                    try{
                        ((ThermometerFragment) remoteExamFragment.getCurrentFragment()).setThermometerUnit(false);
                    }catch (Exception exception){}
                }
                else
                if(unitName.contains("Kilograms")){
                    settings.setCurrentReadingWeightScaleIsKilograms(true);
                    ((WeightScaleManualEntryFragment) remoteExamFragment.getCurrentFragment()).setWeightScaleUnit(true);
                }else
                if(unitName.contains("Pounds")){
                    settings.setCurrentReadingWeightScaleIsKilograms(false);
                    ((WeightScaleManualEntryFragment) remoteExamFragment.getCurrentFragment()).setWeightScaleUnit(false);
                }
                UtilityManager.setMWSettings(settings);

                return;
            }

            if(command.startsWith("$cmd!FocusIntensity")){
                String[] values = command.split("\\|");
                int value = Integer.parseInt(values[1]);

                try {
                    if(liveSwitch.getMwCamera() == null) return;
                    if(value < 0)
                        value = 0;
                    if(System.currentTimeMillis() - lastFocusChange > 250) {
                        if (liveSwitch.getMwCamera() != null && liveSwitch.getMwCamera() instanceof CameraUVC)
                            ((CameraUVC)liveSwitch.getMwCamera()).setDynamicFocus(value * 10);
                        lastFocusChange = System.currentTimeMillis();
                    }
                } catch (Exception e) {}
                return;
            }

            if(command.startsWith("$cmd!StethoscopeFilter")){
                String[] values = command.split("\\|");
                String value = values[1];

                try {
                    if(value.equalsIgnoreCase("Lungs")) {
                        remoteStethoscopeFragment.stethoscopeConnectToDevice( (v)->{
                            if(canChangeStethoscopeFilter()) {
                                //getMedWandCommV2Stethoscope().StethoscopeFilter(StethoscopeFilter.Lungs);
                                remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Lungs);
                            }
                            sendACKWithDelay(()->{
                                liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Lungs");
                            });
                        }, (v)->{
                            lastCommand = null;
                            remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                            liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Default");
                        }, StethoscopeFilter.Lungs );

                    }else
                    if(value.equalsIgnoreCase("Heart")) {
                        remoteStethoscopeFragment.stethoscopeConnectToDevice( (v)->{
                            if(canChangeStethoscopeFilter()) {
                                //getMedWandCommV2Stethoscope().StethoscopeFilter(StethoscopeFilter.Heart);
                                remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Heart);
                            }

                            sendACKWithDelay(()->{
                                liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Heart");
                            });

                        }, (v)->{
                            lastCommand = null;
                            remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                            liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Default");
                        }, StethoscopeFilter.Heart );

                    }else
                    if(value.equalsIgnoreCase("Bowel")) {
                        remoteStethoscopeFragment.stethoscopeConnectToDevice( (v)->{
                                    if(canChangeStethoscopeFilter()) {
                                        //getMedWandCommV2Stethoscope().StethoscopeFilter(StethoscopeFilter.Bowel);
                                        remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Bowel);
                                    }
                                    sendACKWithDelay(()->{
                                        liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Bowel");
                                    });
                                }, (v)->{
                                    lastCommand = null;
                                    remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                                    liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Default");
                                },
                                StethoscopeFilter.Bowel);
                    }else
                    if(value.equalsIgnoreCase("Default")) {
                        if(canChangeStethoscopeFilter() && remoteStethoscopeFragment != null) {
                            //getMedWandCommV2Stethoscope().StethoscopeFilter(StethoscopeFilter.Default);
                            remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                            stopStethoscope( ()->{
                                liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Default");
                                remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                            } );
                            remoteStethoscopeFragment.setStethoscopeConnected(false);
                        }else{
                            if(remoteStethoscopeFragment != null)
                                remoteStethoscopeFragment.setStethoscopeConnected(false);
                            remoteStethoscopeFragment.changeStethoscopeFilter(StethoscopeFilter.Default);
                            liveSwitch.sendCommand("$cmd!ACK|StethoscopeFilter|Default");
                        }


                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return;
            }

            if(command.startsWith("$cmd!StethoscopeVolume")){
                try{
                    int pos = command.lastIndexOf("|");
                    String vol = command.substring(pos + 1);
                    int volNum = Integer.parseInt(vol);

                    if(remoteStethoscopeFragment != null)
                        remoteStethoscopeFragment.setStethoscopeSensitivity(volNum);
                }catch (Exception ex){}

                return;
            }

            if(command.startsWith("$cmd!Stop")){
                //            lastMedWandReading = null;
                //            if(medWandSensor == MedWandSensor.Temperature){
                ////                iceLinkConnection.medWandWriteLine("$read!$temp|"+ "ACK" + "|" + UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime()) + "|<" + "90.0" + "," + lastMedWandReading.TempObject + ">");
                //            }

                activity.runOnUiThread(()->{
                    if(remoteExamFragment.getCurrentFragment() != null)
                        remoteExamFragment.getCurrentFragment().startStopStreaming(false, (v)->{
                            Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(()->{
                                liveSwitch.sendCommand("$cmd!ACK|Stop");
                            }, 1000);

                        });
                });

                return;
            }

            if(command.startsWith("$cmd!Capture")){
                ((CameraFragment)remoteExamFragment.getCurrentFragment()).capturePhoto((v2)->{
                    activity.runOnUiThread(()->{
                        int totalPhotos = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getCameraPhotos().size();
                        String thumbnailAsBase64 = "";
                        MWRecord<String> lastPhotoRecord = null;
                        if(totalPhotos > 0) {
                            lastPhotoRecord = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getCameraPhotos().get(totalPhotos - 1);
                            thumbnailAsBase64 = getImageAsBase64(lastPhotoRecord.getData(), 320, 240, true);
                        }
                        //                    String photoPosTxt = String.format("%03d", totalPhotos);
                        liveSwitch.sendCommand("$cmd!ACK|Capture|<#" + lastPhotoRecord.getId() +", " + lastPhotoRecord.getMode() + ", data:image/JPEG;base64," + thumbnailAsBase64 + ">");
                    });
                });

                return;
            }

            if(command.startsWith("$cmd!CameraMedia|#")) {
                String imagePosition = command.substring(command.lastIndexOf("#") + 1);

                MWRecord<String> photoRecord = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getCameraPhotoById(imagePosition);
                if (photoRecord != null){
                    String imagePath = photoRecord.getData();
                    String imageBase64 = getImageAsBase64(imagePath, 0, 0, false);
                    liveSwitch.sendCommand("$cmd!ACK|CameraMedia|<#" + imagePosition + ", data:image/JPEG;base64," + imageBase64 + ">");
                }
                lastCommand = null;
                return;
            }

            if(command.startsWith("$cmd!Delete|<Camera")){
                String imagePosition = command.substring(command.lastIndexOf("#") + 1);
                imagePosition = imagePosition.replaceAll("<", "");
                imagePosition = imagePosition.replaceAll(">", "");

                MWRecord<String> photoRecord = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getCameraPhotoById(imagePosition);
                if(photoRecord != null) {
                    getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getCameraPhotos().remove(photoRecord);
                    liveSwitch.sendCommand("$cmd!ACK|Delete|<Camera," + imagePosition + ">");
                }

                return;
            }

            if(command.startsWith("$cmd!RecordStart")){
                try {
                    File recordFile = remoteStethoscopeFragment.initRemoteRecording();
                    liveSwitch.startRecordStethoscope(recordFile);
                }
                catch (Exception ex){}
                liveSwitch.sendCommand("$cmd!ACK|RecordStart|true");
                return;
            }

            if(command.startsWith("$cmd!RecordStop")){
                int totalRecords = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecords().size();
                if(totalRecords < 1) return;
                MWRecord<String> recordStethoscope = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecords().get(totalRecords - 1);
                liveSwitch.stopRecordingStethoscope(recordStethoscope);
                remoteStethoscopeFragment.stopRemoteRecording();


//                int totalRecords = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecords().size();
//                if(totalRecords < 1) return;
//
//                MWRecord<String> recordStethoscope = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecords().get(totalRecords - 1);
                //if(recordStethoscope != null)
                //    liveSwitch.sendCommand("$cmd!ACK|RecordStop|<" + recordStethoscope.getId() + "," + recordStethoscope.getName().replace("Stethoscope ", "") + ">");
                return;
            }

            if(command.startsWith("$cmd!StethoscopeMedia|")){

                String fileName = command.substring(command.lastIndexOf("|") + 1);
                fileName = fileName.replaceAll("<", "");
                fileName = fileName.replaceAll(">", "");

                MWRecord<String> stethoscopeRecord = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecordById(fileName);
                String filePath = null;
                if(stethoscopeRecord != null){
                    filePath = stethoscopeRecord.getData();
                    liveSwitch.sendCommand("$cmd!ACK|StethoscopeMedia|<" + fileName + ", data:audio/wav;base64," + UtilityManager.encodeFileToBase64(new File(filePath)) + ">");
                }
                lastCommand = null;

                return;
            }

            if(command.startsWith("$cmd!Delete|<Stethoscope")){

                String fileName = command.substring(command.lastIndexOf(",") + 1);
                fileName = fileName.replaceAll("<", "");
                fileName = fileName.replaceAll(">", "");

                MWRecord<String> stethoscopeRecord = getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecordById(fileName);

                if(stethoscopeRecord != null){
                    getRemoteExamFragment().getExamRecordViewModel().getPatientRecord().getStethoscopeRecords().remove(stethoscopeRecord);
                }

                liveSwitch.sendCommand("$cmd!ACK|Delete|<Stethoscope," + fileName + ">");

                return;
            }

            if(command.startsWith("$cmd!Mute")){

                return;
            }

            if(command.startsWith("$cmd!CameraMode|Full4K")){
                liveSwitch.turnOffOtoscopeCamera(false);

                activity.runOnUiThread(()->{

                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.FULL_4K, (v)->{
                        ((CameraFragment)remoteExamFragment.getCurrentFragment()).changeCameraMode(CameraMode.FULL_4K, (v1)->{
                            liveSwitch.setCameraMode(CameraMode.FULL_4K);
                            liveSwitch.setPendingCallBack((v2)->{
                                activity.runOnUiThread(()->{
                                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Full4K");
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });


                });

                return;
            }
            if(command.startsWith("$cmd!CameraMode|Full2K")){
                liveSwitch.turnOffOtoscopeCamera(false);

                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.FULL_2K,(v)->{
                        ((CameraFragment)remoteExamFragment.getCurrentFragment()).changeCameraMode(CameraMode.FULL_2K, (v1)->{
                            liveSwitch.setCameraMode(CameraMode.FULL_2K);
                            liveSwitch.setPendingCallBack((v2)->{
                                activity.runOnUiThread(()->{
                                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Full2K");
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });

                });

                return;
            }
            if(command.startsWith("$cmd!CameraMode|Full1080")){
                liveSwitch.turnOffOtoscopeCamera(false);

                activity.runOnUiThread(()->{

                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.FULL_1080,(v)->{
                        ((CameraFragment)remoteExamFragment.getCurrentFragment()).changeCameraMode(CameraMode.FULL_1080, (v2)->{
                            liveSwitch.setCameraMode(CameraMode.FULL_1080);
                            liveSwitch.setPendingCallBack((v5)->{
                                activity.runOnUiThread(()->{
                                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Full1080");
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });

                });

                return;
            }
            if(command.startsWith("$cmd!CameraMode|Full720")){
                liveSwitch.turnOffOtoscopeCamera(false);

                BaseExamFragment baseExamFragment = remoteExamFragment.getCurrentFragment();
                if(baseExamFragment instanceof BaseCameraFragment) {
                    activity.runOnUiThread(() -> {

                        ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.FULL_720,(v)->{
                            try {
                                ((CameraFragment) baseExamFragment).changeCameraMode(CameraMode.FULL_720, (v2) -> {
                                    liveSwitch.setCameraMode(CameraMode.FULL_720);
                                    liveSwitch.setPendingCallBack((v5) -> {
                                        activity.runOnUiThread(() -> {
                                            liveSwitch.sendCommand("$cmd!ACK|CameraMode|Full720");
                                        });
                                    });
                                });
                            }catch (Exception ex){}
                        }, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                            lastCommand = null;
                        });


                    });
                }else {
                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Full720");
                }

                return;
            }
            if(command.startsWith("$cmd!CameraMode|OtoscopePro")){
                liveSwitch.turnOffOtoscopeCamera(false);

                BaseExamFragment baseExamFragment = remoteExamFragment.getCurrentFragment();
                if(!(baseExamFragment instanceof BaseCameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|OtoscopePro");
                    return;
                }

                activity.runOnUiThread(()->{

                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.OTOSCOPE_PRO,(v)->{
                        RunnableContainer runnableContainer = new RunnableContainer();
                        ((CameraFragment)baseExamFragment).changeCameraMode(CameraMode.OTOSCOPE_PRO, runnableContainer, (v1)->{
                            liveSwitch.setCameraMode(CameraMode.OTOSCOPE_PRO);
                            liveSwitch.setPendingCallBack((v2)->{
                                activity.runOnUiThread(()->{
                                    sendACKWithDelay(()-> {
                                        if(runnableContainer.getRunnable() != null) runnableContainer.getRunnable().run();
                                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|OtoscopePro");
                                    });
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });



                });
                return;
            }
            if(command.startsWith("$cmd!CameraMode|Otoscope")){
                liveSwitch.turnOffOtoscopeCamera(false);

                BaseExamFragment baseExamFragment = remoteExamFragment.getCurrentFragment();
                if(!(baseExamFragment instanceof BaseCameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Otoscope");
                    return;
                }

                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.OTOSCOPE,(v)->{
                        RunnableContainer runnableContainer = new RunnableContainer();
                        ((CameraFragment)baseExamFragment).changeCameraMode(CameraMode.OTOSCOPE, runnableContainer, (v5)->{
                            liveSwitch.setCameraMode(CameraMode.OTOSCOPE);
                            liveSwitch.setPendingCallBack((v2)->{
                                activity.runOnUiThread(()->{
                                    sendACKWithDelay(()-> {
                                        if(runnableContainer.getRunnable() != null) runnableContainer.getRunnable().run();
                                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|Otoscope");
                                    });
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });

                });
                return;
            }

            if(command.startsWith("$cmd!CameraMode|Dermatoscope")){
                liveSwitch.turnOffOtoscopeCamera(false);

                BaseExamFragment baseExamFragment = remoteExamFragment.getCurrentFragment();
                if(!(baseExamFragment instanceof BaseCameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMode|Dermatoscope");
                    return;
                }

                activity.runOnUiThread(()->{

                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).otoscopeConnectToDevice(CameraMode.DERMATOSCOPE,(v)->{
                        RunnableContainer runnableContainer = new RunnableContainer();
                        ((CameraFragment)baseExamFragment).changeCameraMode(CameraMode.DERMATOSCOPE, runnableContainer, (v5)->{
                            liveSwitch.setCameraMode(CameraMode.DERMATOSCOPE);
                            liveSwitch.setPendingCallBack((v2)->{
                                activity.runOnUiThread(()->{
                                    sendACKWithDelay(()-> {
                                        if(runnableContainer.getRunnable() != null) runnableContainer.getRunnable().run();
                                       liveSwitch.sendCommand("$cmd!ACK|CameraMode|Dermatoscope");
                                    });
                                });
                            });
                        });
                    }, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        lastCommand = null;
                    });

                });
                return;
            }
            //camera control commands
            if(command.startsWith("$cmd!CameraZoom|+")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|+");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).zoomCamera(true);
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|+");
                });
                return;
            }
            if(command.startsWith("$cmd!CameraZoom|-")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|-");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).zoomCamera(false);
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|-");
                });

                return;
            }if(command.startsWith("$cmd!CameraZoom|Reset")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|Reset");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).resetCameraZoom();
                    liveSwitch.sendCommand("$cmd!ACK|CameraZoom|Reset");
                });

                return;
            }if(command.startsWith("$cmd!CameraMove|U")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|U");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).moveCamera(false, false);
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|U");
                });

                return;
            }if(command.startsWith("$cmd!CameraMove|D")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|D");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).moveCamera(false, true);
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|D");
                });

                return;
            }if(command.startsWith("$cmd!CameraMove|L")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|L");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).moveCamera(true, false);
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|L");
                });

                return;
            }
            if(command.startsWith("$cmd!CameraMove|Reset")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|Reset");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).resetCameraPosition();
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|Reset");
                });

                return;
            }
            if(command.startsWith("$cmd!CameraMove|R")){
                if(!(remoteExamFragment.getCurrentFragment() instanceof CameraFragment)){
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|R");
                    return;
                }
                activity.runOnUiThread(()->{
                    ((CameraFragment)remoteExamFragment.getCurrentFragment()).moveCamera(true, true);
                    liveSwitch.sendCommand("$cmd!ACK|CameraMove|R");
                });

                return;
            }
            if(command.startsWith("$cmd!ExamData|LabNotes|")){
                int startIndex = command.indexOf('<');
                int endIndex = command.lastIndexOf('>');
                String labNotes = command.substring(startIndex+1, endIndex);
                activity.runOnUiThread(()->{
                   if (remoteExamFragment.getCurrentFragment() instanceof LabNotesFragment)
                       ((LabNotesFragment)remoteExamFragment.getCurrentFragment()).onReceivedLabNotes(labNotes);
                   liveSwitch.sendCommand("$cmd!ACK|ExamData|LabNotes");
                });
                return;
            }

            boolean isRecognizedCommand = false;
            switch (command){
                case "$cmd!Switch|Home": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonHome, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|Home");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });

                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Temperature": {
                    remoteExamFragment.startNavigationLock();
                    medWandSensor = MedWandSensor.Temperature;
                    lastMedWandReading = null;
                    //                remoteExamFragment.getCurrentFragment().

                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonTemperature, (v)->{
                            //liveSwitch.sendCommand("$cmd!ACK|Temperature");
                        });
                    });

                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Respiratory": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonRespiratory, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|Respiratory");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });

                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|PainLevel": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonPainLevel, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|PainLevel");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });

                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|HeightScale": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonHeight, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|HeightScale");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });

                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Spo2": {
                    remoteExamFragment.startNavigationLock();
                    medWandSensor = MedWandSensor.Spo2;
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonSpo2, (v)->{
                            //liveSwitch.sendCommand("$cmd!ACK|Spo2");
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Spo2Manual": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonSpo2Manual, (v)->{
                            //liveSwitch.sendCommand("$cmd!ACK|Spo2Manual");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Stethoscope": {
                    remoteExamFragment.startNavigationLock();
                    medWandSensor = MedWandSensor.None;
                    //                liveSwitch.muteStethoscope(false);
                    isStethoscope = true;
                    previousViewIsStethoscope = true;

                    stopOtoscope(()->{
                        activity.runOnUiThread(()->{
                            remoteExamFragment.onClickId(SelfExamFragment.REMOTE_STETHOSCOPE, (v)->{
                                //liveSwitch.sendCommand("$cmd!ACK|Stethoscope");
                            });
                            try{
                                remoteStethoscopeFragment = (RemoteStethoscopeFragment) remoteExamFragment.getCurrentFragment();
                            }catch (Exception ex){}
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Camera": {
                    remoteExamFragment.startNavigationLock();
                    medWandSensor = MedWandSensor.None;
                    if(previousViewIsStethoscope){
                        stopStethoscope(() -> {
                            activity.runOnUiThread(()->{
                                remoteExamFragment.onClickId(R.id.buttonCamera, (v)->{
                                    //liveSwitch.sendCommand("$cmd!ACK|Camera");
                                });
                                //((CameraFragment)remoteExamFragment.getCurrentFragment()).setOtoscopeComm(liveSwitch.getMwCamera()); TODO replace or leave removed
                                //startOtoscope();
                            });
                        });
                        previousViewIsStethoscope = false;
                    }
                    else
                        activity.runOnUiThread(()->{
                            remoteExamFragment.onClickId(R.id.buttonCamera, (v)->{
                                //liveSwitch.sendCommand("$cmd!ACK|Camera");
                            });
                            //((CameraFragment)remoteExamFragment.getCurrentFragment()).setOtoscopeComm(liveSwitch.getMwCamera());
                            //startOtoscope();
                        });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|BloodPressure": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonBloodPressure, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|BloodPressure");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Glucometer": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonGlucometer, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|Glucometer");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Spirometer": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonSpirometer, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|Spirometer");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|WeightScale": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        forceRemoteExamViewPagerToSensorFragment();
                        remoteExamFragment.onClickId(R.id.buttonWeightScale, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|WeightScale");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|QtMedicalEcg": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonQtMedical, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|QtMedicalEcg");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|WaistSize": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonWaistSize, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|WaistSize");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|GlucoseToleranceTest": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonGlucoseToleranceTest, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|GlucoseToleranceTest");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|Cholesterol": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonCholesterol, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|Cholesterol");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }
                case "$cmd!Switch|LabNotes": {
                    remoteExamFragment.startNavigationLock();
                    activity.runOnUiThread(()->{
                        remoteExamFragment.onClickId(R.id.buttonLabNotes, (v)->{
                            liveSwitch.sendCommand("$cmd!ACK|LabNotes");
                            remoteExamFragment.stopNavigationLock();
                        });
                    });
                    isRecognizedCommand = true;
                    break;
                }

                case "$cmd!CameraMode|None": {

                    liveSwitch.turnOffOtoscopeCamera(true);

                    BaseExamFragment baseExamFragment = remoteExamFragment.getCurrentFragment();
                    if(!(baseExamFragment instanceof BaseCameraFragment)){
                        liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
                        return;
                    }

                    activity.runOnUiThread(()->{
                        ((BaseCameraFragment)baseExamFragment).changeCameraMode(CameraMode.NONE, (v)->{
                            ((BaseCameraFragment)baseExamFragment).disconnectCamera();
                            liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
//                            stopOtoscope(()->{
//                                ((BaseCameraFragment)baseExamFragment).disconnectCamera();
//                                liveSwitch.sendCommand("$cmd!ACK|CameraMode|None");
//                            });
                        });
                    });
                    isRecognizedCommand = true;
                    return;
                }
            }

            if(command.contains("$cmd!Exit|")){
                isExamEnding = true;
                activity.runOnUiThread(() -> {
                    String parameters = command.substring(command.indexOf("<") +1, command.length() - 1);
                    parameters = "[" + parameters + "]";
                    Type type = new TypeToken<List<String>>() {}.getType();
                    List<String> values = new Gson().fromJson(parameters, type);
                    RemoteExamData remoteExamData = new RemoteExamData();
                    if(values.size() > 0)
                        remoteExamData.setWebAppDevice(values.get(0));
                    if(values.size() > 1)
                        remoteExamData.setWebAppVersion(values.get(1));
                    if(values.size() > 2)
                        remoteExamData.setPatientNotes(values.get(2));
                    if(values.size() > 3)
                        remoteExamData.setDoctorNotes(values.get(3));

                    medWandViewModel.setRemoteExamData(remoteExamData);

                    NavController navController = Navigation.findNavController(remoteExamFragment.requireView());
                    remoteExamFragment.onEndSelfExam(navController);
                    muteMic(false);
                    ((ContainerRemoteExamFragment)containerRemoteExamFragment).stop();
                    //                    navController.navigateUp();
                });
                isRecognizedCommand = true;
            }


            if(!previousViewIsStethoscope && command.contains("Switch|") && !command.contains("Camera")){
                stopOtoscope(null);
            }

            if(command.startsWith("$cmd!Start|") && command.endsWith("|true")){
                lastMedWandReading = null;
                int startPos = command.indexOf("|");
                int endPos = command.lastIndexOf("|");
                String sensorAck = command.substring(startPos, endPos);

                if(command.contains("Stethoscope"))
                    isStethoscope = true;

                //            if(medWandSensor != MedWandSensor.None) {
                activity.runOnUiThread(() -> {
                    remoteExamFragment.getCurrentFragment().startStopStreaming(true, (v)->{
                        liveSwitch.sendCommand("$cmd!ACK|Start");
                    });
                });
                isRecognizedCommand = true;
            }

            if(!isStethoscope && previousViewIsStethoscope) {
                //            liveSwitch.muteStethoscope(true);
                stopStethoscope(null);
                previousViewIsStethoscope = false;
            }
            // Send Unrecognized ACK if he command is not recognized
            if (!isRecognizedCommand) liveSwitch.sendCommand("$cmd!ACK|Unrecognized");
        }catch ( Exception exception){
            exception.printStackTrace();
        }
    }

    private void forceRemoteExamViewPagerToSensorFragment(){
        if(shouldForceViewPagerToSensorFragment == null)
            shouldForceViewPagerToSensorFragment = new MutableLiveData<>(true);
        else shouldForceViewPagerToSensorFragment.setValue(true);
    }

    public void sendACKWithDelay(Runnable runnable){
        new Handler(Looper.getMainLooper()).postDelayed(runnable, Constants.ACK_DELAY_TIME);
    }

    private String getImageAsBase64(String imagePath, int width, int height, boolean resize) {
        BitmapFactory.Options bmOptions = new BitmapFactory.Options();
        Bitmap bitmap = BitmapFactory.decodeFile(imagePath, bmOptions);
        if(resize)
            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream .toByteArray();

        String encoded = Base64.encodeToString(byteArray, Base64.DEFAULT);

        return encoded;
    }

    public void setRemoteExamFragment(RemoteExamFragment remoteExamFragment) {
        this.remoteExamFragment = remoteExamFragment;
    }

    public RemoteExamFragment getRemoteExamFragment() {
        return remoteExamFragment;
    }


    public void updateStatusText(MedWandReading medWandReading) {
        if(medWandReading.Spo2 == null) return;

        if (!medWandReading.Spo2.isEmpty() || !medWandReading.PulseRate.isEmpty()) {
            medWandReading.Status = activity.getString(R.string.reading);
            return;
        }

        switch (medWandReading.Status) {
            case "something on sensor":
                medWandReading.Status = activity.getString(R.string.spo2_something_on_sensor);
                break;
            case "pulseOx success":
                medWandReading.Status = activity.getString(R.string.spo2_pulse_ox_success);
                break;
            case "excessive motion":
                medWandReading.Status = activity.getString(R.string.spo2_excessive_motion);
                break;
            case "algorithm is not ready":
                medWandReading.Status = activity.getString(R.string.spo2_finger_off);
                break;
            case "ready to measure":
                medWandReading.Status = activity.getString(R.string.spo2_finger_off);
                break;
            case "pressing too hard":
                medWandReading.Status = activity.getString(R.string.spo2_pressing_too_hard);
                break;
            case "ACK":

                break;
            case "ack":
                medWandReading.Status = "ACK";
                break;
            default:
                medWandReading.Status = activity.getString(R.string.spo2_finger_off);
                break;
        }
    }

    MedWandReading lastMedWandReading;

    public void ReadingReceived(MedWandReading medWandReading) {
        medWandViewModel.getMWLogInstance().verbose("RemoteExamViewModel.ReadingReceived()", UtilityManager.stringify(medWandReading), "Top of method");
        String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
        String status = "success";
        if(medWandReading.Status.toLowerCase().equalsIgnoreCase("ack"))
            status = "ACK";
        if(medWandReading.Status.equalsIgnoreCase("disconnected")){
            status = "disconnected";
        }

        switch (medWandSensor){
            case Temperature:
                String tempValue = medWandReading.TempObject;
                if(medWandReading.TempObject != null && !medWandReading.TempObject.equals("--")) {
                    lastMedWandReading = medWandReading;
                    if (UtilityManager.isParsableAsDouble(tempValue) && UtilityManager.getMWSettings().isCurrentReadingThermometerScaleIsCelsius()) {
                        tempValue = String.format(Locale.US, "%.2f", UtilityManager.convertToCelsius(Double.parseDouble(tempValue)));
                    }
                }
                if (status.equals("ACK")) liveSwitch.sendCommandData("$read!$temp|"+ status + "|" + timestamp + "|<" + medWandReading.TempAmbient + "," + tempValue + "," + Constants.MEDWAND_DEVICE_NAME + ">");
                else liveSwitch.sendCommandData("$read!$temp|"+ status + "|" + timestamp + "|<" + medWandReading.TempAmbient + "," + tempValue + ">");
                break;
            case Spo2:
                updateStatusText(medWandReading);

                if(medWandReading.Status.equalsIgnoreCase("disconnected") || (medWandReading.Spo2 != null && !medWandReading.Spo2.isEmpty() && !medWandReading.PulseRate.isEmpty())) {
                    lastMedWandReading = medWandReading;
                    if (status.equals("ACK")) liveSwitch.sendCommandData("$read!$spo2|" + medWandReading.Status + "|" + timestamp + "|<" + medWandReading.Spo2 + "," + medWandReading.PulseRate + "," + Constants.MEDWAND_DEVICE_NAME + ">");
                    else liveSwitch.sendCommandData("$read!$spo2|" + medWandReading.Status + "|" + timestamp + "|<" + medWandReading.Spo2 + "," + medWandReading.PulseRate + ">");
                }
                else {
                    if(lastMedWandReading != null && !lastMedWandReading.Spo2.isEmpty() && !lastMedWandReading.PulseRate.isEmpty())
                        if (status.equals("ACK")) liveSwitch.sendCommandData("$read!$spo2|" + medWandReading.Status + "|" + timestamp + "|<" + lastMedWandReading.Spo2 + "," + lastMedWandReading.PulseRate + "," + Constants.MEDWAND_DEVICE_NAME + ">");
                        else liveSwitch.sendCommandData("$read!$spo2|" + medWandReading.Status + "|" + timestamp + "|<" + lastMedWandReading.Spo2 + "," + lastMedWandReading.PulseRate + ">");
                    else{
                        liveSwitch.sendCommandData("$read!$spo2|" + medWandReading.Status + "|" + timestamp + "|<--,-->");
                    }
                }
                break;
        }
    }

    public void startOtoscope()
    {
        IAction0 startFn = () -> {
            getLiveSwitch().startLocalMediaOtoscope().then(o -> {
                getLiveSwitch().establishOtoscopeConnection();
            }, e -> {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not start local media");
            });
        };

        startFn.invoke();
    }

    public void startStethoscope()
    {
        IAction0 startFn = () -> {
            getLiveSwitch().startLocalMediaStethoscope().then(o -> {
                getLiveSwitch().establishStethoscopeConnection();
            }, e -> {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not start local media");
            });
        };

        startFn.invoke();
    }

    private void stopOtoscope(IAction0 callback)
    {
        IAction0 startFn = () -> {
            getLiveSwitch().stopLocalMediaOtoscope().then(o -> {
                if(callback != null)
                    callback.invoke();
            }, e -> {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not start local media");
            });
        };

        startFn.invoke();
    }

    public void stopStethoscope(IAction0 callback)
    {
        IAction0 startFn = () -> {
            getLiveSwitch().stopLocalMediaStethoscope().then(o -> {
                if(callback != null)
                    callback.invoke();

            }, e -> {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), "", "Could not start local media");
            });
        };

        startFn.invoke();
    }

    public void initCameraSelections(SourceInput[] inputs, SourceInput currentSourceInput){
        activity.runOnUiThread(()->{
            if(containerRemoteExamFragment != null){
                containerRemoteExamFragment.updateSpinnerCameraSelection(inputs, currentSourceInput);
            }
        });
    }

    public void changeCamera(SourceInput sourceInput){
        liveSwitch.changeCamera(sourceInput);
    }

    public void muteMic(Boolean isMicMute) {
        liveSwitch.muteLocalMediaMic(isMicMute);
    }

    public void muteSpeaker(Boolean isSpeakerMute) {
        liveSwitch.muteLocalMediaSpeaker(isSpeakerMute);
    }

    public void muteCamera(Boolean isCameraMute) {
        liveSwitch.muteLocalMediaCamera(isCameraMute);
    }

    public void onMaxAmplitudeChange(double amplitude) {
        if(remoteStethoscopeFragment != null){
            remoteStethoscopeFragment.onMaxAmplitudeChange(amplitude);
        }
    }

    public void sendExitMessage() {
        liveSwitch.sendCommand("$cmd!Exit|True");
    }

    public File createNewFile(){
        return new File(activity.getExternalFilesDir(Environment.DIRECTORY_MUSIC), generateRawFileName());
    }

    private String generateRawFileName() {
        Date date = Calendar.getInstance().getTime();
        DateFormat dateFormat = new SimpleDateFormat("yyyy_mm_dd_hh_mm_ss");
        String name = "mw_" + dateFormat.format(date) + ".wav";

        return name;
    }

    public void notifyThatPatientEnteredTheExamRoom() {
        medWandViewModel.notifyThatPatientEnteredTheExamRoom();
    }

    public void onDoctorJoinedTheSession(){
        containerRemoteExamFragment.onDoctorJoinedTheSession();
    }

    public void onSomeoneJoinedTheSession(){
        containerRemoteExamFragment.onSomeoneJoinedTheSession();
    }

    public void onDoctorLeftTheSession(){
        if (isExamEnding) return;
        containerRemoteExamFragment.onDoctorLeftTheSession();
    }

//    public void setMedWandCommV2(Controller medWandCommV2) {
//        this.medWandCommV2 = medWandCommV2;
//    }

    public boolean canChangeStethoscopeFilter() {
        if(remoteStethoscopeFragment == null) return false;
        return remoteStethoscopeFragment.isMedWandAttached();
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void sendSelectSensorCommand() {
        if (liveSwitch != null) liveSwitch.sendCommand("$cmd!Nav|SELECT_SENSOR");
    }

    public void sendNavHomeCommand() {
        if (liveSwitch != null) liveSwitch.sendCommand("$cmd!Nav|HOME");
    }

    public void cleanAllData() {
        liveDataMessage = new MutableLiveData<>();
        examRoomPatientEntryResponseMutableLiveData = new MutableLiveData<>();
        remoteExamFragment = null;
        medWandSensor = null;
        containerRemoteExamFragment = null;
        previousViewIsStethoscope = false;
        remoteStethoscopeFragment = null;
        medWandViewModel = null;
        lastCommand = null;
        doctorId = null;
    }
}
