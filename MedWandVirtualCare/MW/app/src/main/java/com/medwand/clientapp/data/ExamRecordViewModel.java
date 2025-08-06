package com.medwand.clientapp.data;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.FileUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.Gson;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.PatientRecord;
import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.R;
import com.medwand.clientapp.model.SDKTestCaptures;
import com.medwand.clientapp.model.SDKTestExport;
import com.medwand.clientapp.ui.fragments.summary.SummaryFragment;
import com.medwand.clientapp.utility.UtilityManager;

import mw.medwandcomm.Controller;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Created by Yadrian Serrano Garcia on 8/31/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRecordViewModel extends ViewModel {

    private final int LEGEND_HEIGHT = 65;

    private MutableLiveData<PatientRecord> liveDataPatientRecord = new MutableLiveData<>();

    private MutableLiveData<Controller> liveDataMedWandController = new MutableLiveData<>();

    public String unsavedLabNotes = null;

    public ExamRecordViewModel() {
    }

    public MutableLiveData<PatientRecord> getLiveDataPatientRecord() {
        return liveDataPatientRecord;
    }

    public PatientRecord createPatientRecord() {
        PatientRecord savedPatientRecord = UtilityManager.getPatientRecordCache();
        if (savedPatientRecord == null) savedPatientRecord = new PatientRecord();
        this.liveDataPatientRecord.setValue(savedPatientRecord);
        return liveDataPatientRecord.getValue();
    }

    public PatientRecord getPatientRecord(){
        return liveDataPatientRecord.getValue();
    }

    public void savePatientRecordToCache() {
        UtilityManager.setPatientRecordCache(liveDataPatientRecord.getValue());
    }

    public void deletePhoto(int position){
        if(getPatientRecord() == null || getPatientRecord().getCameraPhotos() == null) return;
        getPatientRecord().getCameraPhotos().remove(position);
    }

    public void deletePhotoById(String id) {
        if(getPatientRecord() == null || getPatientRecord().getCameraPhotos() == null) return;
        int deleteIndex = -1;
        for (int i = 0; i < getPatientRecord().getCameraPhotos().size(); i++) {
            if (getPatientRecord().getCameraPhotos().get(i).getId().equals(id)) {
                deleteIndex = i;
                break;
            }
        }
        if (deleteIndex >= 0) getPatientRecord().getCameraPhotos().remove(deleteIndex);
    }

    public void deleteStethoscopeRecord(int position){
        if(getPatientRecord() == null || getPatientRecord().getStethoscopeRecords() == null) return;
        getPatientRecord().getStethoscopeRecords().remove(position);
    }

    public boolean examStarted(){
        return liveDataPatientRecord.getValue() != null;
    }

    private void copyCameraImages(Context context, File exportDirectory, PatientRecord patientRecord) throws IOException {
        for (int i = 0; i < patientRecord.getCameraPhotos().size(); i++) {
            String cameraFileName = patientRecord.getCameraPhotos().get(i).getName() + ".png";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                FileUtils.copy(new FileInputStream(patientRecord.getCameraPhotos().get(i).getData()), new FileOutputStream(new File(exportDirectory, cameraFileName)));

                if(UtilityManager.examType == ExamType.LOCAL) {
                    //Saving Image File as base64 for testing purpose
                    String imageBase64 = UtilityManager.getImageAsBase64(patientRecord.getCameraPhotos().get(i).getData(), 0, 0, false);
                    File fileBase64 = new File(exportDirectory + "/" + patientRecord.getCameraPhotos().get(i).getName() + ".png.txt");
                    FileWriter fileWriter = new FileWriter(fileBase64);
                    fileWriter.append("data:image/png;base64," + imageBase64);
                    fileWriter.close();

                    //Saving Image as JPEG
                    try {
                        Bitmap bitmap = BitmapFactory.decodeFile(patientRecord.getCameraPhotos().get(i).getData());
                        FileOutputStream out = new FileOutputStream(new File(exportDirectory, patientRecord.getCameraPhotos().get(i).getName() + ".jpeg"));
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out); //100-best quality
                        out.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    //Saving Image JPEG File as base64 for testing purpose
                    String imageBase64JPEG = UtilityManager.encodeFileToBase64(new File(exportDirectory, patientRecord.getCameraPhotos().get(i).getName() + ".jpeg"));
                    File fileBase64JPEG = new File(exportDirectory + "/" + patientRecord.getCameraPhotos().get(i).getName() + ".jpeg.txt");
                    FileWriter fileWriterJPEG = new FileWriter(fileBase64JPEG);
                    fileWriterJPEG.append("data:image/jpeg;base64," + imageBase64JPEG);
                    fileWriterJPEG.close();

                    //zip(new String[]{cameraFileName}, exportDirectory.getAbsolutePath() + "/" + patientRecord.getCameraPhotos().get(i).getName() + ".png.zip");
                }
            }else{
                UtilityManager.copyFile(new FileInputStream(patientRecord.getCameraPhotos().get(i).getData()), new FileOutputStream(new File(exportDirectory, cameraFileName)));
            }
        }
    }

    private void copyStethoscopeAudio(Context context, File exportDirectory, PatientRecord patientRecord) throws IOException {
        for (int i = 0; i < patientRecord.getStethoscopeRecords().size(); i++) {

            MWRecord<String> mwRecord = patientRecord.getStethoscopeRecords().get(i);

            String stethoscopeFileName = mwRecord.getName() + ".wav";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                FileUtils.copy(new FileInputStream(mwRecord.getData()), new FileOutputStream(new File(exportDirectory, stethoscopeFileName)));

                if(UtilityManager.examType == ExamType.LOCAL) {
                    //Saving Audio File as base64 for testing purpose
                    File fileBase64 = new File(exportDirectory + "/" + mwRecord.getName() + ".wav.txt");
                    FileWriter fileWriter = new FileWriter(fileBase64);
                    fileWriter.append("data:audio/wav;base64," + UtilityManager.encodeFileToBase64(new File(mwRecord.getData())));
                    fileWriter.close();

                    //Save Mp3 version
//                    FFmpegHelper.convert(context, new File(exportDirectory, stethoscopeFileName), new IFFmpegCallback() {
//                        @Override
//                        public void onSuccess(File convertedFile) {
//                            try {
//                                //Saving Audio MP3 File as base64 for testing purpose
//                                File fileBase64Mp3 = new File(exportDirectory + "/" + mwRecord.getName() + ".mp3.txt");
//                                FileWriter fileWriterMP3 = new FileWriter(fileBase64Mp3);
//                                fileWriterMP3.append("data:audio/mp3;base64," + UtilityManager.encodeFileToBase64(new File(exportDirectory, mwRecord.getName() + ".mp3")));
//                                fileWriterMP3.close();
//                            } catch (Exception ex) {}
//                        }
//
//                        @Override
//                        public void onFailure(Exception ex) {}
//                    });

                }

            }else{
                UtilityManager.copyFile(new FileInputStream(mwRecord.getData()), new FileOutputStream(new File(exportDirectory, stethoscopeFileName)));
            }
        }
    }

    public static Bitmap loadBitmapFromView(View view, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width , height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        view.layout(0, 0, width, height);

        Drawable drawable =view.getBackground();//Get the view’s background
        if (drawable!=null)
            drawable.draw(canvas); //has background drawable, then draw it on the canvas
        else
            canvas.drawColor(Color.WHITE); //does not have background drawable, then draw white background on the canvas
        view.draw(canvas);
        return bitmap;
    }

    public void zip(String[] _files, String zipFileName) {
        try {
            int BUFFER = 1024;
            BufferedInputStream origin = null;
            FileOutputStream dest = new FileOutputStream(zipFileName);
            ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(
                    dest));
            byte data[] = new byte[BUFFER];

            for (int i = 0; i < _files.length; i++) {
                FileInputStream fi = new FileInputStream(_files[i]);
                origin = new BufferedInputStream(fi, BUFFER);

                ZipEntry entry = new ZipEntry(_files[i].substring(_files[i].lastIndexOf("/") + 1));
                out.putNextEntry(entry);
                int count;

                while ((count = origin.read(data, 0, BUFFER)) != -1) {
                    out.write(data, 0, count);
                }
                origin.close();
            }

            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cleanAllData() {
        if(liveDataPatientRecord != null)
            liveDataPatientRecord.setValue(null);
        liveDataPatientRecord = new MutableLiveData<>();
    }

    public MutableLiveData<Controller> getLiveDataMedWandController() {
        return liveDataMedWandController;
    }

    public void setLiveDataMedWandController(MutableLiveData<Controller> liveDataMedWandController) {
        this.liveDataMedWandController = liveDataMedWandController;
    }
}
