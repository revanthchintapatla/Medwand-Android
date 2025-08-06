package com.medwand.clientapp.model;

import android.graphics.Bitmap;

/**
 * Created by Yadrian Serrano Garcia on 5/26/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class QtMedicalData {
    public String pdfPath;
    public String base64;
    public String recorderSN;

    public QtMedicalData(String pdfPath, String base64, String recorderSN) {
        this.pdfPath = pdfPath;
        this.base64 = base64;
        this.recorderSN = recorderSN;
    }
}
