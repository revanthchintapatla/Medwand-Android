package com.medwand.clientapp.liveswitch;

import java.util.List;

import fm.liveswitch.AudioBuffer;
import fm.liveswitch.AudioConfig;
import fm.liveswitch.AudioFormat;
import fm.liveswitch.AudioFrame;
import fm.liveswitch.AudioSource;
import fm.liveswitch.DataBuffer;
import fm.liveswitch.Future;
import fm.liveswitch.ManagedThread;
import fm.liveswitch.Promise;
import fm.liveswitch.SourceInput;
import fm.liveswitch.pcm.Format;
import mw.stethoscopecomm.IMWStethoscope;


/**
 * Created by Yadrian Serrano Garcia on 10/6/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */

public class AudioSourceStethoscope extends AudioSource implements IMWStethoscope {
    private LiveSwitch liveSwitch;
    private List<IMWStethoscope> stethoscopeInterfaces;

    public AudioSourceStethoscope(List<IMWStethoscope> stethoscopeInterfaces, AudioConfig config, LiveSwitch liveSwitch) {
        super(new Format(config));
        this.liveSwitch = liveSwitch;
        this.stethoscopeInterfaces = stethoscopeInterfaces;
    }


    public void onMaxAmplitudeChange(double amplitude) {
        if(liveSwitch != null) liveSwitch.onMaxAmplitudeChange(amplitude);
    }

    @Override
    public void onStopPlaying() {

    }

    @Override
    public void onStreamingAudio(byte[] bytes, int offset, int length) {
        try {
            DataBuffer dataBuffer = DataBuffer.wrap(bytes, 0, length);
            dataBuffer.setLittleEndian(((AudioFormat) AudioSourceStethoscope.this.getOutputFormat()).getLittleEndian());
            AudioBuffer buffer = new AudioBuffer(dataBuffer, (AudioFormat) AudioSourceStethoscope.this.getOutputFormat());
            AudioFrame frame = new AudioFrame(AudioSourceStethoscope.this.calculateDuration(dataBuffer.getLength()), buffer);
            //frame.setSystemTimestamp(timestamp);
            AudioSourceStethoscope.this.raiseFrame(frame);

        } catch (Exception var8) {}
    }

    public Future<SourceInput[]> getInputs() {
        Promise<SourceInput[]> promise = new Promise();
        promise.resolve(new SourceInput[0]);
        return promise;
    }

    public String getLabel() {
        return "Android AudioRecord Source";
    }

    protected Future<Object> doStart() {
        Promise<Object> promise = new Promise();
        if (stethoscopeInterfaces != null) stethoscopeInterfaces.add(this);
        ManagedThread.dispatch(() -> {
            try {
                promise.resolve((Object)null);
            } catch (Exception var3) {
                promise.reject(var3);
            }

        });
        return promise;
    }

    protected Future<Object> doStop() {
        Promise<Object> promise = new Promise();
        if (stethoscopeInterfaces != null) stethoscopeInterfaces.remove(this);
        ManagedThread.dispatch(() -> {
            try {
                promise.resolve((Object)null);
            } catch (Exception var3) {
                promise.resolve((Object)null);
            }

        });
        return promise;
    }
}
