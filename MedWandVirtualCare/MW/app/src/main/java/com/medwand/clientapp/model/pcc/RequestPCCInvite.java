package com.medwand.clientapp.model.pcc;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Yadrian Serrano Garcia on 12/14/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RequestPCCInvite {
    public String tokenId;
    public String examId;
    public String joinCode;

    @SerializedName(value="for")
    public String _for;
}
