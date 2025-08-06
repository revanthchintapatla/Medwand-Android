package com.medwand.clientapp.dagger;

import android.content.Context;

import com.medwand.clientapp.network.IMedWandAPI;
import com.medwand.clientapp.network.controller.MedWandAuthenticator;
import com.medwand.clientapp.network.controller.MedWandInterceptor;
import com.medwand.clientapp.MedWandApplication;
import com.medwand.clientapp.utility.UtilityManager;

import javax.inject.Named;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import retrofit2.Retrofit;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
@Module
public class MedWandModule {

    private MedWandApplication medWandApplication;

    public MedWandModule(MedWandApplication medWandApplication) {
        this.medWandApplication = medWandApplication;
    }

    @Provides
    Context getContext() {
        return medWandApplication.getApplicationContext();
    }

    @Provides
    @Named("medWandAPIPublic")
    @Singleton
    public IMedWandAPI providePublicMedWandAPI(){
        Retrofit retrofit = UtilityManager.getRetrofit(null);
        IMedWandAPI medWandAPI = retrofit.create(IMedWandAPI.class);

        return medWandAPI;
    }

    @Provides
    @Singleton
    public MedWandAuthenticator provideMedWandAuthenticator(@Named("medWandAPIPublic") IMedWandAPI medWandAPI){
        return new MedWandAuthenticator(medWandAPI);
    }

    @Provides
    @Singleton
    public MedWandInterceptor provideMedWandInterceptor(@Named("medWandAPIPublic") IMedWandAPI medWandAPI){
        return new MedWandInterceptor(medWandAPI);
    }

    @Provides
    @Named("medWandAPIPrivate")
    @Singleton
    public IMedWandAPI provideMedWandAPI(MedWandAuthenticator medWandAuthenticator, MedWandInterceptor medWandInterceptor){
        Retrofit retrofit = UtilityManager.getRetrofit(medWandAuthenticator, medWandInterceptor);
        IMedWandAPI medWandAPI = retrofit.create(IMedWandAPI.class);

        return medWandAPI;
    }

    /*
    @Provides
    @Singleton
    public Controller provideMWComm(Context context){
        try{
            return new Controller(new MedWandCommLicense(), false, false, context, new Intent(context, MainActivity.class) );
        }catch (Exception ex){
            MWLog.e(ex.getMessage());
            ex.printStackTrace();
        }
        return null;
    }
    */

}
