package com.medwand.clientapp.utility;

import androidx.annotation.NonNull;

import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.data.MedWandViewModel;

public class MWUncaughtExceptionHandler implements Thread.UncaughtExceptionHandler{

    private MedWandViewModel medWandViewModel;
    private Thread.UncaughtExceptionHandler defaultUEH;

    public MWUncaughtExceptionHandler(MedWandViewModel medWandViewModel){
        this.medWandViewModel = medWandViewModel;
        this.defaultUEH = Thread.getDefaultUncaughtExceptionHandler();
    }

    @Override
    public void uncaughtException(@NonNull Thread t, @NonNull Throwable e) {
        medWandViewModel.getMWLogInstance().fatal(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(e), "");
        medWandViewModel.getMWLogInstance().flushAndExport();
        defaultUEH.uncaughtException(t,e);
    }
}
