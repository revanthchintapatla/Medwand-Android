package com.medwand.clientapp.utility;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Yadrian Serrano Garcia on 9/9/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CameraMode {
    public static final int FULL_4K = 0;
    public static final int FULL_2K = 1;
    public static final int FULL_1080 = 2;
    public static final int FULL_720 = 3;
    public static final int DERMATOSCOPE = 4;
    public static final int OTOSCOPE = 5;
    public static final int OTOSCOPE_PRO = 6;
    public static final int NONE = 7;

    @IntDef({
            CameraMode.FULL_4K,
            CameraMode.FULL_2K,
            CameraMode.FULL_1080,
            CameraMode.FULL_720,
            CameraMode.DERMATOSCOPE,
            CameraMode.OTOSCOPE,
            CameraMode.OTOSCOPE_PRO,
            CameraMode.NONE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface CameraModeType{}

    public static int[] getResolution(@CameraMode.CameraModeType int cameraMode){
        switch (cameraMode){
            //ase CameraMode.FULL_4K: return new int[]{3264, 2448};
            //case CameraMode.FULL_2K: return new int[]{2592, 1944};
            //case CameraMode.FULL_1080: return new int[]{1920, 1080};
            //case CameraMode.FULL_720: return new int[]{1280, 720};
            case CameraMode.DERMATOSCOPE: return new int[]{1600, 1200};//{3200, 2400};//{1600, 1200};
            case CameraMode.OTOSCOPE: return new int[]{600, 600};
            case CameraMode.OTOSCOPE_PRO: return new int[]{1200, 1200};
            case CameraMode.NONE: return new int[]{0, 0};
        }

        return null;
    }

    public static double getTargetScale(@CameraMode.CameraModeType int cameraMode){

        double targetScale = 0;
        switch (cameraMode) {
            case CameraMode.FULL_4K:
                targetScale = 0.5542725173210162;
                break;
            case CameraMode.FULL_2K:
                targetScale = 0.5542725173210162;
                break;
            case CameraMode.FULL_1080:
                targetScale = 1.0;
                break;
            case CameraMode.FULL_720:
                targetScale = 1.0;
                break;
            case CameraMode.DERMATOSCOPE:
                targetScale = 1.0;
                break;
            case CameraMode.OTOSCOPE:
                targetScale = 1.0;
                break;
            case CameraMode.OTOSCOPE_PRO:
                targetScale = 1.0;
                break;
            case CameraMode.NONE:
                targetScale = 1.0;
                break;
            default:
                targetScale = 1.0;
                break;
        }

        return targetScale;
    }

    public static String getName(@CameraMode.CameraModeType int cameraMode){
        switch (cameraMode) {
            case CameraMode.FULL_4K:
                return "Full4K";
            case CameraMode.FULL_2K:
                return "Full2K";
            case CameraMode.FULL_1080:
                return "Full1080";
            case CameraMode.FULL_720:
                return "Full720";
            case CameraMode.DERMATOSCOPE:
                return "Dermatoscope";
            case CameraMode.OTOSCOPE:
                return "Otoscope";
            case CameraMode.OTOSCOPE_PRO:
                return "OtoscopePro";
            case CameraMode.NONE:
                return "None";
            default:
                break;
        }

        return "";
    }
}