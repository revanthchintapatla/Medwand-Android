package com.medwand.clientapp.model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 9/16/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class DataConverter implements Serializable {

    public String fromStringList(List<String> list){
        if (list == null) return null;

        Gson gson = new Gson();
        Type type = new TypeToken<List<String>>(){}.getType();
        String json = gson.toJson(list, type);

        return json;
    }

    public List<String> toStringList(String stringText){
        if (stringText == null) return null;

        Gson gson = new Gson();
        Type type = new TypeToken<List<String>>(){}.getType();

        List<String> list = gson.fromJson(stringText, type);
        return list;
    }

    public String fromListFloatList(List<List<Float>> list){
        if (list == null) return null;

        Gson gson = new Gson();
        Type type = new TypeToken<List<List<Float>>>(){}.getType();
        String json = gson.toJson(list, type);

        return json;
    }

    public List<List<Float>> toListFloatList(String stringText){
        if (stringText == null) return null;

        Gson gson = new Gson();
        Type type = new TypeToken<List<List<Float>>>(){}.getType();

        List<List<Float>> stethoscopeRecords = gson.fromJson(stringText, type);
        return stethoscopeRecords;
    }

    public static Date toDate(Long dateLong){
        return dateLong == null ? null: new Date(dateLong);
    }

    public static Long fromDate(Date date){
        return date == null ? null : date.getTime();
    }

}
