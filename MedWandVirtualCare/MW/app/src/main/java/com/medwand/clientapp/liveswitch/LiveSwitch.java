package com.medwand.clientapp.liveswitch;


import android.content.Context;
import android.media.AudioManager;
import android.media.projection.MediaProjection;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.fragment.app.FragmentActivity;

import com.jiangdg.ausbc.MultiCameraClient;
import com.medwand.clientapp.R;
import com.medwand.clientapp.data.RemoteExamViewModel;
import com.medwand.clientapp.model.AvailabilityReason;
import com.medwand.clientapp.model.MWRecord;
import com.medwand.clientapp.model.response.ExamRoomPatientEntryResponse;
import com.medwand.clientapp.model.IceLinkMessage;
import com.medwand.clientapp.ui.fragments.remoteexam.ContainerRemoteExamFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.chat.ChatFragment;

import com.medwand.clientapp.ui.fragments.sensors.BaseCameraFragment;
import com.medwand.clientapp.utility.FFmpegKitHelper;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.util.*;
import java.util.LinkedList;

import fm.liveswitch.*;
import fm.liveswitch.android.Camera2Source;
import fm.liveswitch.android.LayoutManager;
import mw.stethoscopecomm.IMWStethoscope;
//import com.mw.otoscopecomm.Controller;
//import layout.TextChatFragment;
//import layout.VideoChatFragment;

/**
 * Created by Yadrian Serrano Garcia on 12/2/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class LiveSwitch {

    public enum Modes
    {
        Mcu(1), Sfu(2), Peer(3);

        private final int value;
        Modes(int value)
        {
            this.value = value;
        }

        public int getValue()
        {
            return value;
        }
    }

    private ExamRoomPatientEntryResponse examRoomPatientEntryResponse;
    private final Handler handler;
    private Channel commandChannel = null;
    private Channel conferenceChannel = null;
    private Channel medwandChannel = null;

    private Channel[] channels = null;
    private McuConnection mcuConnection = null;
    private SfuUpstreamConnection sfuUpstreamConnection = null;
    private SfuUpstreamConnection sfuUpstreamConnectionMedWandChannel;
    private McuConnection mcuConnectionMedWandChannel;
    private HashMap<String, SfuDownstreamConnection> sfuDownstreamConnections = null;
    private HashMap<String, McuConnection> mcuConnectionHashMap = null;
    private HashMap<String, fm.liveswitch.PeerConnection> peerConnections = null;
    private LocalMedia localMedia = null;
    private CameraLocalMediaOtoscope localMediaOtoscope = null;
    private LocalMediaStethoscope localMediaStethoscope = null;
    private AecContext aecContext = null;
    private LayoutManager layoutManager = null;
    private LayoutManager layoutManagerFullscreen = null;
    private VideoLayout videoLayout = null;
    private VideoLayout myVideoLayout = null;
    public ContainerRemoteExamFragment videoChatFragmentLayout = null;
    public HashMap<String, Boolean> contextMenuItemFlag = null;
    public HashMap<String, ManagedConnection> remoteMediaMaps = null;

    //private mw.medwandcomm.Controller medWandCommV2;
    //private Controller mwCamera;
    private MultiCameraClient.ICamera mwCamera;
    private List<BaseCameraFragment.MWCameraInterface> mwCameraInerfaces;
    private List<IMWStethoscope> stethoscopeInterfaces;

    private String clientToken;
    private String gatewayUrl;// = "https://demo.liveswitch.fm:8443/sync";

    // Track whether the user has decided to leave (unregister)
    // If they have not and the client gets into the Disconnected state then we attempt to reregister (reconnect) automatically.
    private boolean unRegistering = false;
    private int reRegisterBackoff = 200;
    private int maxRegisterBackoff = 60000;

    private Modes mode = Modes.Sfu;

    private String applicationId;// = BuildConfig.APPLICATION_ID;
    private String userName = null;
    private String channelId = null;
    private String deviceId = fm.liveswitch.Guid.newGuid().toString().replaceAll("-", "");
    private String userId = fm.liveswitch.Guid.newGuid().toString().replaceAll("-", "");
    private String mcuViewId = null;

    private fm.liveswitch.Client client = null;
    private fm.liveswitch.Client clientOtoscope = null;

    private Context context = null;
    private FragmentActivity activity = null;


    private OnReceivedTextListener textListener;
    private boolean usingFrontVideoDevice = true;
    private boolean audioOnly;
    private boolean receiveOnly;
    private boolean enableSimulcast;
    private boolean enableScreenShare;
    boolean enableH264 = false;

    private boolean dataChannelConnected = false;
    ArrayList<DataChannel> dataChannels = new ArrayList<DataChannel>();
    private Object dataChannelLock = new Object(); //synchronize data channel book-keeping (collection may be modified while trying to send messages in SendDataChannelMessage())

    ManagedTimer dataChannelsMessageTimer = null;

    public RemoteExamViewModel remoteExamViewModel;

    private List<ConnectionInfo> listConnectionInfo;

    public void setUserName(String userName)
    {
        this.userName = userName;
    }
    public void setChannelId(String cid)
    {
        this.channelId = cid;
    }
    public void setMode(Modes m)
    {
        mode = m;
    }
    public Modes getMode() { return mode;};
    public void setAudioOnly(boolean audioOnly)
    {
        this.audioOnly = audioOnly;
    }
    public void setReceiveOnly(boolean receiveOnly)
    {
        this.receiveOnly = receiveOnly;
    }
    public void setEnableSimulcast(boolean simulcast) {this.enableSimulcast = simulcast;}
    public boolean getEnableSimulcast() {return this.enableSimulcast;}
    public void setEnableScreenShare(boolean screenShare)
    {
        this.enableScreenShare = screenShare;
    }
    public boolean getIsScreenShareEnabled()
    {
        return this.enableScreenShare;
    }
    private MediaProjection mediaProjection;
    public MediaProjection getMediaProjection() {
        return this.mediaProjection;
    }
    public void setTextListener(OnReceivedTextListener listener) {
        textListener = listener;
    }
    public void setMediaProjection(MediaProjection mediaProjection) {
        this.mediaProjection = mediaProjection;
    }
    static
    {
        // Log.setDefaultLogLevel(LogLevel.Debug);
        // Log.setProvider(new fm.liveswitch.android.LogProvider(LogLevel.Debug));
        License.getCurrent();
    }

    private LiveSwitch(Context context)
    {
        this.context = context.getApplicationContext();
        this.activity = (FragmentActivity) context;

        handler = new Handler(context.getMainLooper());

        audioOnly = false;
        receiveOnly = false;
        contextMenuItemFlag = new HashMap<>();
        remoteMediaMaps = new HashMap<>();
        sfuDownstreamConnections = new HashMap<>();
        mcuConnectionHashMap = new HashMap<>();
        peerConnections = new HashMap<>();
        //this.medWandCommV2 = medWandCommV2;
//        try {
//            this.mwCamera = new Controller((Activity)context, medWandCommV2);
//        } catch (Exception exception) {
//            MWLog.e(exception);
//        }

        muteLocalMediaSpeaker(false);
//        Log.setDefaultLogLevel(LogLevel.Verbose);
//        Log.registerProvider(new LogProvider());
    }

    private static LiveSwitch liveSwitch;

    public static synchronized LiveSwitch getInstance(Context context)
    {
        if (liveSwitch == null)
        {
            liveSwitch = new LiveSwitch(context);
        }
        return liveSwitch;
    }

    private void addRemoteViewOnUiThread(final RemoteMedia remoteMedia) {
        if (layoutManager == null) return;

        Runnable r = new Runnable()
        {
            @Override
            public void run()
            {
                if (remoteMedia.getView() != null)
                {
                    remoteMedia.getView().setContentDescription("remoteView_" + remoteMedia.getId());
                }
//                layoutManager.addRemoteView(remoteMedia.getId(), remoteMedia.getView());
                addRemoteView(remoteMedia);
                updateLayoutMode();
            }
        };

        handler.post(r);
    }

    public void addRemoteView(RemoteMedia remoteMedia){
        if(context.getResources().getBoolean(R.bool.isPhone)){
            if(videoChatFragmentLayout != null)
                videoChatFragmentLayout.addRemoteView(remoteMedia.getView());
        }else {
            layoutManager.addRemoteView(remoteMedia.getId(), remoteMedia.getView());
        }
    }

    private void removeRemoteViewOnUiThread(final RemoteMedia remoteMedia) {
        if (layoutManager != null) {
            clearContextMenuItemFlag(remoteMedia.getId());
            Runnable r = new Runnable() {
                @Override
                public void run() {
                    if(layoutManager != null)
                        layoutManager.removeRemoteView(remoteMedia.getId());
                    updateLayoutMode();
                    remoteMedia.destroy();
                }
            };

            handler.post(r);
        }
    }

    private void layoutOnUiThread()
    {
        if (layoutManager == null)
            return;

        Runnable r = new Runnable()
        {
            @Override
            public void run()
            {
                layoutManager.layout();
            }
        };

        handler.post(r);
    }

    public Future<fm.liveswitch.LocalMedia> startLocalMedia(final ContainerRemoteExamFragment fragment, RelativeLayout videoContainer)
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise<>();

        enableH264 = fm.liveswitch.openh264.Utility.isSupported();
        if(enableH264)
        {
            final String downloadPath = context.getFilesDir().getPath();
            fm.liveswitch.openh264.Utility.downloadOpenH264(downloadPath).waitForResult();

            System.load(fm.liveswitch.PathUtility.combinePaths(downloadPath, fm.liveswitch.openh264.Utility.getLoadLibraryName()));
        }

        // Set up the layout manager.
        fragment.getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
//                layoutManager = new LayoutManager(fragment.getBinding().videoContainer);
                layoutManager = new LayoutManager(videoContainer);

                if (receiveOnly)
                {
                    promise.resolve(null);
                }
                else
                {
                    // Create an echo cancellation context.
                    if(!UtilityManager.isHpTablet())
                        aecContext = new AecContext();

                    localMedia = new CameraLocalMedia(context, enableH264, false, audioOnly, aecContext, enableSimulcast);
                    localMedia.getVideoEncodings();
                    final View localView = (View)localMedia.getView();
                    if (localView != null)
                    {
                        localView.setContentDescription("localView");
                        videoChatFragmentLayout.registerLocalContextMenu(localView, localMedia.getVideoEncodings());

                    }
                    layoutManager.setLocalView(localView);

                    initCameraSelections();
                    promise.resolve(null);
                    // Start the local media.
//                    localMedia.start().then(new IAction1<fm.liveswitch.LocalMedia>()
//         f                                   {
//                                                @Override
//                                                public void invoke(fm.liveswitch.LocalMedia localMedia)
//                                                {
//                                                    promise.resolve(null);
////                                                    initCameraSelections();
//                                                }
//                                            },
//                            new IAction1<Exception>()
//                            {
//                                @Override
//                                public void invoke(Exception e)
//                                {
//                                    promise.reject(e);
//                                }
//                            });
                }
            }
        });

        enableSpeaker(true);

        return promise;
    }

//    private void startOtoscope()
//    {
//        IAction0 startFn = () -> {
//            startLocalMediaOtoscope().then(o -> {
//                establishOtoscopeConnection();
//            }, e -> {
//                Log.error("Could not start local media", e);
//            });
//        };
//
//        startFn.invoke();
//    }

    public Future<fm.liveswitch.LocalMedia> startLocalMediaOtoscope()
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise<>();

        // Set up the layout manager.
        activity.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                localMediaOtoscope = new CameraLocalMediaOtoscope(context, enableH264, true, false, null, false, mwCameraInerfaces, LiveSwitch.this);
                // Start the local media.
                localMediaOtoscope.start().then(new IAction1<fm.liveswitch.LocalMedia>()
                                        {
                                            @Override
                                            public void invoke(fm.liveswitch.LocalMedia localMedia)
                                            {
                                                promise.resolve(null);
                                            }
                                        },
                        new IAction1<Exception>()
                        {
                            @Override
                            public void invoke(Exception e)
                            {
                                promise.reject(e);
                            }
                        });
            }
        });

        return promise;
    }

    public Future<fm.liveswitch.LocalMedia> startLocalMediaStethoscope()
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise<>();

        // Set up the layout manager.
        activity.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                localMediaStethoscope = new LocalMediaStethoscope(context, LiveSwitch.this, stethoscopeInterfaces);
                // Start the local media.
                localMediaStethoscope.start().then(localMedia -> { promise.resolve(null); }, promise::reject);
            }
        });

        return promise;
    }

    public Future<fm.liveswitch.LocalMedia> stopLocalMediaOtoscope()
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise();

        if (localMediaOtoscope == null)
        {
            promise.resolve(null);
        }
        else
        {
            if(sfuUpstreamConnectionMedWandChannel != null)
                sfuUpstreamConnectionMedWandChannel.close();
            sfuUpstreamConnectionMedWandChannel = null;

            if(mcuConnectionMedWandChannel != null)
                mcuConnectionMedWandChannel.close();
            mcuConnectionMedWandChannel = null;

            if(localMediaOtoscope == null){
                promise.resolve(null);
            }else
            localMediaOtoscope.stop().then(new IAction1<fm.liveswitch.LocalMedia>()
            {
                @Override
                public void invoke(fm.liveswitch.LocalMedia o)
                {
                    // Tear down the local media.
                    if (localMediaOtoscope != null)
                    {
                        localMediaOtoscope.destroy(); // localMedia.destroy() will also destroy aecContext.
                        localMediaOtoscope = null;
                    }
                    promise.resolve(null);
                }
            }, new IAction1<Exception>()
            {
                @Override
                public void invoke(Exception e)
                {
                    promise.reject(e);
                }
            });
        }

        return promise;
    }

    public Future<fm.liveswitch.LocalMedia> stopLocalMediaStethoscope()
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise();
        muteStethoscope(true);
        if (localMediaStethoscope == null)
        {
            promise.resolve(null);
        }
        else
        {
            if(sfuUpstreamConnectionMedWandChannel != null)
                sfuUpstreamConnectionMedWandChannel.close();
            sfuUpstreamConnectionMedWandChannel = null;

            if(mcuConnectionMedWandChannel != null)
                mcuConnectionMedWandChannel.close();
            mcuConnectionMedWandChannel = null;

            try{
                localMediaStethoscope.stop().then(new IAction1<fm.liveswitch.LocalMedia>()
                {
                    @Override
                    public void invoke(fm.liveswitch.LocalMedia o)
                    {
                        // Tear down the local media.
                        if (localMediaStethoscope != null)
                        {
                            localMediaStethoscope.destroy(); // localMedia.destroy() will also destroy aecContext.
                            localMediaStethoscope = null;
                        }
                        promise.resolve(null);
                    }
                }, new IAction1<Exception>()
                {
                    @Override
                    public void invoke(Exception e)
                    {
                        promise.reject(e);
                    }
                });
            }catch (Exception ex){
                localMediaStethoscope = null;
                promise.resolve(null);
            }
        }

        return promise;
    }

    public Future<fm.liveswitch.LocalMedia> stopLocalMedia()
    {
        final Promise<fm.liveswitch.LocalMedia> promise = new Promise();
        videoChatFragmentLayout = null;
        clearContextMenuItemFlag("localView");
        if (localMedia == null)
        {
            promise.resolve(null);
        }
        else
        {
            localMedia.stop().then(new IAction1<fm.liveswitch.LocalMedia>()
            {
                @Override
                public void invoke(fm.liveswitch.LocalMedia o)
                {

                    // Tear down the layout manager.
                    if (layoutManager != null)
                    {
                        layoutManager.removeRemoteViews();
                        updateLayoutMode();
                        layoutManager.unsetLocalView();
                        layoutManager = null;
                    }
                    // Tear down the layout manager fullscreen version.
                    if (layoutManagerFullscreen != null)
                    {
                        layoutManagerFullscreen.removeRemoteViews();
                        layoutManagerFullscreen.unsetLocalView();
                        layoutManagerFullscreen = null;
                    }

                    // Tear down the local media.
                    if (localMedia != null)
                    {
                        localMedia.destroy(); // localMedia.destroy() will also destroy aecContext.
                        localMedia = null;
                    }
                    promise.resolve(null);
                }
            }, new IAction1<Exception>()
            {
                @Override
                public void invoke(Exception e)
                {
                    promise.reject(e);
                }
            });
        }

        return promise;
    }

    // Generate a register token.
    // WARNING: do NOT do this here!
    // Tokens should be generated by a secure server that
    // has authenticated your user identity and is authorized
    // to allow you to register with the LiveSwitch server.
    private String generateToken(ChannelClaim[] claims)
    {
        Date expirationTime = DateExtensions.addHours(DateExtensions.getUtcNow(), 2);
        return Token.generateClientRegisterToken(applicationId, client.getUserId(), client.getDeviceId(), client.getId(), null, claims, examRoomPatientEntryResponse.getSharedSecret(), expirationTime);
    }

    public String getChannelIdCommand(){
        return channelId + "Cmd";
    }

    public String getChannelIdConference(){
        return channelId + "Con";
    }

    public String getChannelIdMedWand(){
        return channelId + "Med";
    }

    public Future<Channel[]> joinAsync(ChatFragment textChat)
    {
        textListener = textChat;
        unRegistering = false;

        // Create a client to manage the channel.
//        client = new fm.liveswitch.Client(gatewayUrl, applicationId, userId, deviceId);
        client = new fm.liveswitch.Client(gatewayUrl, applicationId, userName);
        final ChannelClaim[] claims = new ChannelClaim[]{new ChannelClaim(getChannelIdCommand()), new ChannelClaim(getChannelIdConference()), new ChannelClaim(getChannelIdMedWand())};

        clientToken = generateToken(claims);

        client.setTag(Integer.toString(mode.getValue()));
//        client.setUserAlias(userName);

        client.addOnStateChange(new IAction1<Client>()
        {
            @Override
            public void invoke(Client client) {
                if (client.getState() == ClientState.Registering) {}
                else if (client.getState() == ClientState.Registered) {}
                else if (client.getState() == ClientState.Unregistering) {}
                else if (client.getState() == ClientState.Unregistered) {
                    // Client has failed for some reason:
                    // We do not need to `c.closeAll()` as the client handled this for us as part of unregistering.
                    if (!unRegistering)
                    {

                        // Back off our reregister attempts as they continue to fail to avoid runaway process.
                        ManagedThread.sleep(reRegisterBackoff);
                        if (reRegisterBackoff < maxRegisterBackoff)
                        {
                            reRegisterBackoff += reRegisterBackoff;
                        }

                        // ReRegister
                        client.register(clientToken).then(new fm.liveswitch.IAction1<Channel[]>()
                        {
                            public void invoke(fm.liveswitch.Channel[] channels)
                            {
                                reRegisterBackoff = 200; // reset for next time
                                onClientRegistered(channels);
                            }
                        }, new IAction1<Exception>()
                        {
                            @Override
                            public void invoke(Exception e) {}
                        });
                    }
                }
            }
        });

        return client.register(clientToken).then(new fm.liveswitch.IAction1<Channel[]>()
        {
            public void invoke(fm.liveswitch.Channel[] channels)
            {
                onClientRegistered(channels);
            }
        }, new IAction1<Exception>()
        {
            @Override
            public void invoke(Exception e) {}
        });
    }

    public void establishOtoscopeConnection(){

//        if(UtilityManager.getMWSettings().getLiveSwitchConnectionType().equalsIgnoreCase("MCU")){
//            establishMcuOtoscopeConnection();
//        }else
            establishSfuOtoscopeConnection();


    }
    public void establishMcuOtoscopeConnection(){
// Create the connection.
        fm.liveswitch.McuConnection connection;

        VideoStream videoStream = null;
        if (localMediaOtoscope.getVideoTrack() != null)
        {
            videoStream = new VideoStream((localMediaOtoscope));
        }
        connection = medwandChannel.createMcuConnection(videoStream, getChannelIdMedWand());

        mcuConnectionMedWandChannel = connection;

        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {

                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    if(mcuConnectionMedWandChannel != null)
                        mcuConnectionMedWandChannel.removeOnStateChange(this);

                    logConnectionState(connection, "MCU Otoscope");
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    establishOtoscopeConnection();
                    logConnectionState(connection, "MCU Otoscope");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "MCU Otoscope");
                }

            }
        });

        connection.open();
    }
    public void establishSfuOtoscopeConnection(){
        // Create the connection.
        fm.liveswitch.SfuUpstreamConnection connection;

        VideoStream videoStream = null;
        if (localMediaOtoscope.getVideoTrack() != null)
        {
            videoStream = new VideoStream((localMediaOtoscope));
        }
        connection = medwandChannel.createSfuUpstreamConnection(videoStream, getChannelIdMedWand());

        sfuUpstreamConnectionMedWandChannel = connection;

        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {
                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
//                    sfuUpstreamConnectionMedWandChannel = null;
                    if(sfuUpstreamConnectionMedWandChannel != null)
                        sfuUpstreamConnectionMedWandChannel.removeOnStateChange(this);

                    logConnectionState(connection, "SFU Upstream Otoscope");
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    establishOtoscopeConnection();
                    logConnectionState(connection, "SFU Upstream Otoscope");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "SFU Upstream Otoscope");
                }

            }
        });

        connection.open();

    }

    public boolean isSfuUpstreamChannelConnected() {
        if (sfuUpstreamConnectionMedWandChannel == null) return false;
        return sfuUpstreamConnectionMedWandChannel.getState() == ConnectionState.Connected;
    }

    public void establishStethoscopeConnection(){
//        if(UtilityManager.getMWSettings().getLiveSwitchConnectionType().equalsIgnoreCase("MCU")){
//            establishMcuStethoscopeConnection();
//        }else
            establishSfuStethoscopeConnection();

    }

    public void establishMcuStethoscopeConnection(){

        // Create the connection.
        fm.liveswitch.McuConnection connection;

        AudioStream audioStream = null;
//        localMediaStethoscope.getAudioTrack().addOnMuted();
        if (localMediaStethoscope.getAudioTrack() != null)
        {
            audioStream = new AudioStream(localMediaStethoscope);
        }

        connection = medwandChannel.createMcuConnection(audioStream, getChannelIdMedWand());
        mcuConnectionMedWandChannel = connection;
//        sfuUpstreamConnectionMedWandChannel.removeOnStateChange();

        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {

                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    logConnectionState(connection, "MCU Stethoscope");
//                    sfuUpstreamConnectionMedWandChannel = null;
                    if(mcuConnectionMedWandChannel != null)
                        mcuConnectionMedWandChannel.removeOnStateChange(this);
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    establishStethoscopeConnection();
                    logConnectionState(connection, "MCU Stethoscope");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "MCU Stethoscope");
                    muteStethoscope(false);
                }

            }
        });

        connection.open();

    }

    public void establishSfuStethoscopeConnection(){

        // Create the connection.
        fm.liveswitch.SfuUpstreamConnection connection;

        AudioStream audioStream = null;
//        localMediaStethoscope.getAudioTrack().addOnMuted();
        if (localMediaStethoscope.getAudioTrack() != null)
        {
            audioStream = new AudioStream(localMediaStethoscope);
        }

        connection = medwandChannel.createSfuUpstreamConnection(audioStream, getChannelIdMedWand());
        sfuUpstreamConnectionMedWandChannel = connection;
//        sfuUpstreamConnectionMedWandChannel.removeOnStateChange();

        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {
                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    logConnectionState(connection, "SFU Upstream Stethoscope");
//                    sfuUpstreamConnectionMedWandChannel = null;
                    if(sfuUpstreamConnectionMedWandChannel != null)
                        sfuUpstreamConnectionMedWandChannel.removeOnStateChange(this);
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    establishStethoscopeConnection();
                    logConnectionState(connection, "SFU Upstream Stethoscope");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "SFU Upstream Stethoscope");
                    muteStethoscope(false);
                }

            }
        });

        connection.open();

    }


    public Channel getChannelById(String channelId){
        for (int i = 0; i < channels.length; i++) {
            if(channels[i].getId().equals(channelId))
                return channels[i];
        }

        return null;
    }

    public void onCommandMessageReceived(ClientInfo clientInfo, String message){
        if(!clientInfo.getId().equals(client.getId()))
            remoteExamViewModel.onCommandReceived(new IceLinkMessage(clientInfo.getUserId(), message));
//        String n = clientInfo.getUserAlias() != null ? clientInfo.getUserAlias() : clientInfo.getUserId();
//        textListener.onReceivedText(n, message);
    }

    public void onChatMessageReceived(ClientInfo clientInfo, String message){
        if(!clientInfo.getId().equals(client.getId())) {
            String cleanMessage = UtilityManager.cleanMessage(message);
            remoteExamViewModel.onChatMessageReceived(new IceLinkMessage(clientInfo.getUserId(), cleanMessage));
        }
//        String n = clientInfo.getUserAlias() != null ? clientInfo.getUserAlias() : clientInfo.getUserId();
//        textListener.onReceivedText(n, message);
    }

    public void onDataMessageReceived(ClientInfo clientInfo, String message){
        String n = clientInfo.getUserAlias() != null ? clientInfo.getUserAlias() : clientInfo.getUserId();
        textListener.onReceivedText(n, message);
    }

    public void notifyAboutClientAlreadyConnected(){
        ClientInfo[] remoteClientInfoArray = commandChannel.getRemoteClientInfos();
        for (ClientInfo remoteClientInfo: remoteClientInfoArray) {
            onChatMessageReceived(remoteClientInfo, "Joined");
        }
        if(remoteClientInfoArray.length > 0){
            remoteExamViewModel.onDoctorJoinedTheSession();
        }
    }

    private void onClientRegistered(Channel[] channels)
    {
        this.channels = channels;

        this.commandChannel = getChannelById(getChannelIdCommand());
        this.conferenceChannel = getChannelById(getChannelIdConference());
        this.medwandChannel = getChannelById(getChannelIdMedWand());

        notifyAboutClientAlreadyConnected();

        this.commandChannel.addOnRemoteClientJoin(new fm.liveswitch.IAction1<fm.liveswitch.ClientInfo>()
        {
            public void invoke(fm.liveswitch.ClientInfo remoteClientInfo)
            {
                String n = remoteClientInfo.getUserAlias() != null ? remoteClientInfo.getUserAlias() : remoteClientInfo.getUserId();
                textListener.onPeerJoined(n);

                sendCommand("$cmd!PatientId|" + client.getId());

//                remoteExamViewModel.onDoctorJoinedTheSession();
                onChatMessageReceived(remoteClientInfo, "Joined");
            }
        });
        this.commandChannel.addOnRemoteClientUpdate(new IAction2<ClientInfo, ClientInfo>() {
            @Override
            public void invoke(ClientInfo clientInfo, ClientInfo clientInfo2) {}
        });
        this.commandChannel.addOnRemoteClientLeave(new fm.liveswitch.IAction1<fm.liveswitch.ClientInfo>()
        {
            public void invoke(fm.liveswitch.ClientInfo remoteClientInfo)
            {
                String n = remoteClientInfo.getUserAlias() != null ? remoteClientInfo.getUserAlias() : remoteClientInfo.getUserId();
                textListener.onPeerLeft(n);

                if(remoteClientInfo.getUserId() != null && !remoteClientInfo.getUserId().equalsIgnoreCase(userName) && remoteClientInfo.getId().equals(remoteExamViewModel.getDoctorId())) {
                    onChatMessageReceived(remoteClientInfo, "Left");
                    remoteExamViewModel.onDoctorLeftTheSession();
                }
            }
        });
        this.commandChannel.addOnMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onCommandMessageReceived(clientInfo, message);
            }
        });
        this.commandChannel.addOnClientMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onCommandMessageReceived(clientInfo, message);
            }
        });

        //Conference Channel
        this.conferenceChannel.addOnMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onChatMessageReceived(clientInfo, message);
            }
        });
        this.conferenceChannel.addOnClientMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onChatMessageReceived(clientInfo, message);
            }
        });

        //MedWand Channel
        this.medwandChannel.addOnMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onDataMessageReceived(clientInfo, message);
            }
        });
        this.medwandChannel.addOnClientMessage(new IAction2<ClientInfo, String>() {
            @Override
            public void invoke(ClientInfo clientInfo, String message) {
                onDataMessageReceived(clientInfo, message);
            }
        });

        if(UtilityManager.getMWSettings().getLiveSwitchConnectionType().equalsIgnoreCase("MCU")){
//            openMcuConnection();
        }else {

            // Open an upstream SFU connection.
//        openSfuUpstreamConnection();

            this.conferenceChannel.addOnRemoteUpstreamConnectionOpen(new fm.liveswitch.IAction1<fm.liveswitch.ConnectionInfo>() {
                public void invoke(fm.liveswitch.ConnectionInfo remoteConnectionInfo) {
                    // Open downstream connection to receive the new upstream connection.

                    if (localMedia.getState() == LocalMediaState.Started || localMedia.getState() == LocalMediaState.Starting) {
                        openSfuDownstreamConnection(remoteConnectionInfo);
                    } else {
                        getListConnectionInfo().add(remoteConnectionInfo);
                    }
                }
            });

        }

        sendCommand("$cmd!ACK|Home");
        sendCommand("$cmd!PatientId|" + client.getId());
        Log.d("LiveSwitch", "Send patientId command");
        textListener.onClientRegistered();

//
    }

    public Future<Object> leaveAsync()
    {
        stopLocalMediaOtoscope();
        stopLocalMediaStethoscope();
//        stopLocalMedia();
        if(this.client != null)
        {
            unRegistering = true;

            // Unregister with the server.
            return this.client.unregister().then(new IAction1<Object>(){
                @Override
                public void invoke(Object o) {
                    textListener.onClientUnregistered();
                    dataChannelConnected = false;
                }
            }).fail(new IAction1<Exception>()
            {
                @Override
                public void invoke(Exception e) {}
            });
        }
        else
        {
            return null;
        }
    }

    public void addPendingRemoteConnections(){
        List<ConnectionInfo> list = getListConnectionInfo();

        for (ConnectionInfo remoteConnectionInfo: list) {
            openSfuDownstreamConnection(remoteConnectionInfo);
        }
    }

    public void joinTheConference(){
        activity.runOnUiThread(()->{
            localMedia.start().then(localMediaObj -> {
                if(UtilityManager.getMWSettings().getLiveSwitchConnectionType().equalsIgnoreCase("MCU")){
                    openMcuConnection();
                }else {
                    openSfuUpstreamConnection();
                    addPendingRemoteConnections();
                }
            }, exceptionObj -> {
            });
        });
    }

    private fm.liveswitch.SfuUpstreamConnection openSfuUpstreamConnection()
    {
        // Create the connection.
        fm.liveswitch.SfuUpstreamConnection connection;

        VideoStream videoStream = null;
        AudioStream audioStream = null;

        if (localMedia.getAudioTrack() != null)
        {
            audioStream = new AudioStream(localMedia);
        }

        if (localMedia.getVideoTrack() != null)
        {
            videoStream = new VideoStream((localMedia));
            if (enableSimulcast) {
                videoStream.setSimulcastMode(SimulcastMode.RtpStreamId);
            }
        }
        connection = conferenceChannel.createSfuUpstreamConnection(audioStream, videoStream);


        sfuUpstreamConnection = connection;

        // Monitor the connection state changes.
        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {
                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    sfuUpstreamConnection = null;

                    logConnectionState(connection, "SFU Upstream");
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    openSfuUpstreamConnection();
                    logConnectionState(connection, "SFU Upstream");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "SFU Upstream");
//                    remoteExamViewModel.notifyThatPatientEnteredTheExamRoom();
                }
            }
        });

        // Open the connection.
        connection.open();

        return connection;
    }

    private fm.liveswitch.McuConnection openMcuConnection()
    {
        // Create remote media to manage incoming media.
        final RemoteMedia remoteMedia = new RemoteMedia(context, enableH264, false, false, aecContext);

        // Add the remote video view to the layout.
        addRemoteViewOnUiThread(remoteMedia);
        final View remoteView = remoteMedia.getView();
        if (remoteView != null) {
            remoteView.setContentDescription("remoteView_" + remoteMedia.getId());
        }

        VideoStream videoStream = new VideoStream(localMedia, remoteMedia);
        AudioStream audioStream = new AudioStream(localMedia, remoteMedia);

        mcuConnection = conferenceChannel.createMcuConnection(audioStream, videoStream);
        mcuConnectionHashMap.put(remoteMedia.getId(), mcuConnection);
//        layoutManager.addRemoteView(remoteMedia.getId(), remoteMedia.getView());
        addRemoteView(remoteMedia);

        updateLayoutMode();
        remoteMediaMaps.put(remoteMedia.getId(), mcuConnection);

        /*
        Embedded TURN servers are used by default.  For more information refer to:
        https://help.frozenmountain.com/docs/liveswitch/server/advanced-topics#TURNintheMediaServer
        */

        // Monitor the connection state changes.
        mcuConnection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {

                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    removeRemoteViewOnUiThread(remoteMedia);
                    mcuConnectionHashMap.remove(remoteMedia.getId());
                    remoteMediaMaps.remove(remoteMedia.getId());
                    logConnectionState(connection, "MCU");
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    logConnectionState(connection, "MCU");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "MCU");
                }
            }
        });

//        layoutManager.addOnLayout((fm.liveswitch.Layout layout) -> {
//            MWLog.e("addOnLayout 1 ");
//            if (this.mcuConnection != null) {
//                if(this.myVideoLayout == null){
//                    MWLog.e("My Video Layout is NULLLLL ");
//                }
//                MWLog.e("addOnLayout 2 ");
//                fm.liveswitch.LayoutUtility.floatLocalPreview(layout, this.myVideoLayout, this.mcuConnection.getId());
////                fm.liveswitch.LayoutUtility.floatLocalPreview(layout, localMedia.getView(), this.mcuConnection.getId());
//            }else{
//                MWLog.e("MCU Connection is NULLLLL ..... ");
//            }
//        });

//        layoutManager.setMode(LayoutMode.FloatLocal);

        //TODO: fix this workaround
        layoutManager.getLocalView().setVisibility(View.INVISIBLE);
//        layoutManager.getLocalView().setTransitionAlpha(0.0f);


        conferenceChannel.addOnMcuVideoLayout((fm.liveswitch.VideoLayout videoLayout) -> {
//            HashMap<String, LayoutFrame> frameHashMap = videoLayout.getFrames();
//
//            for(Map.Entry<String, LayoutFrame> entry : frameHashMap.entrySet()) {
//                String key = entry.getKey();
//                LayoutFrame value = entry.getValue();
//
//
//
//                MWLog.e("Key is " + key + ", Value: " + value.toJson());
//
//                if(value.toJson().contains(userName)){
//                    MWLog.e("Removing LayoutFrame from localVideo");
//                    frameHashMap.remove(entry);
//                    videoLayout.getFrames().remove(entry);
//                }
//            }

//            MWLog.e("userId " + userId + " userName " + userName);

            this.videoLayout = videoLayout;
            if(this.myVideoLayout == null)
                this.myVideoLayout = videoLayout;

            if (layoutManager != null) {
                UtilityManager.currentActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        layoutManager.layout();
                    }
                });
            }
        });



        // Open the connection.
        mcuConnection.open();

        return mcuConnection;
    }

    private fm.liveswitch.SfuDownstreamConnection openSfuDownstreamConnection(final ConnectionInfo remoteConnectionInfo)
    {
        // Create remote media to manage incoming media.
        final RemoteMedia remoteMedia = new RemoteMedia(context, enableH264, false, false, aecContext);

        // Add the remote video view to the layout.
        addRemoteViewOnUiThread(remoteMedia);
        final View remoteView = remoteMedia.getView();
        if (remoteView != null) {
            remoteView.setContentDescription("remoteView_" + remoteMedia.getId());
            videoChatFragmentLayout.registerRemoteContextMenu(remoteView, remoteConnectionInfo.getHasVideo() ? remoteConnectionInfo.getVideoStream().getSendEncodings() : null);
        }

        SfuDownstreamConnection connection;

        VideoStream videoStream = null;
        AudioStream audioStream = null;
        if (remoteConnectionInfo.getHasAudio())
        {
            audioStream = new AudioStream(null, remoteMedia);
        }
        if (remoteConnectionInfo.getHasVideo())
        {
            videoStream = new VideoStream(null, remoteMedia);

            EncodingInfo[] remoteEncodings = remoteConnectionInfo.getVideoStream().getSendEncodings();
            if (remoteEncodings != null && remoteEncodings.length > 1) {
                videoStream.setRemoteEncoding(remoteEncodings[0]);
            }
        }

        connection = conferenceChannel.createSfuDownstreamConnection(remoteConnectionInfo, audioStream, videoStream);

        sfuDownstreamConnections.put(remoteMedia.getId(), connection);
        remoteMediaMaps.put(remoteMedia.getId(), connection);

        /*
        Embedded TURN servers are used by default.  For more information refer to:
        https://help.frozenmountain.com/docs/liveswitch/server/advanced-topics#TURNintheMediaServer
        */

        // Monitor the connection state changes.
        connection.addOnStateChange(new IAction1<ManagedConnection>()
        {
            public void invoke(ManagedConnection connection)
            {
                // Cleanup if the connection closes or fails.
                if (connection.getState() == ConnectionState.Closing || connection.getState() == ConnectionState.Failing)
                {
                    removeRemoteViewOnUiThread(remoteMedia);
                    sfuDownstreamConnections.remove(remoteMedia.getId());
                    remoteMediaMaps.remove(remoteMedia.getId());
                    logConnectionState(connection, "SFU Downstream");
                }
                else if (connection.getState() == ConnectionState.Failed)
                {
                    // Note: no need to close the connection as it's done for us.
                    openSfuDownstreamConnection(remoteConnectionInfo);
                    logConnectionState(connection, "SFU Downstream");
                }
                else if (connection.getState() == ConnectionState.Connected)
                {
                    logConnectionState(connection, "SFU Downstream");

//                    onDoctorJoinedTheSession
                    remoteExamViewModel.onSomeoneJoinedTheSession();
                }
            }
        });

        // Open the connection.
        connection.open();

        return connection;
    }

    public void useNextVideoDevice()
    {
        if (localMedia != null && localMedia.getVideoSource() != null)
        {
            localMedia.changeVideoSourceInput(usingFrontVideoDevice ?
                    ((Camera2Source) localMedia.getVideoSource()).getBackInput() :
                    ((Camera2Source) localMedia.getVideoSource()).getFrontInput());

            usingFrontVideoDevice = !usingFrontVideoDevice;
        }
    }

    public Future<Object> pauseLocalVideo()
    {
        if (!enableScreenShare && localMedia != null)
        {
            VideoSource videoSource = localMedia.getVideoSource();
            if (videoSource != null)
            {
                if (videoSource.getState() == MediaSourceState.Started)
                {
                    return videoSource.stop();
                }
            }
        }
        return Promise.resolveNow();
    }

    public Future<Object> resumeLocalVideo()
    {
        if (localMedia != null)
        {
            VideoSource videoSource = localMedia.getVideoSource();
            if (videoSource != null)
            {
                if (videoSource.getState() == MediaSourceState.Stopped)
                {
                    return videoSource.start();
                }
            }
        }
        return Promise.resolveNow();
    }

    public void sendChatMessage(String message) {
        if (conferenceChannel != null) { // If the registration has not happened then "channel" will be null. So we want to send messages only after registration.
            String cleanMessage = UtilityManager.cleanMessage(message);
            if (cleanMessage.equals(message)) conferenceChannel.sendMessage(message);
            else conferenceChannel.sendMessage("Invalid message...");
        }
    }



    public void sendCommand(String command) {
        if (commandChannel != null) // If the registration has not happened then "channel" will be null. So we want to send messages only after registration.
        {
            commandChannel.sendMessage(command);
        }
    }

    // Do not use this function - does not return Future ("fire and forget")
    public void sendCommandData(String command) {
        if (medwandChannel != null) // If the registration has not happened then "channel" will be null. So we want to send messages only after registration.
        {
            medwandChannel.sendMessage(command);
        }
    }

    // Sends a message and returns a Future for .then() to be called on
    public Future<Object> sendCommandDataFuture(String command) {
        if (medwandChannel != null) return medwandChannel.sendMessage(command);
        else return null;
    }

    public Future<Object> sendAvailabilityCommand(boolean isAvailable, AvailabilityReason availabilityReason) {
        if (commandChannel != null){
            if (availabilityReason == null) return commandChannel.sendMessage("$cmd!Available|" + isAvailable);
            else return commandChannel.sendMessage("$cmd!Available|" + isAvailable + "|" + availabilityReason.getKey());
        }
        else return null;
    }

    private void logConnectionState(ManagedConnection conn, String connectionType)
    {
        String streams = "";
        int streamCount = 0;
        if (conn.getAudioStream() != null)
        {
            streamCount++;
            streams = "audio";
        }
        if (conn.getDataStream() != null)
        {
            if (streams.length() > 0)
            {
                streams += "/";
            }
            streamCount++;
            streams += "data";
        }
        if (conn.getVideoStream() != null)
        {
            if (streams.length() > 0)
            {
                streams += "/";
            }
            streamCount++;
            streams += "video";
        }
        if (streamCount > 1)
        {
            streams += " streams.";
        }
        else
        {
            streams += " stream.";
        }

        if (conn.getState() == ConnectionState.Connected)
            textListener.onReceivedText("System", connectionType + " connection connected with " + streams);

        else if (conn.getState() == ConnectionState.Closing)
            textListener.onReceivedText("System", connectionType + " connection closing for " + streams);

        else if (conn.getState() == ConnectionState.Failing) {
            String eventString = connectionType + " connection failing for " + streams;
            if (conn.getError() != null)
            {
                eventString += conn.getError().getDescription();
            }
            textListener.onReceivedText("System", eventString);
        }
        else if (conn.getState() == ConnectionState.Closed)
            textListener.onReceivedText("System", connectionType + " connection closed for " + streams);

        else if (conn.getState() == ConnectionState.Failed)
            textListener.onReceivedText("System", connectionType + " connection failed for " + streams);
    }


    private IAction0 sendMessageInDataChannels()
    {
        return new IAction0()
        {
            @Override
            public void invoke()
            {
                DataChannel[] channels;
                synchronized(dataChannelLock)
                {
                    channels = dataChannels.toArray(new DataChannel[dataChannels.size()]);
                }
                for (DataChannel channel: channels)
                {
                    channel.sendDataString("Hello world!");
                }
            }
        };
    }

    private DataChannel prepareDataChannel()
    {
        DataChannel dataChannel = new DataChannel("data");
        dataChannel.setOnReceive(new IAction1<DataChannelReceiveArgs>()
        {
            @Override
            public void invoke(DataChannelReceiveArgs dataChannelReceiveArgs)
            {
                if (!dataChannelConnected)
                {
                    if (dataChannelReceiveArgs.getDataString() != null)
                    {
                        textListener.onReceivedText("System", "Data channel connection established. Received test message fromserver: " + dataChannelReceiveArgs.getDataString());
                    }
                    dataChannelConnected = true;
                }
            }
        });
        dataChannel.addOnStateChange(new IAction1<DataChannel>()
        {
            @Override
            public void invoke(DataChannel dataChannel)
            {
                if (dataChannel.getState() == DataChannelState.Connected)
                {
                    if (dataChannelsMessageTimer == null)
                    {
                        dataChannelsMessageTimer = new ManagedTimer(1000, sendMessageInDataChannels() );
                        dataChannelsMessageTimer.start();
                    }
                }
            }
        });
        return dataChannel;
    }

    public void changeSendEncodings(int index) {
        VideoEncodingConfig[] encodings = localMedia.getVideoEncodings();
        encodings[index].setDeactivated(!encodings[index].getDeactivated());
        this.localMedia.setVideoEncodings(encodings);
    }

    public void changeReceiveEncodings(String id, int index) {
        SfuDownstreamConnection connection = sfuDownstreamConnections.get(id.replace("remoteView_", "").trim());
        EncodingInfo[] encodings = connection.getRemoteConnectionInfo().getVideoStream().getSendEncodings();
        if (encodings != null && encodings.length > 1) {
            ConnectionConfig config = connection.getConfig();
            config.setRemoteVideoEncoding(encodings[index]);
            connection.update(config).then(new fm.liveswitch.IAction1<Object>() {
                @Override
                public void invoke(Object o) {}
            }).fail((ex) -> {});
        }
    }

    public void toggleMuteAudio() {
        ConnectionConfig config = null;
        if (sfuUpstreamConnection != null) {
            config = sfuUpstreamConnection.getConfig();
            config.setLocalAudioMuted(!config.getLocalAudioMuted());
            sfuUpstreamConnection.update(config);
        }
        if (mcuConnection != null) {
            config = mcuConnection.getConfig();
            config.setLocalAudioMuted(!config.getLocalAudioMuted());
            mcuConnection.update(config);
        }
        for (PeerConnection peerConnection: peerConnections.values()) {
            config = peerConnection.getConfig();
            config.setLocalAudioMuted(!config.getLocalAudioMuted());
            peerConnection.update(config);
        }
        if (config != null) {
            contextMenuItemFlag.put("MuteAudio", config.getLocalAudioMuted());
        }
    }

    public void toggleMuteVideo() {
        ConnectionConfig config = null;
        if (sfuUpstreamConnection != null) {
            config = sfuUpstreamConnection.getConfig();
            config.setLocalVideoMuted(!config.getLocalVideoMuted());
            sfuUpstreamConnection.update(config);
        }
        if (mcuConnection != null) {
            config = mcuConnection.getConfig();
            config.setLocalVideoMuted(!config.getLocalVideoMuted());
            mcuConnection.update(config);
        }
        for (PeerConnection peerConnection: peerConnections.values()) {
            config = peerConnection.getConfig();
            config.setLocalVideoMuted(!config.getLocalVideoMuted());
            peerConnection.update(config);
        }
        if (config != null) {
            contextMenuItemFlag.put("MuteVideo", config.getLocalVideoMuted());
        }
    }

    public void toggleLocalDisableAudio() {
        ConnectionConfig config = null;
        if (sfuUpstreamConnection != null) {
            config = sfuUpstreamConnection.getConfig();
            config.setLocalAudioDisabled(!config.getLocalAudioDisabled());
            sfuUpstreamConnection.update(config);
        }
        if (mcuConnection != null) {
            config = mcuConnection.getConfig();
            config.setLocalAudioDisabled(!config.getLocalAudioDisabled());
            mcuConnection.update(config);
        }
        for (PeerConnection peerConnection : peerConnections.values()) {
            config = peerConnection.getConfig();
            config.setLocalAudioDisabled(!config.getLocalAudioDisabled());
            peerConnection.update(config);
        }
        if (config != null) {
            contextMenuItemFlag.put("DisableAudio", config.getLocalAudioDisabled());
        }
    }

    public void toggleRemoteDisableAudio(String remoteId) {
        String id = remoteId.replace("remoteView_", "");
        ManagedConnection downStream = remoteMediaMaps.get(id);
        ConnectionConfig config = downStream.getConfig();
        config.setRemoteAudioDisabled(!config.getRemoteAudioDisabled());
        contextMenuItemFlag.put(remoteId+"DisableAudio", config.getRemoteAudioDisabled());
        downStream.update(config);
    }

    public void toggleLocalDisableVideo() {
        ConnectionConfig config = null;
        if (sfuUpstreamConnection != null) {
            config = sfuUpstreamConnection.getConfig();
            config.setLocalVideoDisabled(!config.getLocalVideoDisabled());
            sfuUpstreamConnection.update(config);
        }
        if (mcuConnection != null) {
            config = mcuConnection.getConfig();
            config.setLocalVideoDisabled(!config.getLocalVideoDisabled());
            mcuConnection.update(config);
        }
        for (PeerConnection peerConnection : peerConnections.values()) {
            config = peerConnection.getConfig();
            config.setLocalVideoDisabled(!config.getLocalVideoDisabled());

            peerConnection.update(config);
        }
        if (config != null) {
            contextMenuItemFlag.put("DisableVideo", config.getLocalVideoDisabled());
        }
    }

    public void toggleRemoteDisableVideo(String remoteId) {
        String id = remoteId.replace("remoteView_","");
        ManagedConnection downStream = remoteMediaMaps.get(id);
        ConnectionConfig config = downStream.getConfig();
        config.setRemoteVideoDisabled(!config.getRemoteVideoDisabled());
        contextMenuItemFlag.put(remoteId+"DisableVideo", config.getRemoteVideoDisabled());
        downStream.update(config);
    }

    public void clearContextMenuItemFlag(String id) {
        Iterator<String> iterator = contextMenuItemFlag.keySet().iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            if (key.contains(id)) {
                iterator.remove();
            }
        }
    }

    public interface OnReceivedTextListener
    {
        void onReceivedText(String name, String message);
        void onPeerJoined(String name);
        void onPeerLeft(String name);
        void onClientRegistered();
        void onClientUnregistered();
    }

    public void setExamRoomPatientEntryResponse(ExamRoomPatientEntryResponse examRoomPatientEntryResponse) {
        this.examRoomPatientEntryResponse = examRoomPatientEntryResponse;
        liveSwitch.setChannelId(examRoomPatientEntryResponse.getExamRoom());
        liveSwitch.setUserName(examRoomPatientEntryResponse.getPatientName());
        liveSwitch.gatewayUrl = examRoomPatientEntryResponse.getGatewayUrl();
        liveSwitch.applicationId = examRoomPatientEntryResponse.getApplicationId();
    }

    public MultiCameraClient.ICamera getMwCamera() {
        return this.mwCamera;
    }

    public void setCameraMode(int cameraMode) {
        if(localMediaOtoscope != null)
            localMediaOtoscope.setCameraMode(cameraMode);
    }

    public void setPendingCallBack(View.OnClickListener callback){
        if(localMediaOtoscope != null)
            localMediaOtoscope.setPendingCallBack(callback);
    }

    public void initCameraSelections(){
        localMedia.getVideoSourceInputs().then((SourceInput[] inputs) -> {
            remoteExamViewModel.initCameraSelections(filteringSourceInput(inputs), localMedia.getVideoSource().getInput());
        }).fail(ex -> {
            remoteExamViewModel.initCameraSelections(null, null);
        });
    }

    private SourceInput[] filteringSourceInput(SourceInput[] inputs){
        List<SourceInput> list = new LinkedList<>();
        for (int i = 0; i < inputs.length; i++) {
            boolean exist = false;
            for (int j = 0; j < list.size(); j++) {
                if(list.get(j).toString().equals(inputs[i].toString())){
                    exist = true;
                    break;
                }
            }
            if(!exist)
                list.add(inputs[i]);
        }

        SourceInput[] sourceInputs = new SourceInput[list.size()];
        for (int i = 0; i < list.size(); i++) {
            sourceInputs[i] = list.get(i);
        }

        return sourceInputs;
    }

    public void changeCamera(SourceInput sourceInput) {
        try{
            localMedia.changeVideoSourceInput(sourceInput);
        }catch (Exception ex){}
    }

    public void updateCamera() {
        try{
            localMedia.getVideoSourceInputs().then((SourceInput[] inputs) -> {
                remoteExamViewModel.initCameraSelections(filteringSourceInput(inputs), localMedia.getVideoSource().getInput());
                for (int i = 0; i < inputs.length; i++) {
                    if(inputs[i].getId().equals(localMedia.getVideoSourceInput().getId())) {
                        localMedia.changeVideoSourceInput(inputs[i]);
                        return;
                    }
                }

            });
        }catch (Exception ex){}
    }

    public void muteLocalMediaMic(boolean muteMic){
//        if(localMedia != null)
//        localMedia.setAudioMuted(muteMic);

        if (sfuUpstreamConnection != null) {
            if(sfuDownstreamConnections.entrySet() == null || sfuDownstreamConnections.entrySet().size() <= 0) return;
            ConnectionConfig config = sfuUpstreamConnection.getConfig();
            config.setLocalAudioDisabled(muteMic);
            sfuUpstreamConnection.update(config);


//            for (Map.Entry<String, SfuDownstreamConnection> entry: sfuDownstreamConnections.entrySet()) {
//                String key = entry.getKey();
//                SfuDownstreamConnection value = entry.getValue();
//
//                ConnectionConfig config = value.getConfig();
//                config.setLocalAudioDisabled(muteMic);
//                value.update(config);
//            }

        }else{
            if(this.mcuConnection != null) {
                ConnectionConfig config = mcuConnection.getConfig();
                config.setLocalAudioDisabled(muteMic);
                mcuConnection.update(config);
            }
        }
    }

    public void muteLocalMediaSpeaker(boolean muteSpeaker){
//        if(localMedia != null)
//        localMedia.setAudioMuted(muteMic);

//        ServerConnection serverConnection = sfuUpstreamConnection;

        if(this.mcuConnection != null) {
            ConnectionConfig config = this.mcuConnection.getConfig();
            config.setRemoteAudioDisabled(muteSpeaker);
            this.mcuConnection.update(config);
        }else{
            for (Map.Entry<String, SfuDownstreamConnection> entry: sfuDownstreamConnections.entrySet()) {
                String key = entry.getKey();
                SfuDownstreamConnection value = entry.getValue();

                ConnectionConfig config = value.getConfig();
                config.setRemoteAudioDisabled(muteSpeaker);
                value.update(config);
            }
        }



//        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
//
//        if(muteSpeaker){
//            audioManager.adjustVolume(AudioManager.ADJUST_MUTE, AudioManager.FLAG_REMOVE_SOUND_AND_VIBRATE);
//        }else{
//            audioManager.adjustVolume(AudioManager.ADJUST_UNMUTE, AudioManager.FLAG_PLAY_SOUND);
//        }

    }

    public void updateLayoutMode(){
        if(layoutManager != null) {
            if (layoutManager.getRemoteViews().size() < 2) {
                layoutManager.setMode(LayoutMode.FloatLocal);
            }
            else {
                layoutManager.setMode(LayoutMode.Inline);
            }
            activity.runOnUiThread(()->{
                if(layoutManager != null)
                    layoutManager.layout();
            });
        }
    }

    public void muteLocalMediaCamera(boolean muteCamera){
        if(localMedia != null)
            localMedia.setVideoMuted(muteCamera);

        layoutManager.getLocalView().setAlpha(muteCamera ? 0 : 1.0f);

//        localMedia.getVideoSource().setMuted(muteCamera);

//        if (sfuUpstreamConnection != null) {
//            ConnectionConfig config = sfuUpstreamConnection.getConfig();
//            //config.setLocalVideoDisabled(muteCamera);
//            config.setLocalVideoMuted(muteCamera);
//            sfuUpstreamConnection.update(config);
//        }

    }

    public void muteStethoscope(boolean mute){
        muteLocalMediaMic(!mute);

        videoChatFragmentLayout.onMutedStethoscope(mute);

        if(localMediaStethoscope == null) return;

        localMediaStethoscope.setAudioMuted(mute);

        if(!mute){
            CustomAudioSourcePhone customAudioSourcePhone = (CustomAudioSourcePhone)localMedia.getAudioSource();
            if(customAudioSourcePhone != null) {
                customAudioSourcePhone.customStartStopRecording(false);

//                AudioSourceStethoscope audioSourceStethoscope = (AudioSourceStethoscope) localMediaStethoscope.getAudioSource();
//                audioSourceStethoscope.customStartStopRecording(true);

//                muteLocalMediaMic(false);
            }
        }else{
//            AudioSourceStethoscope audioSourceStethoscope = (AudioSourceStethoscope)localMediaStethoscope.getAudioSource();
//            audioSourceStethoscope.customStartStopRecording(false);

            CustomAudioSourcePhone customAudioSourcePhone = (CustomAudioSourcePhone)localMedia.getAudioSource();
            if(customAudioSourcePhone != null) {
                customAudioSourcePhone.customStartStopRecording(true);
            }

//            muteLocalMediaMic(false);
        }

        enableSpeaker(true);
    }

    public void onMaxAmplitudeChange(double amplitude) {
        if(remoteExamViewModel != null)
            remoteExamViewModel.onMaxAmplitudeChange(amplitude);
    }

    public void enableSpeaker(boolean enableSpeaker){
        AudioManager audioManager = (AudioManager)this.context.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        audioManager.setMode(AudioManager.MODE_IN_CALL);
        // Removed below to have conference audio through bluetooth on exam entry 12/15/2023
//        if(!audioManager.isWiredHeadsetOn() && !audioManager.isBluetoothScoOn()) {
//            audioManager.setSpeakerphoneOn(true);
//        }else {
//            audioManager.setSpeakerphoneOn(false);
//        }
    }

    public void turnOffOtoscopeCamera(boolean turnOff) {
        if(localMediaOtoscope != null){
            localMediaOtoscope.setVideoMuted(turnOff);
        }
    }

    private File currentRecordFile;

    public void startRecordStethoscope(File recordPath) throws Exception {
        if(localMediaStethoscope == null || localMediaStethoscope.getAudioSource() == null) return;

//        AudioSourceStethoscope audioSourceStethoscope = (AudioSourceStethoscope) localMediaStethoscope.getAudioSource();
//        audioSourceStethoscope.startRecordingStethoscope(recordPath);
        currentRecordFile = recordPath;
    }

    public void stopRecordingStethoscope(MWRecord<String> recordStethoscope) {
        if(localMediaStethoscope == null || localMediaStethoscope.getAudioSource() == null) return;
//        AudioSourceStethoscope audioSourceStethoscope = (AudioSourceStethoscope) localMediaStethoscope.getAudioSource();
//        audioSourceStethoscope.stopRecordingStethoscope();

//        if(currentRecordFile != null){
//            String command = "$status!" + context.getString(R.string.state_connected) + " - <FILTER>|false";
//            String filterName = UtilityManager.medWandCommV2.ActiveFilter.name();
//            if(filterName.equalsIgnoreCase("bowel"))
//                filterName = "Abdomen";
//            command = command.replaceAll("<FILTER>", filterName);
//            String commandFinal = command;
//            FFmpegKitHelper.convert(currentRecordFile.getAbsolutePath(), fFmpegSession -> {
//                currentRecordFile = null;
//                sendCommandData(commandFinal);
//                SystemClock.sleep(1000);
//                sendCommand("$cmd!ACK|RecordStop|<" + recordStethoscope.getId() + "," + recordStethoscope.getName().replace("Stethoscope ", "") + ">");
//                remoteExamViewModel.savingComplete();
//            });
//        }
    }

    public List<ConnectionInfo> getListConnectionInfo() {
        if(listConnectionInfo == null)
            listConnectionInfo = new LinkedList<>();
        return listConnectionInfo;
    }

    public LayoutManager getLayoutManager() {
        return layoutManager;
    }

    public void updateFullScreenLayoutManager(ViewGroup view) {
        layoutManagerFullscreen = new LayoutManager(view);
        ((ViewGroup)(layoutManager.getLocalView().getParent())).removeView(layoutManager.getLocalView());
        layoutManagerFullscreen.setLocalView((View)localMedia.getView());
        String[] remoteViewsIds = layoutManager.getRemoteViewIds();
        for (int i = 0; i < remoteViewsIds.length; i++) {
            View remoteView = layoutManager.getRemoteView(remoteViewsIds[i]);
            layoutManager.removeRemoteView(remoteViewsIds[i]);
            updateLayoutMode();
            layoutManagerFullscreen.addRemoteView(remoteViewsIds[i], remoteView);
            remoteView.refreshDrawableState();
            remoteView.requestLayout();
            remoteView.invalidate();
        }
        updateCamera();
    }

    public void destroyFullscreenLayoutManager(){
        if (layoutManagerFullscreen != null)
        {
            ((ViewGroup)(layoutManagerFullscreen.getLocalView().getParent())).removeView(layoutManagerFullscreen.getLocalView());
            layoutManager.setLocalView((View)localMedia.getView());
            String[] remoteViewsIds = layoutManagerFullscreen.getRemoteViewIds();
            for (int i = 0; i < remoteViewsIds.length; i++) {
                View remoteView = layoutManagerFullscreen.getRemoteView(remoteViewsIds[i]);
                layoutManagerFullscreen.removeRemoteView(remoteViewsIds[i]);
                layoutManager.addRemoteView(remoteViewsIds[i], remoteView);
                updateLayoutMode();
                remoteView.refreshDrawableState();
                remoteView.requestLayout();
                remoteView.invalidate();
            }

            updateCamera();

            layoutManagerFullscreen.removeRemoteViews();
            layoutManagerFullscreen.unsetLocalView();
            layoutManagerFullscreen = null;
        }
    }

//    public void setMedWandCommV2(mw.medwandcomm.Controller medWandCommV2) {
//        this.medWandCommV2 = medWandCommV2;
//    }

    public void setMwCamera(MultiCameraClient.ICamera mwCamera) {
        this.mwCamera = mwCamera;
    }
    public void setMWCameraInterfaces(List<BaseCameraFragment.MWCameraInterface> mwCameraInterfaces) {
        this.mwCameraInerfaces = mwCameraInterfaces;
    }
    public void setMwStethoscopeInterfaces(List<IMWStethoscope> stethoscopeInterfaces) {
        this.stethoscopeInterfaces = stethoscopeInterfaces;
    }
}
