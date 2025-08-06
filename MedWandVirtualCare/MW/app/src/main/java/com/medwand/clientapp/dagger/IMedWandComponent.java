package com.medwand.clientapp.dagger;

import com.medwand.clientapp.MainActivity;
import com.medwand.clientapp.network.controller.MedWandAPIController;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.RemoteExamWelcomeScreen;

import javax.inject.Singleton;

import dagger.Component;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
@Singleton
@Component(modules = {MedWandModule.class})
public interface IMedWandComponent {

    void inject(MedWandAPIController medWandAPIController);

    void inject(BasicFragment basicFragment);

    void inject(MainActivity mainActivity);

    void inject(SelfExamFragment selfExamFragment);

    void inject(RemoteExamWelcomeScreen remoteExamWelcomeScreen);
}
