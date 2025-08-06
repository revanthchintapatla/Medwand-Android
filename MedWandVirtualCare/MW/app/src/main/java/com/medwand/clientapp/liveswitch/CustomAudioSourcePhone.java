package com.medwand.clientapp.liveswitch;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTimestamp;
import android.media.MediaRecorder;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AutomaticGainControl;
import android.media.audiofx.NoiseSuppressor;
import android.os.Build;
import android.os.Handler;

import com.medwand.clientapp.utility.UtilityManager;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import fm.liveswitch.AudioBuffer;
import fm.liveswitch.AudioConfig;
import fm.liveswitch.AudioFormat;
import fm.liveswitch.AudioFrame;
import fm.liveswitch.AudioSource;
import fm.liveswitch.Constants;
import fm.liveswitch.DataBuffer;
import fm.liveswitch.Future;
import fm.liveswitch.IAction0;
import fm.liveswitch.IAction1;
import fm.liveswitch.ManagedThread;
import fm.liveswitch.Promise;
import fm.liveswitch.SourceInput;
import fm.liveswitch.pcm.Format;

/**
 * Created by Yadrian Serrano Garcia on 8/21/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CustomAudioSourcePhone extends AudioSource {

    private int audioSource = MediaRecorder.AudioSource.MIC;//MediaRecorder.AudioSource.VOICE_COMMUNICATION;// MediaRecorder.AudioSource.MIC;
    private boolean useAcousticEchoCanceler = UtilityManager.isHpTablet();
    private boolean useAutomaticGainControl = false;
    private boolean useNoiseSuppressor = false;
    private AudioManager audioManager;
    private int savedAudioManagerMode;
    private HeadSetReceiver myReceiver;
    private static final int phoneSpeaker = 0;
    private static final int wiredHeadSet = 1;
    private int localAudioOutlet = 0;
    private static Set<String> voiceCommunicationBlackList = new HashSet(Arrays.asList("Nexus 5", "Nexus 9", "SC-04E", "GT-I9500", "SCH-I959", "SHV-E300K", "SHV-E300L", "SHV-E300S", "GT-I9505", "GT-I9508", "GT-I9508C", "SGH-M919N", "SAMSUNG-SGH-I337Z", "SAMSUNG-SGH-I337", "SGH-M919V", "SCH-R970C", "SCH-R970X", "SCH-I545L", "SPH-L720T", "SPH-L720", "SM-S975L", "SGH-S970G", "SGH-M919", "SCH-R970", "SCH-I545", "SCH-I545PP", "GT-I9507", "GT-I9507V", "GT-I9515", "GT-I9515L", "GT-I9505X", "GT-I9508V", "GT-I9506", "SHV-E330K", "SHV-E330L", "SC-04F", "SCL23", "SM-G900H", "SM-G9008W", "SM-G9009W", "SM-G900F", "SM-G900FQ", "SM-G900I", "SM-G900M", "SM-G900MD", "SM-G900T1", "SM-G900T4", "SM-G900R7", "SAMSUNG-SM-G900AZ", "SAMSUNG-SM-G900A", "SM-G900W8", "SM-G9006W", "SM-G900K", "SM-G900L", "SM-G900R6", "SM-G900S", "SM-G900P", "SM-S903VL", "SM-G900T", "SM-G900T3", "SM-G900R4", "SM-G900V", "SM-G900X", "SM-G906K", "SM-G906L", "SM-G906S", "HUAWEI Y530-U051", "XT1022", "HTC Desire 828 dual sim"));
    private Context context;
    private HeadsetStateReceiver headsetStateReceiver;
    private AudioRecord audioRecord = null;
    private AcousticEchoCanceler aec = null;
    private AutomaticGainControl agc = null;
    private NoiseSuppressor ns = null;
    private int bufferLength = 0;
    private volatile boolean isCapturing;
    private volatile boolean isStopped;

    public static void addDeviceToVoiceCommunicationBlackList(String deviceModel) {
        voiceCommunicationBlackList.add(deviceModel);
    }

    public static void removeDeviceFromVoiceCommunicationBlackList(String deviceModel) {
        voiceCommunicationBlackList.remove(deviceModel);
    }

    public static String[] getVoiceCommunicationBlackList() {
        return (String[])voiceCommunicationBlackList.toArray(new String[voiceCommunicationBlackList.size()]);
    }

    public int getAudioSource() {
        return this.audioSource;
    }

    public void setAudioSource(int audioSource) {
        this.audioSource = audioSource;
    }

    public boolean getUseAcousticEchoCanceler() {
        return this.useAcousticEchoCanceler;
    }

    public void setUseAcousticEchoCanceler(boolean useAcousticEchoCanceler) {
        this.useAcousticEchoCanceler = useAcousticEchoCanceler;
    }

    public boolean getUseAutomaticGainControl() {
        return this.useAutomaticGainControl;
    }

    public void setUseAutomaticGainControl(boolean useAutomaticGainControl) {
        this.useAutomaticGainControl = useAutomaticGainControl;
    }

    public boolean getUseNoiseSuppressor() {
        return this.useNoiseSuppressor;
    }

    public void setUseNoiseSuppressor(boolean useNoiseSuppressor) {
        this.useNoiseSuppressor = useNoiseSuppressor;
    }

    public static int getBufferDelay(AudioConfig config) {
        int clockRate = config.getClockRate();
        int channelCount = config.getChannelCount();
        int channelConfig = channelCount == 1 ? 16 : 12;
        int minBufferSizeInBytes = AudioRecord.getMinBufferSize(clockRate, channelConfig, 2);
        int bytesPerMilli = clockRate * channelCount * 2 / 1000;
        return minBufferSizeInBytes / bytesPerMilli;
    }

    public Future<SourceInput[]> getInputs() {
        Promise<SourceInput[]> promise = new Promise();
        promise.resolve(new SourceInput[0]);
        return promise;
    }

    public String getLabel() {
        return "Android AudioRecord Source";
    }

    public CustomAudioSourcePhone(Context context, AudioConfig config) {
        super(new Format(config));
        if (context == null) {
            throw new RuntimeException("Context cannot be null.");
        } else if (context.checkCallingOrSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
            throw new RuntimeException("Audio capture permission has not been granted. Please add android.permission.RECORD_AUDIO to your application manifest.");
        } else {
            if (voiceCommunicationBlackList.contains(Build.MODEL)) this.audioSource = 1;

            this.context = context.getApplicationContext();
            this.setOutputSynchronizable(Build.VERSION.SDK_INT >= 24);
            if (this.getAudioSource() == MediaRecorder.AudioSource.VOICE_COMMUNICATION || true) {
                this.audioManager = (AudioManager)this.context.getSystemService(Context.AUDIO_SERVICE);
                this.savedAudioManagerMode = this.audioManager.getMode();
//                this.audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                this.audioManager.setSpeakerphoneOn(true);
                this.audioManager.setWiredHeadsetOn(false);
                this.localAudioOutlet = 0;
                this.myReceiver = new HeadSetReceiver();
                IntentFilter filter = new IntentFilter();
                filter.addAction("android.intent.action.HEADSET_PLUG");
                filter.addAction("android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED");
                filter.addAction("android.intent.action.PHONE_STATE");
                this.context.registerReceiver(this.myReceiver, filter);
                if (this.isBluetoothHeadsetConnected()) {
                    this.routeToBluetoothHeadset();
                }
            } else {
                this.headsetStateReceiver = new HeadsetStateReceiver(this);
                this.context.registerReceiver(this.headsetStateReceiver, new IntentFilter("android.intent.action.HEADSET_PLUG"));
            }

        }
    }

    public boolean destroy() {
        if (this.headsetStateReceiver != null) {
            this.context.unregisterReceiver(this.headsetStateReceiver);
            this.headsetStateReceiver = null;
        }

        if (this.myReceiver != null) {
            this.context.unregisterReceiver(this.myReceiver);
            this.myReceiver = null;
        }

        return super.destroy();
    }

    public boolean isBluetoothHeadsetConnected() {
        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        return mBluetoothAdapter != null && mBluetoothAdapter.isEnabled() && mBluetoothAdapter.getProfileConnectionState(1) == 2;
    }

    private void resetAudioManagerSettings() {
        this.audioManager.stopBluetoothSco();
        this.audioManager.setBluetoothScoOn(false);
        this.audioManager.setSpeakerphoneOn(false);
        this.audioManager.setWiredHeadsetOn(false);
    }

    public void routeToBluetoothHeadset() {
        this.resetAudioManagerSettings();
        this.audioManager.setSpeakerphoneOn(false);
        this.audioManager.setWiredHeadsetOn(false);
        this.audioManager.setBluetoothScoOn(true);
        this.audioManager.startBluetoothSco();
    }

    protected Future<Object> doStart() {
        final Promise<Object> promise = new Promise();
        ManagedThread.dispatch(new IAction0() {
            public void invoke() {
                try {
                    stopAudioRecord();
                    initAudioRecord();

                    promise.resolve((Object)null);
                } catch (Exception var9) {
                    promise.reject(var9);
                }

            }
        });
        return promise;
    }

    protected Future<Object> doStop() {
        final Promise<Object> promise = new Promise();
        ManagedThread.dispatch(new IAction0() {
            public void invoke() {
                try {
                    CustomAudioSourcePhone.this.isCapturing = false;

                    while(!CustomAudioSourcePhone.this.isStopped) {
                        ManagedThread.sleep(10);
                    }

                    if (CustomAudioSourcePhone.this.audioRecord != null) {
                        CustomAudioSourcePhone.this.audioRecord.stop();
                    }

                    try {
                        if (CustomAudioSourcePhone.this.aec != null) {
                            CustomAudioSourcePhone.this.aec.release();
                        }
                    } catch (Exception var4) {
                    }

                    try {
                        if (CustomAudioSourcePhone.this.agc != null) {
                            CustomAudioSourcePhone.this.agc.release();
                        }
                    } catch (Exception var3) {
                    }

                    try {
                        if (CustomAudioSourcePhone.this.ns != null) {
                            CustomAudioSourcePhone.this.ns.release();
                        }
                    } catch (Exception var2) {
                    }

                    if (CustomAudioSourcePhone.this.audioRecord != null) {
                        CustomAudioSourcePhone.this.audioRecord.release();
                    }

                    promise.resolve((Object)null);
                } catch (Exception var5) {
                    promise.reject(var5);
                }

            }
        });
        return promise;
    }

    int testCounter = 0;
    private void captureLoop() {
//        if (Process.getThreadPriority(Process.myTid()) != -19) {
//            Process.setThreadPriority(-19);
//        }

        byte[] captureData = new byte[this.bufferLength];
        boolean audioTimestampSupported = Build.VERSION.SDK_INT >= 24;

        while(this.isCapturing) {
            long systemTimestamp = -1L;
            if (audioTimestampSupported) {
                AudioTimestamp audioTimestamp = new AudioTimestamp();
                if (this.audioRecord.getTimestamp(audioTimestamp, AudioTimestamp.TIMEBASE_MONOTONIC) == 0) {
                    systemTimestamp = audioTimestamp.nanoTime / (long) Constants.getNanosecondsPerTick();
                }
            }

            if(testCounter++ % 30 == 0){
//                MWLog.e("Phone Audio listening");
                if(testCounter > 1000000000)
                    testCounter = 0;
            }


            int count = 0;
            if(this.audioRecord != null)
                count = this.audioRecord.read(captureData, 0, captureData.length);

            if (count > 0) {
                try {
                    DataBuffer dataBuffer = DataBuffer.wrap(captureData, 0, count);
                    dataBuffer.setLittleEndian(((AudioFormat)this.getOutputFormat()).getLittleEndian());
                    AudioBuffer buffer = new AudioBuffer(dataBuffer, (AudioFormat)this.getOutputFormat());
                    AudioFrame frame = new AudioFrame(this.calculateDuration(dataBuffer.getLength()), buffer);
                    frame.setSystemTimestamp(systemTimestamp);
                    this.raiseFrame(frame);
                } catch (Exception var9) {}
            }
        }

        this.isStopped = true;
    }

    class HeadsetStateReceiver extends BroadcastReceiver {
        private AudioSource source;

        public HeadsetStateReceiver(AudioSource source) {
            this.source = source;
        }

        public void onReceive(Context arg0, Intent arg1) {
            this.source.setForceTimestampReset(true);
        }
    }

    private class HeadSetReceiver extends BroadcastReceiver {
        private HeadSetReceiver() {
        }

        public void onReceive(Context context, Intent intent) {
            CustomAudioSourcePhone.this.setForceTimestampReset(true);
            int state;
            if (intent.getAction().equals("android.intent.action.HEADSET_PLUG")) {
                state = intent.getIntExtra("state", -1);
                switch(state) {
                    case 0:
                        CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(true);
                        CustomAudioSourcePhone.this.audioManager.setWiredHeadsetOn(false);
                        CustomAudioSourcePhone.this.localAudioOutlet = 0;
                        if (CustomAudioSourcePhone.this.isBluetoothHeadsetConnected()) {
                            CustomAudioSourcePhone.this.routeToBluetoothHeadset();
                        }
                        break;
                    case 1:
                        CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(false);
                        CustomAudioSourcePhone.this.audioManager.setWiredHeadsetOn(true);
                        CustomAudioSourcePhone.this.localAudioOutlet = 1;
                        if (CustomAudioSourcePhone.this.isBluetoothHeadsetConnected()) {
                            CustomAudioSourcePhone.this.routeToBluetoothHeadset();
                        }
                }
            }

            if (intent.getAction().equals("android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED")) {
                state = intent.getIntExtra("android.bluetooth.profile.extra.STATE", 0);
                switch(state) {
                    case 0:
                        CustomAudioSourcePhone.this.audioManager.setBluetoothScoOn(false);
                        CustomAudioSourcePhone.this.audioManager.stopBluetoothSco();
                        if (CustomAudioSourcePhone.this.localAudioOutlet == 0) {
                            CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(true);
                            CustomAudioSourcePhone.this.audioManager.setWiredHeadsetOn(false);
                        } else if (CustomAudioSourcePhone.this.localAudioOutlet == 1) {
                            CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(false);
                            CustomAudioSourcePhone.this.audioManager.setWiredHeadsetOn(true);
                        }
                        break;
                    case 2:
                        CustomAudioSourcePhone.this.routeToBluetoothHeadset();
                }
            }

            if ("OFFHOOK".equals(intent.getStringExtra("state"))) {
                CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(false);
            }

            if ("IDLE".equals(intent.getStringExtra("state"))) {
                (new Handler()).postDelayed(new Runnable() {
                    public void run() {
                        CustomAudioSourcePhone.this.audioManager.setSpeakerphoneOn(true);
                    }
                }, 400L);
            }

        }
    }

    public void forceToUsePrimaryMic(){
        AudioDeviceInfo deviceToUse = null;
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        for ( AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
            if(!device.getProductName().toString().contains("Medwand Stethoscope")){
                deviceToUse = device;
            }
            if ( device.getType() == AudioDeviceInfo.TYPE_BUILTIN_MIC) { //!device.getProductName().toString().contains("Medwand Stethoscope")
                audioRecord.setPreferredDevice(device);
                return;
            }
        }

        if(deviceToUse != null)
            audioRecord.setPreferredDevice(deviceToUse);
    }

    public void initAudioRecord() throws Exception {
        int clockRate = ((AudioFormat) CustomAudioSourcePhone.this.getOutputFormat()).getClockRate();
        int channelCount = ((AudioFormat) CustomAudioSourcePhone.this.getOutputFormat()).getChannelCount();
        int channelConfig = channelCount == 1 ? 16 : 12;
        int minBufferSizeInBytes = AudioRecord.getMinBufferSize(clockRate, channelConfig, 2);
        if (minBufferSizeInBytes == 0) {
            throw new Exception("Audio capture min buffer size must be greater than 0.");
        }

        if(UtilityManager.isHpTablet()){
            if(audioManager == null)
                audioManager = (AudioManager)this.context.getSystemService(Context.AUDIO_SERVICE);

            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION); //FOR ECHO CANCELLATION NEEDS TO BE MODE_IN_COMMUNICATION
        }

        CustomAudioSourcePhone.this.bufferLength = minBufferSizeInBytes;
        CustomAudioSourcePhone.this.audioRecord = new AudioRecord(CustomAudioSourcePhone.this.getAudioSource(), clockRate, channelConfig, 2, CustomAudioSourcePhone.this.bufferLength);
        if (CustomAudioSourcePhone.this.audioRecord.getState() != 1) {
            throw new Exception("Could not start audio capture using specified configuration.");
        }

        forceToUsePrimaryMic();

        if (Build.VERSION.SDK_INT >= 16) {
            try {
                if (CustomAudioSourcePhone.this.getUseAcousticEchoCanceler() && AcousticEchoCanceler.isAvailable()) {
                    CustomAudioSourcePhone.this.aec = AcousticEchoCanceler.create(CustomAudioSourcePhone.this.audioRecord.getAudioSessionId());
                    if (CustomAudioSourcePhone.this.aec != null) {
                        if (!CustomAudioSourcePhone.this.aec.getEnabled()) {
                            CustomAudioSourcePhone.this.aec.setEnabled(true);
                        }
                    }
                }
            } catch (Exception var8) {}

            try {
                if (CustomAudioSourcePhone.this.getUseAutomaticGainControl() && AutomaticGainControl.isAvailable()) {
                    CustomAudioSourcePhone.this.agc = AutomaticGainControl.create(CustomAudioSourcePhone.this.audioRecord.getAudioSessionId());
                    if (CustomAudioSourcePhone.this.agc != null) {
                        if (!CustomAudioSourcePhone.this.agc.getEnabled()) {
                            CustomAudioSourcePhone.this.agc.setEnabled(true);
                        }
                    }
                }
            } catch (Exception var7) {}

            try {
                if (CustomAudioSourcePhone.this.getUseNoiseSuppressor() && NoiseSuppressor.isAvailable()) {
                    CustomAudioSourcePhone.this.ns = NoiseSuppressor.create(CustomAudioSourcePhone.this.audioRecord.getAudioSessionId());
                    if (CustomAudioSourcePhone.this.ns != null) {
                        if (!CustomAudioSourcePhone.this.ns.getEnabled()) {
                            CustomAudioSourcePhone.this.ns.setEnabled(true);
                        }


                    }
                }
            } catch (Exception var6) {}
        }

        CustomAudioSourcePhone.this.audioRecord.startRecording();
        CustomAudioSourcePhone.this.isCapturing = true;
        CustomAudioSourcePhone.this.isStopped = false;
        ManagedThread thread = new ManagedThread(new IAction1<ManagedThread>() {
            public void invoke(ManagedThread thread) {
                CustomAudioSourcePhone.this.captureLoop();
            }
        });
        thread.start();
    }

    public void customStartStopRecording(boolean start){
        if(start) {
            try{
                stopAudioRecord();
                initAudioRecord();
            } catch (Exception ex){}
        } else {
            stopAudioRecord();
        }
    }

    public void stopAudioRecord(){
        if(CustomAudioSourcePhone.this.audioRecord != null)
            CustomAudioSourcePhone.this.audioRecord.stop();
        CustomAudioSourcePhone.this.isCapturing = false;
        CustomAudioSourcePhone.this.isStopped = true;
    }
}
