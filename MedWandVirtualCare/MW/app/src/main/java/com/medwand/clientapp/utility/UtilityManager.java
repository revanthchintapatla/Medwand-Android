package com.medwand.clientapp.utility;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.location.LocationManager;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract;
import android.text.Html;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.location.LocationManagerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.model.*;
import com.medwand.clientapp.model.pcc.PccPatientResponse;
import com.medwand.clientapp.model.response.ExamRoomCheckInResponse;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.BuildConfig;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.R;
import com.medwand.clientapp.databinding.LayoutSnackbarBinding;
import com.medwand.clientapp.ui.dialogs.TutorialVideoDialog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

import mw.medwandcomm.Controller;
import mw.medwandcomm.MedWandReading;
import okhttp3.Authenticator;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class UtilityManager {

    //public static Controller medWandCommV2;

    public static boolean openDrawer;
    public static boolean processedDeepLink;
    public static String currentDeepLink;
    public static boolean enableMedWandApp = false;
    public static ExamType examType = ExamType.NONE;
    public static AppTarget appTarget = AppTarget.None;
    public static MedWandEnvironment medWandEnvironment = MedWandEnvironment.PRODUCTION;
    public static MainActivity currentActivity;

    public static String MEDWAND_API_HOST = "";
    public static String deviceModel;

    public static String getMedWandVersionName(){
        return BuildConfig.VERSION_NAME;
    }


    public static OkHttpClient getHttpClient(Authenticator authenticator, Interceptor... interceptors){
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

        httpClient.connectTimeout(Duration.ofSeconds(Constants.CONNECTION_TIMEOUT));
        httpClient.readTimeout(Duration.ofSeconds(Constants.CONNECTION_TIMEOUT));

        if(BuildConfig.DEBUG)
            httpClient.addInterceptor(logging);

        if(authenticator != null)
            httpClient.authenticator(authenticator);

        if(interceptors != null)
            for(Interceptor interceptor : interceptors)
                httpClient.addInterceptor(interceptor);

        return httpClient.build();
    }

    public static Retrofit getRetrofit(Authenticator authenticator, Interceptor... interceptors){
        OkHttpClient httpClient = getHttpClient(authenticator, interceptors);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build();

        return retrofit;
    }

    public static <T> T getPreferenceValue(Context context, String key, Class<T> tClass){

        SharedPreferences preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE);

        if(tClass.getSimpleName().equalsIgnoreCase(String.class.getSimpleName()))
            return (T) preferences.getString(key, null);
        if(tClass.getSimpleName().equalsIgnoreCase(Boolean.class.getSimpleName()))
            return (T) Boolean.valueOf(preferences.getBoolean(key, false));
        if(tClass.getSimpleName().equalsIgnoreCase(Float.class.getSimpleName()))
            return (T) Float.valueOf(preferences.getFloat(key, 0));
        if(tClass.getSimpleName().equalsIgnoreCase(Integer.class.getSimpleName()))
            return (T) Integer.valueOf(preferences.getInt(key, 0));
        if(tClass.getSimpleName().equalsIgnoreCase(Long.class.getSimpleName()))
            return (T) Long.valueOf(preferences.getLong(key, 0));

        return null;
    }

    public static <T> void savePreferenceValue(Context context, String key, T value){
        SharedPreferences preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        if(value instanceof String)
            editor.putString(key, (String) value);
        else
        if(value instanceof Boolean)
            editor.putBoolean(key, (Boolean) value);
        else
        if(value instanceof Float)
            editor.putFloat(key, (Float) value);
        else
        if(value instanceof Long)
            editor.putLong(key, (Long) value);
        else
        if(value instanceof Integer)
            editor.putInt(key, (Integer) value);

        editor.commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void addKnownDevice(Context context, String key, String address) {
        SharedPreferences preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        HashSet<String> knownDevices = getKnownDevices(context, key);
        knownDevices.add(address);
        editor.putStringSet(key, knownDevices);
        editor.commit();
    }

    public static HashSet<String> getKnownDevices(Context context, String key) {
        SharedPreferences preferences = context.getSharedPreferences(Constants.PREFERENCE_FILE_NAME, Context.MODE_PRIVATE);
        return (HashSet<String>) preferences.getStringSet(key, new HashSet<>());
    }

    public static String cleanMessage(String value) {
        try {
            if (value == null || value.isEmpty()) return value;
            if (value.contains("<script")) return Html.escapeHtml(value);
            if (value.contains("<noscript")) return Html.escapeHtml(value);
            if (value.contains("<img")) return Html.escapeHtml(value);
            if (value.contains("<htm")) return Html.escapeHtml(value);
            if (value.contains("<meta")) return Html.escapeHtml(value);
            if (value.contains("<link")) return Html.escapeHtml(value);
            if (value.contains("<style")) return Html.escapeHtml(value);
            if (value.contains("<body")) return Html.escapeHtml(value);
            if (value.contains("<iframe")) return Html.escapeHtml(value);
            if (value.contains("style")) return Html.escapeHtml(value);
            if (value.contains("import")) return Html.escapeHtml(value);
            if (value.contains("onerror")) return Html.escapeHtml(value);
            return value;
        } catch (Exception e) {
            return "Message not allowed!";
        }
    }

    public static boolean isBleWeighScaleConnected(Activity activity){
        Boolean isConnected = getPreferenceValue(activity, "weight_scale_ble_connected", Boolean.class);
        return isConnected.booleanValue();
    }

    public static String getDeviceId() {
        return android.provider.Settings.Secure.getString(MedWandApplication.getInstance().getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
    }

    public static String stringify(Object obj){
        return new Gson().toJson(obj);
    }

    public static String getCurrentMethodName() {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        StackTraceElement element = null;
        if (stackTraceElements.length >= 3)
            element  = stackTraceElements[3];
        else return "unknown";
        return element.getClassName() + "." + element.getMethodName();
    }

    public static String getMedWandStatusForLogging() {
//        if (medWandCommV2 == null) return "medWandCommV2 == null";
//        if (medWandCommV2.Status == null) return "medWandCommV2.Status == null";
//        return "MedWand Status = " + medWandCommV2.Status.name();
        return "";
        // TODO replace where this function is being called to use MedWandSession
    }

    public static MWSettings getMWSettings(){
        Context context = MedWandApplication.getInstance();
        String settings = getPreferenceValue(context, Constants.MW_SETTINGS_VALUE, String.class);

        if(settings == null || settings.isEmpty())
            return new MWSettings();

        MWSettings overrideSettingsToDisableEcg = new Gson().fromJson(settings, MWSettings.class);
        overrideSettingsToDisableEcg.removeFavoriteSensor("ecg");
        return overrideSettingsToDisableEcg;
    }

    public static void setMWSettings(MWSettings mwSettings){
        savePreferenceValue(MedWandApplication.getInstance(), Constants.MW_SETTINGS_VALUE, new Gson().toJson(mwSettings));
    }

    public static void initUtilityManagerValuesFromCache() {
        examType = getExamTypeCache();
    }

    public static void setPatientRecordCache(PatientRecord patientRecord) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PATIENT_RECORD_CACHE, new Gson().toJson(patientRecord));
    }

    public static void setExamRoomCheckInResponseCache(ExamRoomCheckInResponse examRoomCheckInResponse) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_CHECK_IN_RESPONSE_CACHE, new Gson().toJson(examRoomCheckInResponse));
    }

    public static void setExamRoomPatientEntryResponseCache(ExamRoomPatientEntryResponse examRoomPatientEntryResponse) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_PATIENT_ENTRY_RESPONSE_CACHE, new Gson().toJson(examRoomPatientEntryResponse));
    }

    public static void setExamTypeCache() {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_TYPE_CACHE, new Gson().toJson(examType));
    }

    public static void setPccFacilityIdCache(String facilityId) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PCC_FACILITY_ID_CACHE, facilityId);
    }

    public static void setPccPatientResponseCache(PccPatientResponse pccPatientResponse) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PCC_PATIENT_RESPONSE_CACHE, new Gson().toJson(pccPatientResponse));
    }

    public static void setOfflineExamInfoCache(OfflineExamInfo offlineExamInfo) {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.OFFLINE_EXAM_INFO_CACHE, new Gson().toJson(offlineExamInfo));
    }

    public static PatientRecord getPatientRecordCache() {
        String patientRecordJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.PATIENT_RECORD_CACHE, String.class);
        if (patientRecordJson == null || patientRecordJson.isEmpty()) return null;
        else return new Gson().fromJson(patientRecordJson, PatientRecord.class);
    }

    public static ExamRoomCheckInResponse getExamRoomCheckInResponseCache() {
        String examRoomCheckInResponseJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_CHECK_IN_RESPONSE_CACHE, String.class);
        if (examRoomCheckInResponseJson == null || examRoomCheckInResponseJson.isEmpty()) return null;
        else return new Gson().fromJson(examRoomCheckInResponseJson, ExamRoomCheckInResponse.class);
    }

    public static ExamRoomPatientEntryResponse getExamRoomPatientEntryResponseCache() {
        String patientEntryResponseJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_PATIENT_ENTRY_RESPONSE_CACHE, String.class);
        if (patientEntryResponseJson == null || patientEntryResponseJson.isEmpty()) return null;
        else return new Gson().fromJson(patientEntryResponseJson, ExamRoomPatientEntryResponse.class);
    }

    public static ExamType getExamTypeCache() {
        String examTypeJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_TYPE_CACHE, String.class);
        if (examTypeJson == null || examTypeJson.isEmpty()) return null;
        else return new Gson().fromJson(examTypeJson, ExamType.class);
    }

    public static String getPccFacilityIdCache() {
        String facilityId = getPreferenceValue(MedWandApplication.getInstance(), Constants.PCC_FACILITY_ID_CACHE, String.class);
        if (facilityId == null || facilityId.isEmpty()) return null;
        else return facilityId;
    }

    public static PccPatientResponse getPccPatientResponseCache() {
        String pccPatientResponseJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.PCC_PATIENT_RESPONSE_CACHE, String.class);
        if (pccPatientResponseJson == null || pccPatientResponseJson.isEmpty()) return null;
        else return new Gson().fromJson(pccPatientResponseJson, PccPatientResponse.class);
    }

    public static OfflineExamInfo getOfflineExamInfoCache() {
        String offlineExamInfoJson = getPreferenceValue(MedWandApplication.getInstance(), Constants.OFFLINE_EXAM_INFO_CACHE, String.class);
        if (offlineExamInfoJson == null || offlineExamInfoJson.isEmpty()) return null;
        else return new Gson().fromJson(offlineExamInfoJson, OfflineExamInfo.class);
    }

    public static void clearExamRecoveryCache() {
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PATIENT_RECORD_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_CHECK_IN_RESPONSE_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_ROOM_PATIENT_ENTRY_RESPONSE_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.EXAM_TYPE_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PCC_FACILITY_ID_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.PCC_PATIENT_RESPONSE_CACHE, "");
        savePreferenceValue(MedWandApplication.getInstance(), Constants.OFFLINE_EXAM_INFO_CACHE, "");
    }

//    public static boolean isExamRecovery(Activity activity) {
////        if (activity == null) return false;
////        return getPatientRecordCache() != null && getExamRoomPatientEntryResponseCache() != null;
//    }

    public static double convertToCelsius(double fahrenheit){
        return (( 5 *(fahrenheit - 32.00)) / 9.00);
    }

    public static boolean hasCameraPermissions(Activity activity){
        return (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED);
    }

    public static boolean hasAudioPermissions(Activity activity){
        return (ContextCompat.checkSelfPermission(activity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
    }

    public static boolean hasStoragePermissions(Activity activity){
        return ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }
    public static boolean hasRemoteExamPermissions(Activity activity){
        return hasCameraPermissions(activity) && hasAudioPermissions(activity);
    }

    public static boolean checkRemoteExamPermission(Fragment fragment){
        if(!UtilityManager.hasRemoteExamPermissions(fragment.getActivity())){
            fragment.requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO}, Constants.REQUEST_REMOTE_EXAM_PERMISSION);
            return false;
        }

        return true;
    }

    public static boolean hasCameraPermissionsForMedWand(Activity activity){
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P){
            return hasCameraPermissions(activity);
        }

        return true;
    }

    public static boolean checkAudioPermission(Fragment fragment){
        if(!UtilityManager.hasAudioPermissions(fragment.getActivity())){
            fragment.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, Constants.REQUEST_AUDIO_PERMISSION);
            return false;
        }

        return true;
    }

    public static boolean checkStoragePermission(Fragment fragment){
        return true;
        // hasStoragePermissions() always returns false
//        if(!UtilityManager.hasStoragePermissions(fragment.getActivity())){
//            fragment.requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, Constants.REQUEST_STORAGE_PERMISSION);
//            return false;
//        }
//
//        return true;
    }

    public static String[] getBlePermissionListForApiLevel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            return new String[] { Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT };
        else return new String[] { Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION };
    }

    public static boolean hasPermissions(Activity activity, String[] permissions) {

        for (int i = 0; i < permissions.length; i++) {
            if (activity.checkSelfPermission(permissions[i]) != PackageManager.PERMISSION_GRANTED)
                return false;
        }

        return true;
    }

    public static boolean hasBlePermissions(Activity activity){
        return false;
//        return hasPermissions(activity, iHealthBleHelper.blePermissions());
    }

    public static boolean allPermissionGranted(int[] grantResults) {

        for (int i = 0; i < grantResults.length; i++) {
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    public static int[] getResolution(Context context){
        String value = getPreferenceValue(context, Constants.CAMERA_RESOLUTION, String.class);

        if(value == null)
            return null;

        String[] array = value.split(" x ");

        return new int[]{Integer.parseInt(array[0]), Integer.parseInt(array[1])};
    }

    public static void saveResolution(Context context, String resolution){
        savePreferenceValue(context, Constants.CAMERA_RESOLUTION, resolution);
    }

    public static void animateVertically(View view, float fromY){
        float currentY = view.getY();
        view.animate().y(fromY).setDuration(0).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                view.setVisibility(View.VISIBLE);
                view.animate().y(currentY).setDuration(500).setListener(null);
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }

    public static void animateHorizontally(View view, float fromX){
        float currentX = view.getX();
        view.animate().x(fromX).setDuration(0).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                view.setVisibility(View.VISIBLE);
                view.animate().x(currentX).setDuration(500);
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }

    public static void animateHorizontallyElastic(View view, float fromX){
        float currentX = view.getX();
        view.animate().x(fromX).setDuration(0).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                view.setVisibility(View.VISIBLE);
//                view.animate().x(currentX).setDuration(500);

                view.animate().x(currentX - 100).setDuration(500).setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animator) {

                    }

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        view.setVisibility(View.VISIBLE);
                        view.animate().x(currentX).setDuration(400).setListener(null);
                    }

                    @Override
                    public void onAnimationCancel(Animator animator) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animator) {

                    }
                });
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }

    public static void animateScalePop(View view) {

        float currentY = view.getY();
        view.animate().scaleX(0).scaleY(0).setDuration(0).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                view.setVisibility(View.VISIBLE);
                view.animate().scaleX(1.00f).scaleY(1.00f).setDuration(300).setListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animator) {

                    }

                    @Override
                    public void onAnimationEnd(Animator animator) {
                        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300);
                    }

                    @Override
                    public void onAnimationCancel(Animator animator) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animator) {

                    }
                });
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }

    public static void showAlert(Context context, String title, String message, String buttonPositive, DialogInterface.OnClickListener onClickListener) {
        if (context == null)
            return;

        try {
            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
            alertDialog.setTitle(title);
            alertDialog.setMessage(message);
            alertDialog.setCanceledOnTouchOutside(false);

            alertDialog.setButton(AlertDialog.BUTTON_NEGATIVE, context.getString(R.string.cancel), new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });

            alertDialog.setButton(AlertDialog.BUTTON_POSITIVE, buttonPositive, onClickListener);

            alertDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showAlert(Context context, String title, String message, String buttonPositive, DialogInterface.OnClickListener onClickListener, String buttonNegative, DialogInterface.OnClickListener onClickListenerNegative) {
        if (context == null)
            return;

        try {
            AlertDialog alertDialog = new AlertDialog.Builder(context).create();
            alertDialog.setTitle(title);
            alertDialog.setMessage(message);
            alertDialog.setCanceledOnTouchOutside(false);

            if(buttonNegative == null)
                buttonNegative = context.getString(R.string.cancel);

            if(onClickListenerNegative == null)
                onClickListenerNegative = new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                };

            alertDialog.setButton(AlertDialog.BUTTON_NEGATIVE, buttonNegative, onClickListenerNegative);

            alertDialog.setButton(AlertDialog.BUTTON_POSITIVE, buttonPositive, onClickListener);

            alertDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public static Bitmap getBitmap(byte[] mFrame){
//        int mFrameWidth = UVCCamera.DEFAULT_PREVIEW_WIDTH;
//        int mFrameHeight = UVCCamera.DEFAULT_PREVIEW_HEIGHT;
//
//        if (mFrame != null) {
//            YuvImage yuv = new YuvImage(mFrame, ImageFormat.NV21, mFrameWidth, mFrameHeight, null);
//            ByteArrayOutputStream os = new ByteArrayOutputStream(mFrame.length);
//            boolean result = yuv.compressToJpeg(new Rect(0, 0, mFrameWidth, mFrameHeight), 100, os);
//            if(result) {
//                byte[] bytes = os.toByteArray();
//                return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
//            }
//        }
//
//        return null;
//    }

    public static void showSnackbar(Activity activity, View view, String text, @MWSnackbar.MWSnackbarType int type){
        if(view == null || view.getParent() == null || activity == null) return;

        try {

            Snackbar snackbar = Snackbar.make(view, text, Snackbar.LENGTH_LONG);

            LayoutSnackbarBinding layoutSnackbarBinding = LayoutSnackbarBinding.inflate(activity.getLayoutInflater(), null, false);

            switch (type) {
                case MWSnackbar.NOTIFICATION:
                    layoutSnackbarBinding.imageViewBackgroundCircle.setVisibility(View.INVISIBLE);
                    layoutSnackbarBinding.imageViewIcon.setVisibility(View.INVISIBLE);
                    layoutSnackbarBinding.imageViewGeneralIcon.setVisibility(View.VISIBLE);
                    break;
                case MWSnackbar.MEDWAND_CONNECTED:
                    layoutSnackbarBinding.imageViewBackgroundCircle.setVisibility(View.VISIBLE);
                    layoutSnackbarBinding.imageViewIcon.setVisibility(View.VISIBLE);
                    layoutSnackbarBinding.imageViewGeneralIcon.setVisibility(View.INVISIBLE);
                    break;
                case MWSnackbar.ERROR:
                    layoutSnackbarBinding.imageViewBackgroundCircle.setVisibility(View.INVISIBLE);
                    layoutSnackbarBinding.imageViewIcon.setVisibility(View.INVISIBLE);
                    layoutSnackbarBinding.imageViewGeneralIcon.setVisibility(View.VISIBLE);
                    break;
            }

            int margin = (int) activity.getResources().getDimension(R.dimen.snackbarMargin);

            layoutSnackbarBinding.textViewMessage.setText(text);

            Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
            snackbarLayout.setBackgroundColor(activity.getColor(android.R.color.transparent));
            FrameLayout.LayoutParams parentParams = (FrameLayout.LayoutParams) snackbarLayout.getLayoutParams();
            parentParams.setMargins(margin, margin, margin, margin);
            snackbarLayout.setPadding(0, 0, 0, 0);
            snackbarLayout.removeAllViews();
            snackbarLayout.setLayoutParams(parentParams);

            snackbarLayout.addView(layoutSnackbarBinding.getRoot());

            snackbar.show();

        }catch (Exception ex){}
    }

    public static boolean displayedTemperatureTutorial(Context context){
        Boolean temperatureTutorial = getPreferenceValue(context, Constants.TEMPERATURE_TUTORIAL, Boolean.class);
        return temperatureTutorial.booleanValue();
    }

    public static void updateTemperatureTutorial(Context context){
        savePreferenceValue(context, Constants.TEMPERATURE_TUTORIAL, new Boolean(true));
    }

    public static boolean displayedSpo2Tutorial(Context context){
        Boolean value = getPreferenceValue(context, Constants.SPO2_TUTORIAL, Boolean.class);
        return value.booleanValue();
    }

    public static void updateSpo2Tutorial(Context context){
        savePreferenceValue(context, Constants.SPO2_TUTORIAL, new Boolean(true));
    }

    public static boolean displayedStethoscopeTutorial(Context context){
        Boolean value = getPreferenceValue(context, Constants.STETHOSCOPE_TUTORIAL, Boolean.class);
        return value.booleanValue();
    }

    public static void updateStethoscopeTutorial(Context context){
        savePreferenceValue(context, Constants.STETHOSCOPE_TUTORIAL, new Boolean(true));
    }

    public static boolean displayedCameraTutorial(Context context){
        Boolean temperatureTutorial = getPreferenceValue(context, Constants.CAMERA_TUTORIAL, Boolean.class);
        return temperatureTutorial.booleanValue();
    }

    public static void updateCameraTutorial(Context context){
        savePreferenceValue(context, Constants.CAMERA_TUTORIAL, new Boolean(true));
    }

    public static String formatAudioTime(long milliseconds) {
        String finalTimerString = "";
        String secondsString = "";

        // Convert total duration into time
        int hours = (int) (milliseconds / (1000 * 60 * 60));
        int minutes = (int) (milliseconds % (1000 * 60 * 60)) / (1000 * 60);
        int seconds = (int) ((milliseconds % (1000 * 60 * 60)) % (1000 * 60) / 1000);

        return String.format("%02d", minutes) + ":" + String.format("%02d", seconds);
    }

    public static String formatDate(Date date){
        SimpleDateFormat format = new SimpleDateFormat("MMM dd, yyyy, hh:mm a"); //July 30, 2020, 8:15am
        return format.format(date);
    }

    // Used in LiveSwitch command - always use en-US
    public static String formatDateTimeStamp(Date date){
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a", Locale.US);
        return format.format(date);
    }

    // Used in BeginSaveExamRequest and MWLog - always use en-US
    public static String formatDateTimeStampUTC(Date date){//2021-12-18T16:23:35.271Z
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date);
    }

    public static String formatDateTimeStampUtcForResultsJson(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(date) + "UTC";
    }

    public static String formatDateSdkTest(Date date){//[08:16:38.915]
        SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss.SSS");
        return "[" + format.format(date) + "]";
    }

    public static String formatDateDash(Date date){
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd@hh.mm.ss"); //2020/12/21
        return format.format(date);
    }
    public static String formatDateUnder(Date date){
        SimpleDateFormat format = new SimpleDateFormat("yyyy_MM_dd@hh.mm.ss"); //2020/12/21
        return format.format(date);
    }

    // Used for log filename - always use en-US
    public static String formatDateForCacheFileName(Date date){
        SimpleDateFormat format = new SimpleDateFormat("yyyy_MM_dd", Locale.US);
        return format.format(date);
    }

    public static String formatDateAppointment(Date date){
        SimpleDateFormat format = new SimpleDateFormat("MMMM dd, yyyy, hh:mm a", Locale.US); //July 30, 2020, 8:15am
        format.setTimeZone(TimeZone.getDefault());
        return format.format(date);
    }

    public static Date formatStringToDate(String dateText){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");//2021-12-05T07:59:31Z
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            return formatter.parse(dateText);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void showKeyboard(Context context){
        InputMethodManager inputMethodManager = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
    }

    public static boolean isPortraitMode(Context context){
        return context.getResources().getBoolean(R.bool.isPortrait);
    }

    public static void openFolder(Context context, File path){
//        Intent intent = context.getPackageManager().getLaunchIntentForPackage("com.lonelycatgames.Xplore");
        Intent intent = context.getPackageManager().getLaunchIntentForPackage("com.sec.android.app.myfiles");
        if (intent != null) {
            // We found the activity now start the activity


                    Uri uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", path);
//        Intent fileIntent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, DocumentsContract.Document.MIME_TYPE_DIR);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.setData(uri);

//            Uri apkURI = FileProvider.getUriForFile(context,context.getApplicationContext().getPackageName() + ".provider", path);
//
//        MWLog.e("APK URI " + apkURI);
//            intent.setDataAndType(apkURI, DocumentsContract.Document.MIME_TYPE_DIR);
//            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);


//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } else {

            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            Uri apkURI = FileProvider.getUriForFile(context,context.getApplicationContext().getPackageName() + ".provider", path);

            install.setDataAndType(apkURI, DocumentsContract.Document.MIME_TYPE_DIR);
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(install);
        }





//        Intent install = new Intent(Intent.ACTION_VIEW);
//        install.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
//
//        Uri apkURI = FileProvider.getUriForFile(context,context.getApplicationContext().getPackageName() + ".provider", path);
//
//        MWLog.e("APK URI " + apkURI);
//        install.setDataAndType(apkURI, DocumentsContract.Document.MIME_TYPE_DIR);
//        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//// End New Approach
//        context.startActivity(install);







//        Uri uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", path);
//        Intent fileIntent = new Intent(Intent.ACTION_VIEW);
//        fileIntent.setDataAndType(uri, DocumentsContract.Document.MIME_TYPE_DIR);
//        fileIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//        fileIntent.putExtra(Intent.EXTRA_STREAM, uri);
//
//        if (fileIntent.resolveActivity(context.getPackageManager()) != null) {
//            context.startActivity(fileIntent);
//        }
//        else
//            Toast.makeText(context, context.getString(R.string.no_file_explorer), Toast.LENGTH_LONG).show();



//        Intent intent = new Intent(Intent.ACTION_VIEW);
//        intent.setData(Uri.fromFile(path));
//        intent.putExtra("org.openintents.extra.ABSOLUTE_PATH", path.getAbsolutePath());
//        if (intent.resolveActivity(context.getPackageManager()) != null) {
//            context.startActivity(intent);
//        }
//        else
//            Toast.makeText(context, context.getString(R.string.no_file_explorer), Toast.LENGTH_LONG).show();

//        Intent newIntent = context.getPackageManager().getLaunchIntentForPackage("com.sec.android.app.myfiles");
//        Uri uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", path);
//        if (newIntent != null) {
//            newIntent.setData(uri);
//            newIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
//            context.startActivity(newIntent);
//        }

    }

    public static void showDeleteConfirmationDialog(Activity activity, View.OnClickListener onClickListener, String message){
        GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                activity,
                activity.getString(R.string.delete_capture),
                message,
                activity.getString(R.string.yes_delete),
                onClickListener,
                activity.getString(R.string.no),
                null
        );
        customAlertDialog.show();
    }

    public static void showVideoDialog(Activity activity, int videoType, View fragmentView){
        showVideoDialog(activity, videoType, new View.OnClickListener() {
            @Override
            public void onClick(View view1) {
            }
        }, fragmentView);
    }

    public static void showVideoDialog(Activity activity, @MWTutorial.MWTutorialType int tutorialType, View.OnClickListener onClickListener, View fragmentView){
        TutorialVideoDialog tutorialVideoDialog = new TutorialVideoDialog(activity, onClickListener, tutorialType, fragmentView);
        tutorialVideoDialog.show();
    }

    public static void copyFile(InputStream inputStream, OutputStream outputStream) {
        try {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            inputStream.close();
            inputStream = null;
            outputStream.flush();
            outputStream.close();
            outputStream = null;

        }
        catch (Exception ex) {}
    }

    public static String getEnvironmentName(){
        String environment = BuildConfig.FLAVOR.toString();
        environment = environment.substring(0, 1).toUpperCase() + environment.substring(1, environment.length()).toLowerCase();
        return environment;
    }

    public static short getShort(byte argB1, byte argB2) {
        return (short)(argB1 | argB2 << 8);
    }

    public static String encodeFileToBase64(File file) {
        try {
            byte[] fileContent = Files.readAllBytes(file.toPath());
            return Base64.getEncoder().encodeToString(fileContent);
        } catch (Exception e) {
            return "Error Encoding";
        }
    }

    public static String getMedWandApiURL(String endpoint){
        /*String host = Constants.MEDWAND_API_HOST_URL_PROD;
        if(medWandEnvironment == MedWandEnvironment.DEVELOPMENT){
            host = Constants.MEDWAND_API_HOST_URL_DEV;
        }
        else
        if(medWandEnvironment == MedWandEnvironment.SANDBOX){
            host = Constants.MEDWAND_API_HOST_URL_SANDBOX;
        }*/

        String host = MEDWAND_API_HOST;
        return host + endpoint;
    }
    public static String getExamSaveReadingEndpointUrl() { return MEDWAND_API_HOST + Constants.EXAM_SAVE_READING_URL; }

    public static String getImageAsBase64JPEG(String imagePath, int width, int height, boolean resize) {
        BitmapFactory.Options bmOptions = new BitmapFactory.Options();
        Bitmap bitmap = BitmapFactory.decodeFile(imagePath, bmOptions);
        if(resize)
            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream .toByteArray();

        String encoded = android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);

        return encoded;
    }

    public static String getImageAsBase64(String imagePath, int width, int height, boolean resize) {
        BitmapFactory.Options bmOptions = new BitmapFactory.Options();
        Bitmap bitmap = BitmapFactory.decodeFile(imagePath, bmOptions);
        if(resize)
            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream .toByteArray();

        String encoded = android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);

        return encoded;
    }

    public static String getImageAsBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream .toByteArray();

        String encoded = android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);

        return encoded;
    }

    public static void closeAppAndKillProcess(Activity activity){
        activity.finishAndRemoveTask();
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    public static boolean isLocationEnabled(Context context) {
        LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return manager != null && LocationManagerCompat.isLocationEnabled(manager);
    }

    public static void setExamType(String examTypeTxt) {
        switch (examTypeTxt){
            case "Remote":
                UtilityManager.examType = ExamType.REMOTE;
                break;
            case "OnSite":
                UtilityManager.examType = ExamType.ON_SITE;
                break;
            case "Patient":
                UtilityManager.examType = ExamType.PATIENT;
                break;
            default:
                UtilityManager.examType = ExamType.LOCAL;
        }
    }

    public static void setAppTarget(String appTargetTxt){
        switch (appTargetTxt){
            case "Invalid":
                UtilityManager.appTarget = AppTarget.Invalid;
                break;
            case "VirtualCareClient":
                UtilityManager.appTarget = AppTarget.VirtualCareClient;
                break;
            case "VirtualCareExamRoom":
                UtilityManager.appTarget = AppTarget.VirtualCareExamRoom;
                break;
            default:
                UtilityManager.appTarget = AppTarget.None;
        }

        if(UtilityManager.appTarget != AppTarget.VirtualCareClient) {
            currentActivity.runOnUiThread(()->{
                showDialogForAppTargetError();
            });
        }
    }

    public static void showDialogForAppTargetError(){
        String errorMessage = null;
        String examTypeTxt = examType.getName(examType);
        switch (UtilityManager.appTarget){
            case Invalid:
                errorMessage = currentActivity.getString(R.string.app_target_invalid, examTypeTxt);
                break;
            case VirtualCareExamRoom:
                errorMessage = currentActivity.getString(R.string.app_target_virtual_care_exam_room, examTypeTxt);
                break;
            default:
                errorMessage = currentActivity.getString(R.string.app_target_no_found);
        }

        GenericAlertDialog customAlertDialog = new GenericAlertDialog(
                currentActivity,
                currentActivity.getString(R.string.error),
                errorMessage,
                currentActivity.getString(R.string.ok),
                (v)-> UtilityManager.closeAppAndKillProcess(currentActivity),
                null,
                null
        );

        customAlertDialog.show();
        customAlertDialog.setOnDismissListener((v)->{
            UtilityManager.closeAppAndKillProcess(currentActivity);
        });
    }

    public static void updateTemperatureUnit(String unitName) {
        MWSettings settings = UtilityManager.getMWSettings();
        if(unitName.contains("Celsius")){
            settings.setCurrentReadingThermometerScaleIsCelsius(true);
        }else
        if(unitName.contains("Fahrenheit")){
            settings.setCurrentReadingThermometerScaleIsCelsius(false);
        }

        UtilityManager.setMWSettings(settings);
    }

    public static void updateWeightUnit(String unitName) {
        MWSettings settings = UtilityManager.getMWSettings();

        if(unitName.contains("Kilograms")){
            settings.setCurrentReadingWeightScaleIsKilograms(true);
        }else
        if(unitName.contains("Pounds")){
            settings.setCurrentReadingWeightScaleIsKilograms(false);
        }
        UtilityManager.setMWSettings(settings);
    }

    public static void updateLiveSwitchConnectionType(String connectionType) {
        MWSettings settings = UtilityManager.getMWSettings();

        settings.setLiveSwitchConnectionType(connectionType);
        UtilityManager.setMWSettings(settings);
    }

    public static File saveImageAsJpeg(File imageFile){
        try {
            String fullPath = imageFile.getAbsolutePath();
            File outputFile = new File(fullPath.replaceAll(".png", ".jpeg"));
            Bitmap bitmap = BitmapFactory.decodeFile(fullPath);
            FileOutputStream out = new FileOutputStream(outputFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out); //100-best quality
            out.close();
            return outputFile;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * If the decimal part is zero then we will remove it, exammple: 5.0 = 5 and 5.1 = 5.1 because is not zero
     * @return
     */
    public static String formatDecimalNumber(double number){
        if(number % ((int)number) == 0){
            return String.format(Locale.US, "%.0f", number);
        }else{
            return String.format(Locale.US, "%.1f", number);
        }
    }

    public static void updateVolumeControlPreferene(Activity activity) {
        if(examType != ExamType.REMOTE || UtilityManager.getMWSettings().isHardwareButtonSetStethoscope())
            activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
        else
            activity.setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
    }

    public static double precisionRound(double number, int precision) {
        if (precision < 0)
        {
            double factor = Math.pow(10, precision);
            return Math.round(number * factor) / factor;
        }
        else {
            Double toBeTruncated = new Double(number);

            Double truncatedDouble = new BigDecimal(toBeTruncated).setScale(precision, BigDecimal.ROUND_HALF_UP).doubleValue();

            return truncatedDouble.doubleValue();
        }
    }

    public static boolean isHpTablet() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        return manufacturer.contains("HP");
    }

    public static boolean isMedWandDevicePluggedIn(Context context){
        UsbManager usbManager = (UsbManager)context.getSystemService(Context.USB_SERVICE);
        HashMap<String, UsbDevice> deviceList = usbManager.getDeviceList();
        if(deviceList == null || deviceList.size() == 0)
            return false;

        for (final UsbDevice device: deviceList.values() ) {
            if(device.getProductId() == 60) { //Constants.MED_WAND_PRODUCT_SENSORS
                return true;
            }
        }

        return false;
    }

    public static boolean shouldWeRequestPlugInMedWandDevice() {
        long firmwareUpdateLastUpdateCheck = getPreferenceValue(currentActivity, Constants.FW_LAST_UPDATE_CHECK, Long.class); //time in seconds

        long currentTime = System.currentTimeMillis()/1000;
//        long ninetyDays = 90*24*60*60; //ninety days in seconds
        long thirtyDays = 30*24*60*60; //ninety days in seconds

        return currentTime - firmwareUpdateLastUpdateCheck >= thirtyDays;
    }

    public static void updateFWLastUpdateCheck(){
        long currentTime = System.currentTimeMillis()/1000;
        savePreferenceValue(currentActivity, Constants.FW_LAST_UPDATE_CHECK, new Long(currentTime));
    }

    public static String getFirmwareFilePath(){
        File destinationFolder = currentActivity.getCacheDir();
        String filePath = destinationFolder + "/MedWandLatestFirmware.med";
//        String filePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + "/MWExamReport"+ "/MedWandLatestFirmware.med";
        return filePath;
    }

    public static boolean firmwareUpdateFileExist(){
        File file = new File(getFirmwareFilePath());
        return file.exists();
    }

    public static String saveFirmwareBase64ToFile(String base64Data){
//        File destinationFolder = currentActivity.getCacheDir();
//        destinationFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        FileOutputStream fileOutputStream = null;
        String filePath = getFirmwareFilePath();//destinationFolder + "/" + filename; // destinationFolder + "/MWExamReport"+ "/" + filename;
        try {
            if (base64Data != null) {
                fileOutputStream = new FileOutputStream(filePath);//currentActivity.openFileOutput(filePath, Context.MODE_PRIVATE);
                byte[] decodedString = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT);
                fileOutputStream.write(decodedString);
                fileOutputStream.flush();
                fileOutputStream.close();

                return filePath;
            }
        } catch (Exception e) {
        } finally {
            if (fileOutputStream != null) {
                fileOutputStream = null;
            }
        }

        return null;
    }

    public static void deleteFile(String path){
        if(path == null || path.isEmpty()) return;

        File file = new File(path);
        if (file.exists()) {
            file.delete();
        }
    }

    public static String[] getSecretAndKey(){
        switch (UtilityManager.medWandEnvironment){
            case DEVELOPMENT:
                return new String[]{"19b61751-1521-44c5-8b79-e2590571e353", "3vS9PllTAKKic7DyEOs8MbPuppI7Bh9hUG1KoPXMCoEDj0OdGNE4hnjRTex5de7i"};
            case SANDBOX:
                return new String[]{"5d85da2e-63c3-4e47-8d89-aad691b57956", "ejnV3sMGiX7RxTNCMoxb7c8IF8wbO12F7KwNORR4MfGcGoiaL1FJihD2w2YLxwgq"};
            case PRODUCTION:
                return new String[]{"46482cd0-3fb1-427b-943d-32dbc9eff3fd", "iEoO84B4olIVAVFXZIwFjOzcltosCto1UdDjyZCAhnpwexjsjbZLeOXnosdnz2Lo"};
        }

        return null;
    }

//    public static boolean isBatteryRemainingEnough(Activity activity) {
//        IntentFilter intentFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
//        Intent batteryStatus = activity.registerReceiver(null, intentFilter);
//
////        int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
//        int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
//        int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
//
//        float batteryPct = level * 100 / (float) scale;
//
//        MWLog.e("Device battery percent: " + batteryPct);
//
//        return batteryPct >= 10;
//    }

    public static Bitmap createThumbnailFromPDFUriV1(Uri uri, Activity activity) throws FileNotFoundException {
        Bitmap bitmap = null;
        try {
            ParcelFileDescriptor parcelFileDescriptor = activity.getContentResolver().openFileDescriptor(uri, "r");
            if (parcelFileDescriptor != null) {
                PdfRenderer pdfRenderer = new PdfRenderer(parcelFileDescriptor);
                PdfRenderer.Page page = pdfRenderer.openPage(0);
                bitmap = Bitmap.createBitmap(page.getWidth() * 3, page.getHeight() * 3, Bitmap.Config.ARGB_8888);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                pdfRenderer.close();
            }
        } catch (IOException e) {}

        return bitmap;
    }

    public static Bitmap createImageFromPDFUri(Uri uri, Activity activity, boolean isThumbnail) throws FileNotFoundException {
        Bitmap bitmap = null;
        try {
            ParcelFileDescriptor parcelFileDescriptor = activity.getContentResolver().openFileDescriptor(uri, "r");
            if (parcelFileDescriptor != null) {
                PdfRenderer pdfRenderer = new PdfRenderer(parcelFileDescriptor);
                PdfRenderer.Page page = pdfRenderer.openPage(0);

                if(isThumbnail){
                    bitmap = Bitmap.createBitmap(page.getWidth() / 2, page.getHeight() / 2, Bitmap.Config.ARGB_8888);
                }else
                    bitmap = Bitmap.createBitmap(page.getWidth() * 4, page.getHeight() * 4, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                canvas.drawColor(Color.WHITE);

                // Draw the PDF page onto the new bitmap
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

                page.close();
                pdfRenderer.close();
            }
        } catch (IOException e) {}

        return bitmap;
    }

    public static String getStringFromBitmap(Bitmap bitmap) {
        final int COMPRESSION_QUALITY = 100;
        String encodedImage;
        ByteArrayOutputStream byteArrayBitmapStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, COMPRESSION_QUALITY, byteArrayBitmapStream);
        byte[] b = byteArrayBitmapStream.toByteArray();
        encodedImage = android.util.Base64.encodeToString(b, android.util.Base64.DEFAULT);
        return encodedImage;
    }

    public static Bitmap getBitmapFromString(String string) {
        byte[] decodedString = android.util.Base64.decode(string, android.util.Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        return decodedByte;
    }

    public static boolean isQtMedicalAppAvailable(Context context) {
        PackageManager packageManager = context.getPackageManager();
        Intent intent = new Intent(Constants.ACTION_QTM_RECORD_ECG);
        List<ResolveInfo> resolveInfoList = packageManager.queryIntentActivities(intent, 0);
        return !resolveInfoList.isEmpty() && examType != ExamType.OFFLINE;
    }

    public static boolean isQtMedicalAppRunningV2(Context context) {
        String packageName = "com.qtmedical.qtecg";
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            // Get the list of running tasks
            List<ActivityManager.RunningTaskInfo> runningTasks = activityManager.getRunningTasks(1);

            if (runningTasks != null && !runningTasks.isEmpty()) {
                ActivityManager.RunningTaskInfo taskInfo = runningTasks.get(0);
                ComponentName componentName = taskInfo.topActivity;
                // Check if the topmost activity belongs to the specified package
                return componentName.getPackageName().contains(packageName);
            }
        }
        return false;
    }

//    public static boolean isInternetAvailable(Context context) {
//        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
//        Network activeNetwork = connectivityManager.getActiveNetwork();
//        if (activeNetwork == null) return false;
//        NetworkCapabilities networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
//        if (networkCapabilities == null) return false;
//        return networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
//                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
//                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
//    }

    public static int getDifferenceMinutes(Date date1, Date date2) {
        if (date1 == null || date2 == null) return 0;
        long difference = date2.getTime() - date1.getTime();
        return (int)TimeUnit.MILLISECONDS.toMinutes(difference);
    }

    public static String inputStreamToString(InputStream inputStream) {
        try {
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes, 0, bytes.length);
            String json = new String(bytes);
            return json;
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean isParsableAsDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
