package com.medwand.clientapp.liveswitch;

import android.content.Context;
import android.view.View;

import com.medwand.clientapp.utility.Constants;

import fm.liveswitch.AudioConfig;
import fm.liveswitch.AudioSource;
import fm.liveswitch.LayoutScale;
import fm.liveswitch.VideoSource;
import fm.liveswitch.ViewSink;
import fm.liveswitch.android.CameraPreview;
import mw.stethoscopecomm.IMWStethoscope;

import java.util.List;

public class LocalMediaStethoscope extends LocalMedia<View> {
    private CameraPreview viewSink;
    private LiveSwitch liveSwitch;
    private List<IMWStethoscope> stethoscopeInterfaces;

    @Override
    protected ViewSink<View> createViewSink() {
        return null;
    }

    @Override
    protected VideoSource createVideoSource() {
        return null;
    }

    public View getView()
    {
        return viewSink.getView();
    }

    @Override
    protected AudioSource createAudioSource(AudioConfig audioConfig) {
        AudioConfig mwAudioConfig = new AudioConfig(Constants.SAMPLING_RATE, Constants.NUMBER_OF_CHANNELS);
        return new AudioSourceStethoscope(stethoscopeInterfaces, mwAudioConfig, liveSwitch);
//        return new CustomAudioSourceStethoscope2(this.context, audioConfig, liveSwitch);
    }

    public LocalMediaStethoscope(Context context, LiveSwitch liveSwitch, List<IMWStethoscope> stethoscopeInterfaces) {
        super(context, false, false, true, null);
        this.context = context;
        this.liveSwitch = liveSwitch;
        this.stethoscopeInterfaces = stethoscopeInterfaces;

        viewSink = new CameraPreview(context, LayoutScale.Contain);

        this.setVideoSimulcastDisabled(true);

        super.initialize();
    }
}