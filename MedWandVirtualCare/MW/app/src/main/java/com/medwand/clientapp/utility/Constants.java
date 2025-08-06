package com.medwand.clientapp.utility;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class Constants {

    public static final String TAG = "MW_CLIENT_DEBUG";

    public static final int ID_TEMPERATURE = 1;
    public static final int ID_SPO2 = 2;
    // public static final int ID_ECG = 3;
    public static final int ID_IR_CAMERA = 4;
    public static final int ID_STETHOSCOPE = 5;
    public static final int ID_CAMERA = 6;
    public static final int ID_EXIT = 7;
    // public static final String ECG_SETTINGS_VALUE = "ECG_SETTINGS_VALUE";
    public static final String MW_SETTINGS_VALUE = "MW_SETTINGS_VALUE";

    //public static String INTENT_EXTRA_EXAM_RECOVERY = "INTENT_EXTRA_EXAM_RECOVERY";
    public static String INTENT_EXTRA_OFFLINE_MODE = "INTENT_EXTRA_OFFLINE_MODE";
    public static final String PATIENT_RECORD_CACHE = "PATIENT_RECORD_CACHE";
    public static final String EXAM_ROOM_CHECK_IN_RESPONSE_CACHE = "EXAM_ROOM_CHECK_IN_RESPONSE_CACHE";
    public static final String EXAM_ROOM_PATIENT_ENTRY_RESPONSE_CACHE = "EXAM_ROOM_PATIENT_ENTRY_RESPONSE_CACHE";
    public static final String EXAM_TYPE_CACHE = "EXAM_TYPE_CACHE";
    public static final String PCC_FACILITY_ID_CACHE = "PCC_FACILITY_ID_CACHE";
    public static final String PCC_PATIENT_RESPONSE_CACHE = "PCC_PATIENT_RESPONSE_CACHE";
    public static final String OFFLINE_EXAM_INFO_CACHE = "OFFLINE_EXAM_INFO_CACHE";


    public static final String ACTION_USB_CAMERA_PERMISSION = "com.medwand.clientapp.USB_CAMERA_PERMISSION";
    public static final int REQUEST_CODE_MW_CAMERA = 1;

    public static final int REQUEST_AUDIO_PERMISSION = 201;
    public static final int REQUEST_STORAGE_PERMISSION = 202;
    public static final int START_RECORDING = 203;
    public static final int START_LISTENING = 204;
    public static final int START_PLAYING = 205;
    public static final int REQUEST_CAMERA_PERMISSION = 206;
    public static final int REQUEST_REMOTE_EXAM_PERMISSION = 207;
    public static final String CAMERA_RESOLUTION = "CAMERA_RESOLUTION";

    public static final String PREFERENCE_FILE_NAME = "MedWandSharedPreferences";

    public static final String TEMPERATURE_TUTORIAL = "temperature_tutorial";
    public static final String SPO2_TUTORIAL = "spo2_tutorial";
    public static final String STETHOSCOPE_TUTORIAL = "stethoscope_tutorial";
    public static final String CAMERA_TUTORIAL = "camera_tutorial";

    public static final int SAMPLING_RATE = 44100; //48000; //44100; //44100
    public static final int AUDIO_SOURCE = MediaRecorder.AudioSource.MIC;
    public static final int CHANNEL_IN_CONFIG = AudioFormat.CHANNEL_IN_STEREO;
    public static final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    public static final int BUFFER_SIZE = AudioRecord.getMinBufferSize(SAMPLING_RATE, CHANNEL_IN_CONFIG, AUDIO_FORMAT);
    public static final short NUMBER_OF_CHANNELS = 2;
    public static final short BIT_PER_SAMPLE = 16;


    //PRODUCTION
//    public static final String WEB_SYNC_SERVER_URL = "https://websync.medwanddemo.com/websync.ashx";
//    public static final String ICE_SERVER_STUN = "stun:stun.medwanddemo.com:8743";
//    public static final String ICE_SERVER_TURN = "turn:turn.medwanddemo.com:8743";
//    public static final String ICE_SERVER_TURNS = "turns:turn.medwanddemo.com:9435";
//    public static final String ICE_SERVER_USERNAME = "7ubra6Ipra+LzOqL7?TID@iwR5S?iTH+";
//    public static final String ICE_SERVER_PASSWORD = "pro70at_b=oDr4NlT!?&i1r5d=tab*29@F*5lTu#$?rlSwodR4t9o6Ew--69p$aF";

//    //DEVELOPMENT
//    public static final String WEB_SYNC_SERVER_URL = "https://websync.medwand.dev/websync.ashx";
//    public static final String ICE_SERVER_STUN = "stun:stun.medwand.dev:8743";
//    public static final String ICE_SERVER_TURN = "turn:turn.medwand.dev:8743";
//    public static final String ICE_SERVER_TURNS = "turns:turns.medwand.dev:9435";
//    public static final String ICE_SERVER_USERNAME = "mfoxa6Ipra+LzOqL7?TID@iwR5S?iTH+";
//    public static final String ICE_SERVER_PASSWORD = "mfox0at_b=oDr4NlT!?&i1r5d=tab*29@F*5lTu#$?rlSwodR4t9o6Ew--69p$aF";
//
//    public static final String WEB_SYNC_SERVER_URL_DEV = "https://websync.medwand.dev/websync.ashx";
//    public static final String ICE_SERVER_STUN_DEV = "stun:stun.medwand.dev:8743";
//    public static final String ICE_SERVER_TURN_DEV = "turn:turn.medwand.dev:8743";
//    public static final String ICE_SERVER_TURNS_DEV = "turns:turns.medwand.dev:9435";
//    public static final String ICE_SERVER_USERNAME_DEV = "mfoxa6Ipra+LzOqL7?TID@iwR5S?iTH+";
//    public static final String ICE_SERVER_PASSWORD_DEV = "mfox0at_b=oDr4NlT!?&i1r5d=tab*29@F*5lTu#$?rlSwodR4t9o6Ew--69p$aF";

    public static final int[] CAMERA_MODE_FULL_4K = {3264, 2448};
    public static final int[] CAMERA_MODE_FULL_2K = {2592, 1944};
    public static final int[] CAMERA_MODE_FULL_1080 = {1920, 1080};
    public static final int[] CAMERA_MODE_FULL_720 = {1280, 720};
    public static final int[] CAMERA_MODE_OTOSCOPE = {600, 600};

    public static final int PERMISSION_REQUESTED_BLUETOOTH = 1201;
    public static final int REQUEST_START_SCANNING = 1202;
    public static final int REQUEST_ENABLE_BLUETOOTH = 1203;
    public static final int BLE_SCAN_PERIOD = 1800000; //30 minutes

    public static final String MEDWAND_API_EXT_DEV = ".dev";
    public static final String MEDWAND_API_EXT_SANDBOX = ".cloud";
    public static final String MEDWAND_API_EXT_PROD = ".com";
    public static final String MEDWAND_API_BASE = "https://api.medwand";
    public static final String EXAM_LOOK_UP_URL = "/medwand/exam/room/lookup";
    public static final String EXAM_CHECK_IN_URL = "/medwand/exam/room/checkin";
    public static final String EXAM_PATIENT_IN_URL = "/medwand/exam/room/patient/entry";
    public static final String EXAM_DOCTOR_IN_URL = "/medwand/exam/room/doctor/entry";
    public static final String EXAM_PATIENT_ENTERED_URL = "/medwand/exam/room/patient/entered";
    public static final String EXAM_DOCTOR_ENTERED_URL = "/medwand/exam/room/doctor/entered";
    public static final String EXAM_SAVE_BEGIN_URL = "/medwand/exam/save/begin";
    public static final String EXAM_SAVE_READING_URL = "/medwand/exam/save/reading";
    public static final String EXAM_SAVE_MEDIA_URL = "/medwand/exam/save/media/add";
    public static final String EXAM_COMMIT_DATA_URL = "/medwand/exam/save/commit";

    public static final String PCC_GET_TOKEN_URL = "/medwand/implementation/Pcc/auth/token";
    public static final String DECRYPT_SESSION_URL = "/medwand/libertaspervigilans/decrypt";
    public static final String GET_PCC_FACILITIES_URL = "/medwand/implementation/Pcc/facilitylist";
    public static final String GET_PCC_PATIENTS_URL = "/medwand/implementation/Pcc/patientlist";
    public static final String GET_PCC_CREATE_APPOINTMENT_URL = "/medwand/implementation/Pcc/appointment/create";
    public static final String GET_PCC_INVITE_CODE_URL = "/medwand/implementation/Pcc/exam/invite";
    public static final String GET_PCC_READY_URL = "/medwand/implementation/Pcc/exam/ready";
    public static final String GET_PCC_LOGOUT_URL = "/medwand/implementation/Pcc/auth/logout";
    public static final String GET_MEDWAND_INVITE_CODE_URL = "/medwand/exam/room/exam/invite";
    public static final String COMMAND_INVITE_CANCEL = "/medwand/exam/room/exam/invite/cancel";
    public static final String GET_MEDWAND_READY_URL = "/medwand/exam/room/exam/ready";
    public static final String GET_MEDWAND_CURRENT_CLIENT_URL = "/medwand/device/client/current";
    public static final String GET_MEDWAND_FIRMWARE_CHECK_URL = "/medwand/device/firmware/check";
    public static final String GET_MEDWAND_DOWNLOAD_FIRMWARE_URL = "/medwand/device/firmware/fetch";
    public static final String GET_MEDWAND_COMPLETE_FIRMWARE_URL = "/medwand/device/firmware/complete";
    public static final String SINGLE_LOG_ENTRY_COMMAND_URL = "/medwand/log/single";
    public static final String MULTIPLE_LOG_ENTRY_COMMAND_URL = "/medwand/log/multiple";

    public static final long CONNECTION_TIMEOUT = 30*60; //10 minute

    public static final int MAX_FAV_SENSORS = 5;

    public static final int ACK_DELAY_TIME = 0;
    public static final String FW_LAST_UPDATE_CHECK = "FW_LAST_UPDATE_CHECK";

    //QT Medical constants
    public static final int REQUEST_QTM_ECG_RECORDING = 1025;
    public static final String ACTION_QTM_RECORD_ECG = "com.qtmedical.qtecg.delegate.RECORD_ECG";
    public static final String ACTION_QTM_RETURN_FILE = "com.qtmedical.qtecg.ACTION_RETURN_FILE";
    public static final String EXTRA_PATIENT_ID = "patientID";
    public static final String EXTRA_FILE_NAME = "shareFileName";
    public static final String EXTRA_RETURN_PDF_REPORT = "RETURN_PDF";
    public static final String EXTRA_RECORDER_SN = "recorderSN";

    // Stethoscope Filter
    public static final String STETHOSCOPE_FILTER_ABDOMINAL = "Abdominal";

    // Device Names
    public static final String MEDWAND_DEVICE_NAME = "MedWand Device";
    public static final String MANUAL_ENTRY_DEVICE_NAME = "Manual Entry";

    // Minimum Firmware Version when Offline
    public static final String CURRENT_FIRMWARE_VERSION = "2.1.0.2";

    // Unique for each prod branch
    public static final String OS_NAME = "Android";
    public static final String DI_KSA = "00860004311652";
    public static final String DI_INTERNAL_USE = "00860004311645";
    public static final String DI_CURRENT_RELEASE = "00860004311669";

    // Non-Translatable Model Names
    public static final String OMRON_BP7000 = "Omron BP7000";
    public static final String ACCU_CHEK_NAME = "Accu-Chek Guide / Instant";

    //Accu-Chek PIDs
    public static final int ACCU_CHEK_GUIDE_PID = 0x21D5;
    public static final int ACCU_CHEK_INSTANT_PID = 0x21D7;

    // Known Device Keys for Shared Preferences
    public static final String OMRON_BP7000_KNOWN_DEVICES_KEY = "BP7000_KNOWN_DEVICES";
    public static final String ALL_KNOWN_DEVICES_KEY = "ALL_KNOWN_DEVICES";
}
