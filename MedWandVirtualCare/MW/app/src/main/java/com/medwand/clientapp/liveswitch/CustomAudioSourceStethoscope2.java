package com.medwand.clientapp.liveswitch;

import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;

import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.io.RandomAccessFile;

import fm.liveswitch.AudioBuffer;
import fm.liveswitch.AudioConfig;
import fm.liveswitch.AudioFormat;
import fm.liveswitch.AudioFrame;
import fm.liveswitch.AudioSource;
import fm.liveswitch.DataBuffer;
import fm.liveswitch.Future;
import fm.liveswitch.IAction0;
import fm.liveswitch.ManagedThread;
import fm.liveswitch.Promise;
import fm.liveswitch.SourceInput;
import fm.liveswitch.pcm.Format;

/**
 * Created by Yadrian Serrano Garcia on 8/21/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class CustomAudioSourceStethoscope2 extends AudioSource {

    private int audioSource = MediaRecorder.AudioSource.MIC;
    private AudioManager audioManager;
    private int savedAudioManagerMode;
    private HeadSetReceiver myReceiver;
    private static final int phoneSpeaker = 0;
    private static final int wiredHeadSet = 1;
    private int localAudioOutlet = 0;
//    private static Set<String> voiceCommunicationBlackList = new HashSet(Arrays.asList("Nexus 5", "Nexus 9", "SC-04E", "GT-I9500", "SCH-I959", "SHV-E300K", "SHV-E300L", "SHV-E300S", "GT-I9505", "GT-I9508", "GT-I9508C", "SGH-M919N", "SAMSUNG-SGH-I337Z", "SAMSUNG-SGH-I337", "SGH-M919V", "SCH-R970C", "SCH-R970X", "SCH-I545L", "SPH-L720T", "SPH-L720", "SM-S975L", "SGH-S970G", "SGH-M919", "SCH-R970", "SCH-I545", "SCH-I545PP", "GT-I9507", "GT-I9507V", "GT-I9515", "GT-I9515L", "GT-I9505X", "GT-I9508V", "GT-I9506", "SHV-E330K", "SHV-E330L", "SC-04F", "SCL23", "SM-G900H", "SM-G9008W", "SM-G9009W", "SM-G900F", "SM-G900FQ", "SM-G900I", "SM-G900M", "SM-G900MD", "SM-G900T1", "SM-G900T4", "SM-G900R7", "SAMSUNG-SM-G900AZ", "SAMSUNG-SM-G900A", "SM-G900W8", "SM-G9006W", "SM-G900K", "SM-G900L", "SM-G900R6", "SM-G900S", "SM-G900P", "SM-S903VL", "SM-G900T", "SM-G900T3", "SM-G900R4", "SM-G900V", "SM-G900X", "SM-G906K", "SM-G906L", "SM-G906S", "HUAWEI Y530-U051", "XT1022", "HTC Desire 828 dual sim"));
    private Context context;
    private HeadsetStateReceiver headsetStateReceiver;
    private AudioRecord audioRecord = null;
    private int bufferLength = 0;
    private volatile boolean isCapturing;
    private volatile boolean isStopped;
    private float amplitude = 0;
    private boolean isStethoscopeAvailable;

    private LiveSwitch liveSwitch;


    private File recordFilePath;
    private int payloadSize = 0;
    private RandomAccessFile randomAccessFile;
    private boolean isRecordingAudio;

    public int getAudioSource() {
        return this.audioSource;
    }

    public void setAudioSource(int audioSource) {
        this.audioSource = audioSource;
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

    public CustomAudioSourceStethoscope2(Context context, AudioConfig config, LiveSwitch liveSwitch) {
        super(new Format(config));
        this.liveSwitch = liveSwitch;
        if (context == null) {
            throw new RuntimeException("Context cannot be null.");
        } else if (context.checkCallingOrSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
            throw new RuntimeException("Audio capture permission has not been granted. Please add android.permission.RECORD_AUDIO to your application manifest.");
        } else {
//            if (voiceCommunicationBlackList.contains(Build.MODEL)) {
//                this.audioSource = 1;
//                MWLog.e(String.format(Locale.getDefault(), "MIC mode is being used for Device : ", Build.MODEL));
//            } else {
//                MWLog.e(String.format(Locale.getDefault(), "VoiceCommunication is being used for Device : ", Build.MODEL));
//            }

            this.context = context.getApplicationContext();
            this.setOutputSynchronizable(Build.VERSION.SDK_INT >= 24);
            if (this.getAudioSource() == 7) {
                this.audioManager = (AudioManager)this.context.getSystemService(Context.AUDIO_SERVICE);
                this.savedAudioManagerMode = this.audioManager.getMode();
                this.audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                this.audioManager.setSpeakerphoneOn(true);
                this.audioManager.setWiredHeadsetOn(false);
                this.localAudioOutlet = 0;
                this.myReceiver = new HeadSetReceiver();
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
                    initializeAudioRecord();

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
                    CustomAudioSourceStethoscope2.this.isCapturing = false;

                    while(!CustomAudioSourceStethoscope2.this.isStopped) {
                        ManagedThread.sleep(10);
                    }

                    if (CustomAudioSourceStethoscope2.this.audioRecord != null) {
                        CustomAudioSourceStethoscope2.this.audioRecord.stop();
                    }

                    if (CustomAudioSourceStethoscope2.this.audioRecord != null) {
                        CustomAudioSourceStethoscope2.this.audioRecord.release();
                    }

                    promise.resolve((Object)null);
                } catch (Exception var5) {
                    promise.reject(var5);
                }

            }
        });
        return promise;
    }

    private void captureLoop() {

//        if (Process.getThreadPriority(Process.myTid()) != -19) {
//            Process.setThreadPriority(-19);
//        }

        byte[] captureData = new byte[this.bufferLength];
        boolean audioTimestampSupported = Build.VERSION.SDK_INT >= 24;

        while(this.isCapturing) {
//            long systemTimestamp = -1L;
//            if (audioTimestampSupported) {
//                AudioTimestamp audioTimestamp = new AudioTimestamp();
//                if (this.audioRecord.getTimestamp(audioTimestamp, AudioTimestamp.TIMEBASE_MONOTONIC) == 0) {
//                    systemTimestamp = audioTimestamp.nanoTime / (long) Constants.getNanosecondsPerTick();
//                }
//            }

            int count = this.audioRecord.read(captureData, 0, captureData.length);

            if(!isStethoscopeAvailable)
                count = 0;

            amplitude = 0;
            for (int i = 0; i < count / 2; i++) {
                short curSample = UtilityManager.getShort(captureData[i*2], captureData[i*2+1]);
                if (curSample > amplitude) {
                    amplitude = curSample;
                }
            }
            onMaxAmplitudeChange(amplitude);

            if (count > 0) {
                try {
                    if(isRecordingAudio) {
                        randomAccessFile.write(captureData);
                        payloadSize += count;
                    }
                    DataBuffer dataBuffer = DataBuffer.wrap(captureData, 0, count);
//                    dataBuffer.setLittleEndian(((AudioFormat)this.getOutputFormat()).getLittleEndian());
                    AudioBuffer buffer = new AudioBuffer(dataBuffer, (AudioFormat)this.getOutputFormat());
                    AudioFrame frame = new AudioFrame(this.calculateDuration(dataBuffer.getLength()), buffer);
//                    frame.setSystemTimestamp(systemTimestamp);
                    this.raiseFrame(frame);
                } catch (Exception var9) {}
            }


        }

        this.isStopped = true;
    }

    public void startRecordingStethoscope(File recordPath) throws Exception {

        this.recordFilePath = recordPath;
        isRecordingAudio = true;
        prepareFileForAudioRecording();

        payloadSize = 0;
    }

    public void stopRecordingStethoscope() {
        isRecordingAudio = false;
        closeRecordedAudioFile();
    }

    private void prepareFileForAudioRecording() throws Exception {
        randomAccessFile = new RandomAccessFile(recordFilePath, "rw");
        randomAccessFile.setLength(0); // Set file length to 0, to prevent unexpected behavior in case the file already existed
        randomAccessFile.writeBytes("RIFF");
        randomAccessFile.writeInt(0); // Final file size not known yet, write 0
        randomAccessFile.writeBytes("WAVE");
        randomAccessFile.writeBytes("fmt ");
        randomAccessFile.writeInt(Integer.reverseBytes(16)); // Sub-chunk size, 16 for PCM
        randomAccessFile.writeShort(Short.reverseBytes((short) 1)); // AudioFormat, 1 for PCM
        randomAccessFile.writeShort(Short.reverseBytes(com.medwand.clientapp.utility.Constants.NUMBER_OF_CHANNELS));// Number of channels, 1 for mono, 2 for stereo
        randomAccessFile.writeInt(Integer.reverseBytes(com.medwand.clientapp.utility.Constants.SAMPLING_RATE)); // Sample rate
        randomAccessFile.writeInt(Integer.reverseBytes(com.medwand.clientapp.utility.Constants.SAMPLING_RATE * com.medwand.clientapp.utility.Constants.BIT_PER_SAMPLE * com.medwand.clientapp.utility.Constants.NUMBER_OF_CHANNELS /8)); // Byte rate, SampleRate*NumberOfChannels*BitsPerSample/8
        randomAccessFile.writeShort(Short.reverseBytes((short)(com.medwand.clientapp.utility.Constants.NUMBER_OF_CHANNELS * com.medwand.clientapp.utility.Constants.BIT_PER_SAMPLE /8))); // Block align, NumberOfChannels*BitsPerSample/8
        randomAccessFile.writeShort(Short.reverseBytes(com.medwand.clientapp.utility.Constants.BIT_PER_SAMPLE)); // Bits per sample
        randomAccessFile.writeBytes("data");
        randomAccessFile.writeInt(0); // Data chunk size not known yet, write 0
    }

    private void closeRecordedAudioFile() {
        if(randomAccessFile == null) return;

        try{
            randomAccessFile.seek(4); // Write size to RIFF header
            randomAccessFile.writeInt(Integer.reverseBytes(36+payloadSize));

            randomAccessFile.seek(40); // Write size to Subchunk2Size field
            randomAccessFile.writeInt(Integer.reverseBytes(payloadSize));

            randomAccessFile.close();
        }catch (Exception ex){
            try{
                randomAccessFile.close();
            }catch (Exception ex1){}
        }

        randomAccessFile = null;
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
            CustomAudioSourceStethoscope2.this.setForceTimestampReset(true);
            int state;
            if (intent.getAction().equals("android.intent.action.HEADSET_PLUG")) {
                state = intent.getIntExtra("state", -1);
                switch(state) {
                    case 0:
                        CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(true);
                        CustomAudioSourceStethoscope2.this.audioManager.setWiredHeadsetOn(false);
                        CustomAudioSourceStethoscope2.this.localAudioOutlet = 0;
                        if (CustomAudioSourceStethoscope2.this.isBluetoothHeadsetConnected()) {
                            CustomAudioSourceStethoscope2.this.routeToBluetoothHeadset();
                        }
                        break;
                    case 1:
                        CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(false);
                        CustomAudioSourceStethoscope2.this.audioManager.setWiredHeadsetOn(true);
                        CustomAudioSourceStethoscope2.this.localAudioOutlet = 1;
                        if (CustomAudioSourceStethoscope2.this.isBluetoothHeadsetConnected()) {
                            CustomAudioSourceStethoscope2.this.routeToBluetoothHeadset();
                        }
                }
            }

            if (intent.getAction().equals("android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED")) {
                state = intent.getIntExtra("android.bluetooth.profile.extra.STATE", 0);
                switch(state) {
                    case 0:
                        CustomAudioSourceStethoscope2.this.audioManager.setBluetoothScoOn(false);
                        CustomAudioSourceStethoscope2.this.audioManager.stopBluetoothSco();
                        if (CustomAudioSourceStethoscope2.this.localAudioOutlet == 0) {
                            CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(true);
                            CustomAudioSourceStethoscope2.this.audioManager.setWiredHeadsetOn(false);
                        } else if (CustomAudioSourceStethoscope2.this.localAudioOutlet == 1) {
                            CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(false);
                            CustomAudioSourceStethoscope2.this.audioManager.setWiredHeadsetOn(true);
                        }
                        break;
                    case 2:
                        CustomAudioSourceStethoscope2.this.routeToBluetoothHeadset();
                }
            }

            if ("OFFHOOK".equals(intent.getStringExtra("state"))) {
                CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(false);
            }

            if ("IDLE".equals(intent.getStringExtra("state"))) {
                (new Handler()).postDelayed(new Runnable() {
                    public void run() {
                        CustomAudioSourceStethoscope2.this.audioManager.setSpeakerphoneOn(true);
                    }
                }, 400L);
            }

        }
    }

    public void forceToUseStethoscope(){
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        for ( AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS)) {
            if ( device.getProductName().toString().contains("Medwand Stethoscope")) { //!device.getProductName().toString().contains("Medwand Stethoscope")
                CustomAudioSourceStethoscope2.this.audioRecord.setPreferredDevice(device);
                isStethoscopeAvailable = true;
                return;
            }
        }
        isStethoscopeAvailable = false;
    }

    public void initializeAudioRecord(){
        try{
            CustomAudioSourceStethoscope2.this.audioRecord = new AudioRecord(
                    com.medwand.clientapp.utility.Constants.AUDIO_SOURCE,
                    com.medwand.clientapp.utility.Constants.SAMPLING_RATE,
                    com.medwand.clientapp.utility.Constants.CHANNEL_IN_CONFIG,
                    com.medwand.clientapp.utility.Constants.AUDIO_FORMAT,
                    com.medwand.clientapp.utility.Constants.BUFFER_SIZE);

            CustomAudioSourceStethoscope2.this.bufferLength = com.medwand.clientapp.utility.Constants.BUFFER_SIZE;

            if (CustomAudioSourceStethoscope2.this.audioRecord.getState() != 1) {
                throw new Exception("Could not start audio capture using specified configuration.");
            }

            forceToUseStethoscope();

            CustomAudioSourceStethoscope2.this.audioRecord.startRecording();
            CustomAudioSourceStethoscope2.this.isCapturing = true;
            CustomAudioSourceStethoscope2.this.isStopped = false;

            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    CustomAudioSourceStethoscope2.this.captureLoop();
                }
            });

//                    ManagedThread thread = new ManagedThread(new IAction1<ManagedThread>() {
//                        public void invoke(ManagedThread thread) {
//                            CustomAudioSourceStethoscope2.this.captureLoop();
//                        }
//                    });
            thread.start();
        }catch (Exception ex){}
    }

    public void customStartStopRecording(boolean start){
        if(start) {
            stopAudioRecord();
            initializeAudioRecord();
        } else stopAudioRecord();
    }

    public void stopAudioRecord(){
        try{
            if(CustomAudioSourceStethoscope2.this.audioRecord != null)
                CustomAudioSourceStethoscope2.this.audioRecord.stop();
        }catch (Exception ex){}
        CustomAudioSourceStethoscope2.this.isCapturing = false;
        CustomAudioSourceStethoscope2.this.isStopped = true;
    }

    public void onMaxAmplitudeChange(double amplitude) {
        if(liveSwitch != null) liveSwitch.onMaxAmplitudeChange(amplitude);
    }

}
