package com.medwand.clientapp.ui.fragments.sensors;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;

import com.github.barteksc.pdfviewer.listener.OnLoadCompleteListener;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.FragmentQtMedicalBinding;
import com.medwand.clientapp.model.DeviceInformation;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.QtMedicalData;
import com.medwand.clientapp.ui.dialogs.GenericFullScreenDialog;
import com.medwand.clientapp.ui.fragments.summary.QtMedicalRecordFragment;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWTutorial;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedList;
import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class QtMedicalFragment extends BaseExamFragment implements View.OnClickListener{
    private FragmentQtMedicalBinding binding;
    private String qtMedicalExamId;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQtMedicalBinding.inflate(inflater, container, false);
        binding.setIsRemoteExam(isRemoteExam);

        initView();

        return binding.getRoot();
    }

    @Override
    public void initView() {
        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(),"", "");
        super.initView();
        binding.pdfView.setVisibility(View.GONE);

        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTING_MANUAL);

        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.leftButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.rightButtonContainer.setVisibility(View.GONE);
            binding.layoutCardViewInformation.textViewCurrentImagePosition.setVisibility(View.GONE);
            binding.layoutCardViewInformation.imageTutorial.setMaxHeight(400);
        }

        binding.buttonStart.setOnClickListener((v)->{
            startStopStreaming(true);
        });

        initHelpTutorial();

        binding.setEnableSave(false);

        binding.setRecordingsCount(examRecordViewModel.getPatientRecord().getQtMedicalRecord() != null ?  1 : 0);

        binding.buttonReview.setOnClickListener(this);


    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
//        binding.setBleSensorConnectionStatus(MedWandStatusNaming.NO_STARTED);
    }

    public void initHelpTutorial(){
        if(getResources().getBoolean(R.bool.isPhone) && !isRemoteExam() && !UtilityManager.displayedTemperatureTutorial(getContext()) && UtilityManager.getMWSettings().isShowHelpInstructions()) {
            showTutorialDialog(MWTutorial.QT_MEDICAL);
        }else{

        }
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonNext.setOnClickListener(this);
            binding.layoutCardViewInformation.buttonPlayVideo.setOnClickListener(this);
            helpImages = new LinkedList<>();
            helpImages.add(R.drawable.help1image);
//        helpImages.add(R.drawable.ic_qt_medical_logo);
            helpImagePosition = 0;
            binding.setTotalImages(helpImages.size());
            binding.layoutCardViewInformation.textViewHelpText.setText(Html.fromHtml(getString(R.string.qt_medical_tutorial)));
            binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
        }
        binding.setShowPlayVideo(false);

        updateButtonState();

        binding.helpButton.setOnClickListener((v)->{
            showTutorialDialog(MWTutorial.QT_MEDICAL);
        });

    }

    public void updateButtonState(){
        if(binding.layoutCardViewInformation != null) {
            binding.layoutCardViewInformation.buttonPrevious.setEnabled(helpImagePosition > 0);
            binding.layoutCardViewInformation.buttonNext.setEnabled(helpImagePosition + 1 < helpImages.size());
        }

        binding.setCurrentPosition(helpImagePosition + 1);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.buttonPrevious:{
                if(helpImagePosition > 0)
                    helpImagePosition --;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonNext:{
                if(helpImagePosition < helpImages.size() - 1)
                    helpImagePosition++;
                if(binding.layoutCardViewInformation != null)
                    binding.layoutCardViewInformation.imageTutorial.setImageResource(helpImages.get(helpImagePosition));
                updateButtonState();
                break;
            }
            case R.id.buttonReview:{
                QtMedicalRecordFragment qtMedicalRecordFragment = new QtMedicalRecordFragment();
                qtMedicalRecordFragment.setSelfExamFragment(true);
                GenericFullScreenDialog customAlertDialog = new GenericFullScreenDialog(getActivity(), getString(R.string.review_qt_medical_ecg), qtMedicalRecordFragment, (v)->{
                    binding.setRecordingsCount(examRecordViewModel.getPatientRecord().getQtMedicalRecord() != null ?  1 : 0);
                });
                customAlertDialog.show(getChildFragmentManager(),"dialog");
                break;
            }
        }
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }

    @Override
    public void startStopStreaming(boolean startStreaming, boolean sleepMode) {

        startStopStreaming(startStreaming, null);

    }

    @Override
    public void startStopStreaming(boolean startStreaming, View.OnClickListener onClickListenerCallback) {

        if(examViewModel == null) return;

        if(startStreaming) {
            launchQtMedicalApp();
        }
        else{
            Intent bringToForegroundIntent = new Intent(getContext(), MainActivity.class);
            bringToForegroundIntent.setFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(bringToForegroundIntent);
        }

        if(onClickListenerCallback != null)
            onClickListenerCallback.onClick(null);
    }

    public void launchQtMedicalApp(){

        if(UtilityManager.isQtMedicalAppAvailable(getContext()) == false){
            if(isRemoteExam()) {
                remoteExamViewModel.getLiveSwitch().sendCommandData("$status!QT Medical ECG Not Installed|false");
            }

            return;
        }

        qtMedicalExamId = UUID.randomUUID().toString();
        Intent intent = new Intent(Constants.ACTION_QTM_RECORD_ECG);
        intent.putExtra(Constants.EXTRA_PATIENT_ID, qtMedicalExamId);
        intent.putExtra(Constants.EXTRA_RETURN_PDF_REPORT, true);

        startActivityForResult(intent, Constants.REQUEST_QTM_ECG_RECORDING);

        if(isRemoteExam()){
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!QT Medical ECG Started|true" );
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        if(requestCode == Constants.REQUEST_QTM_ECG_RECORDING && isRemoteExam()){ // && resultCode == Activity.RESULT_CANCELED
            if(remoteExamViewModel != null && remoteExamViewModel.getLiveSwitch() != null)
                remoteExamViewModel.getLiveSwitch().sendCommandData("$status!QT Medical ECG Stopped|false" );
        }

        if (requestCode == Constants.REQUEST_QTM_ECG_RECORDING && resultCode == Activity.RESULT_OK && data != null && Constants.ACTION_QTM_RETURN_FILE.equals(data.getAction())) {
            Bundle extras = data.getExtras();
            String patientID = extras.getString(Constants.EXTRA_PATIENT_ID);
            String fileName = extras.getString(Constants.EXTRA_FILE_NAME);
            String recorderSN = extras.getString(Constants.EXTRA_RECORDER_SN);

            processClipData(data.getClipData(), recorderSN);

            return;
        }

        super.onActivityResult(requestCode, resultCode, data);
    }

    private void processClipData(ClipData clipData, String recorderSN) {
        for (int i = 0; i < clipData.getItemCount(); i++) {
            ClipData.Item item = clipData.getItemAt(i);
            Uri uri = item.getUri();
            if (uri.toString().endsWith("pdf"))
                processUri(uri, recorderSN);
        }
    }

    private void processUri(Uri uri, String recorderSN) {

        File destinationFolder = getActivity().getCacheDir();
//        String filePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + "/MWExamReport/" + "file_" + qtMedicalExamId + "_";
        String filePath = destinationFolder + "file_" + qtMedicalExamId + "_";
        File rootDirectory = new File(filePath);
        if(!rootDirectory.exists()){
            rootDirectory.mkdir();
        }

        String filename = new File(uri.getPath()).getName();
        filename = filePath + filename;

        InputStream in = null;
        OutputStream out = null;
        byte[] buf = new byte[1024];
        int len;
        try {
            in = getActivity().getContentResolver().openInputStream(uri);
            out = new FileOutputStream(filename);
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.close();
            in.close();
        } catch (Exception e) {}

        //delete original file
        deleteFileFromUri(uri);

        try{
            addQtMedicalRecord(filename, recorderSN);
        }catch (Exception ex){}

        loadPdfFromFile(new File(filename));
    }

    public void addQtMedicalRecord(String path, String recorderSN) throws FileNotFoundException {
        initPatientRecord();

        MWRecord<QtMedicalData> mwRecord = new MWRecord<>();
        mwRecord.setName("QtMedicalEcg " +  String.format("%03d",1));
        mwRecord.setId(1 + "");
        Bitmap bitmapFullsize = UtilityManager.createImageFromPDFUri(Uri.fromFile(new File(path)), getActivity(), false);

//        saveBitmapToLocal(thumbnail); //FOR TESTING ONLY
        String base64String = UtilityManager.getStringFromBitmap(bitmapFullsize);

        QtMedicalData qtMedicalData = new QtMedicalData(path, base64String, recorderSN);
        mwRecord.setData(qtMedicalData);
        //examRecordViewModel.getPatientRecord().getQtMedicalEcg().add(mwRecord);
        examRecordViewModel.getPatientRecord().setQtMedicalRecord(mwRecord);
        DeviceInformation deviceInformation = new DeviceInformation();
        deviceInformation.deviceName = "QtMedical";
        deviceInformation.deviceSerialNumber =  recorderSN;
        examRecordViewModel.getPatientRecord().QtMedicalDeviceInfo = deviceInformation;
        binding.setRecordingsCount(examRecordViewModel.getPatientRecord().getQtMedicalRecord() != null ?  1 : 0);

        if(isRemoteExam()) {
//            Bitmap thumbnail = UtilityManager.createImageFromPDFUri(Uri.fromFile(new File(path)), getActivity(), true);
//            notifyRemoteExam(thumbnail);
            notifyRemoteExam(bitmapFullsize);
        }
    }

    public void loadPdfFromFile(File pdfPath){

        binding.pdfView.zoomTo(2.0f);
        //library documentation: https://github.com/barteksc/AndroidPdfViewerV2
//        binding.pdfView.fitToWidth();
        binding.pdfView.fromFile(pdfPath)
                .enableSwipe(true) // allows to block changing pages using swipe
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)
                .onLoad(new OnLoadCompleteListener() {
                    @Override
                    public void loadComplete(int nbPages) {
//                        binding.pdfView.fitToWidth();

                        binding.pdfView.zoomTo(2.23f);

                    }
                })
                .enableAntialiasing(true) // improve rendering a little bit on low-res screens
                // spacing between pages in dp. To define spacing color, set view background
                .spacing(0)
//                .invalidPageColor(Color.WHITE) // color of page that is invalid and cannot be loaded
                .load();
        binding.pdfView.setVisibility(View.VISIBLE);
    }

    public void deleteFileFromUri(Uri uri) {
        ContentResolver contentResolver = getContext().getContentResolver();
        contentResolver.delete(uri, null, null);
    }

    public void notifyRemoteExam(Bitmap thumbnail){
        int totalPhotos = examRecordViewModel.getPatientRecord().getQtMedicalRecord() != null ?  1 : 0;
        String thumbnailAsBase64 = "";
        MWRecord<QtMedicalData> lastQtMedicalEcgRecord = null;
        if(totalPhotos > 0) {
            lastQtMedicalEcgRecord = examRecordViewModel.getPatientRecord().getQtMedicalRecord();
            thumbnailAsBase64 = UtilityManager.getImageAsBase64(thumbnail);
        }

        remoteExamViewModel.getLiveSwitch().sendCommand("$cmd!ACK|Capture|<#" + lastQtMedicalEcgRecord.getId() +", " + lastQtMedicalEcgRecord.getName().replaceAll("QtMedicalEcg ", "") + ", data:image/JPEG;base64," + thumbnailAsBase64 + ">");

        remoteExamViewModel.getLiveSwitch().sendCommandData("$status!QT Medical ECG Completed|false");
    }

}
