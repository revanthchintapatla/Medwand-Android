package com.medwand.clientapp.utility;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Yadrian Serrano Garcia on 8/15/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MWSnackbar {
    public static final int NOTIFICATION = 1;
    public static final int MEDWAND_CONNECTED = 2;
    public static final int ERROR = 3;

    @IntDef({
            MWSnackbar.NOTIFICATION,
            MWSnackbar.MEDWAND_CONNECTED,
            MWSnackbar.ERROR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MWSnackbarType{}
}
