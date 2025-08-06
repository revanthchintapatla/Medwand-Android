package com.medwand.clientapp.network.controller;

import com.medwand.clientapp.network.IMedWandAPI;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandAuthenticator implements Authenticator {

    private IMedWandAPI medWandAPI;

    public MedWandAuthenticator(IMedWandAPI medWandAPI) {
        this.medWandAPI = medWandAPI;
    }

    @Nullable
    @Override
    public Request authenticate(@Nullable Route route, @NotNull Response response) throws IOException {

        String authorization = "";

        return response.request().newBuilder().header("Authorization", authorization).build();
    }

}
