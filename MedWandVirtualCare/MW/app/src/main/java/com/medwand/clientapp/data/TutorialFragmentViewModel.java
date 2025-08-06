package com.medwand.clientapp.data;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.medwand.clientapp.utility.MWTutorial;

/**
 * Created by Yadrian Serrano Garcia on 8/27/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class TutorialFragmentViewModel extends ViewModel {
    private MutableLiveData<Integer> liveDataTutorialType = new MutableLiveData<>();

    public TutorialFragmentViewModel() {
        liveDataTutorialType.setValue(0);
    }

    public void setTutorialType(@MWTutorial.MWTutorialType int tutorialType) {
        liveDataTutorialType.setValue(tutorialType);
    }

    public int getTutorialType(){
        return liveDataTutorialType.getValue();
    }
}
