package com.medwand.clientapp.liveswitch;

import com.medwand.clientapp.BuildConfig;

import fm.liveswitch.Guid;

/**
 * Created by Yadrian Serrano Garcia on 12/2/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class Config {
    public static final String applicationId = BuildConfig.APPLICATION_ID;
    public static final String channelId = "stream-channel";
    public static final String gatewayUrl = "https://cloud.liveswitch.io/";
    public static final String sharedSecret = "replace-with-your-shared-secret";
    public static final String deviceId = Guid.newGuid().toString().replaceAll("-", "");
    public static final String userId = Guid.newGuid().toString().replaceAll("-", "");
}
