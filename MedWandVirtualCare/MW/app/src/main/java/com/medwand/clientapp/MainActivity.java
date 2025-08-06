package com.medwand.clientapp;

import android.content.*;
import android.content.res.Resources;
import android.hardware.usb.UsbManager;
import android.util.Log;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavGraph;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;

import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.firmware.FirmwareUpdateDialog;
import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.LaunchOnView;
import com.medwand.clientapp.model.MedWandEnvironment;
import com.medwand.clientapp.ui.fragments.BasicFragment;
import com.medwand.clientapp.ui.fragments.summary.SummaryFragment;
import com.medwand.clientapp.ui.fragments.sensors.SelfExamFragment;
import com.medwand.clientapp.ui.fragments.summary.CameraFullScreenRecordFragment;
import com.medwand.clientapp.ui.fragments.summary.QtMedicalFullScreenRecordFragment;
import com.medwand.clientapp.ui.fragments.LandingFragment;
import com.medwand.clientapp.ui.fragments.remoteexam.ContainerRemoteExamFragment;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.MWUncaughtExceptionHandler;
import com.medwand.clientapp.utility.MedWandCommLicense;
import com.medwand.clientapp.utility.UtilityManager;

import java.io.File;
import java.io.InputStream;
import java.util.Locale;

import mw.medwandcomm.*;

public class MainActivity extends AppCompatActivity implements NavController.OnDestinationChangedListener, NavigationView.OnNavigationItemSelectedListener, IMedWandListener {

    private Toolbar toolbar;
    private NavController navController;

    private ImageView imageViewLogo;

    private boolean justCreated;
    private MedWandViewModel medWandViewModel;

    private LaunchOnView launchOnView = LaunchOnView.LOGIN;
    private boolean checkFirmware;
    private boolean isMedWandPluggedIn;

    private static final long DELETE_LOG_TIME = 172800000; // 48 hours in millis

    private AppUpdateManager appUpdateManager;
    private ActivityResultLauncher<IntentSenderRequest> activityResultLauncher;

    public MedWandSession medWandSession;

    private FirmwareUpdateDialog firmwareUpdateDialog = null;
    public final BroadcastReceiver medWandAttachStateBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            medWandSession.handleMedWandAttachEvent(intent);
        }
    };

    private final MainActivity mainActivity = this;
    private final MedWandSession.MedWandSessionFirmwareInterface medWandSessionFirmwareInterface = new MedWandSession.MedWandSessionFirmwareInterface() {
        @Override
        public void showFirmwareUpdate() {
            Log.d("MainActivity", "Called startFirmwareUpdate");
            firmwareUpdateDialog = new FirmwareUpdateDialog(mainActivity);
            firmwareUpdateDialog.show(mainActivity.getSupportFragmentManager(), "firmwareUpdateDialog");
        }

        @Override
        public void onProgressUpdate(UpdaterStatus updaterStatus, int i) {/* ignored */}

        @Override
        public void onFirmwareUpdateComplete() {/* ignored */}

        @Override
        public void onMedWandDetached() {/* ignored */}

        @Override
        public void onMedWandAttached() {/* ignored */}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getResources().getBoolean(R.bool.isPhone)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } else
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check for in-app update
        appUpdateManager = AppUpdateManagerFactory.create(this);
        activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartIntentSenderForResult(), result -> {
            if (result.getResultCode() != RESULT_OK) {
                // Handle update is cancelled or fails
            }
        });
        checkForInAppUpdate();

        // Register
        IntentFilter intentFilter = new IntentFilter(UsbManager.ACTION_USB_DEVICE_DETACHED);
        intentFilter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        registerReceiver(medWandAttachStateBroadcastReceiver, intentFilter);

        // Enforce English language and LTR
        Locale locale = new Locale("en");
        Locale.setDefault(locale);
        Resources res = getResources();
        Configuration config = new Configuration(res.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        res.updateConfiguration(config, res.getDisplayMetrics());

        medWandViewModel = new ViewModelProvider(this).get(MedWandViewModel.class);
        boolean isDebuggable =  ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0);
        medWandViewModel.createMWLogInstance(getContentResolver(), getCacheDir(), isDebuggable);

        MWUncaughtExceptionHandler mwUncaughtExceptionHandler = new MWUncaughtExceptionHandler(medWandViewModel);
        Thread.setDefaultUncaughtExceptionHandler(mwUncaughtExceptionHandler);

        //clearActivityCache();
        //clearOldLogsFiles();
        medWandViewModel.getMWLogInstance().flushAndExport();

        UtilityManager.currentActivity = this;

        //MedWand Session
        medWandSession = new MedWandSession(this);
        medWandSession.registerMedWandSessionFirmwareInterface(medWandSessionFirmwareInterface);
        //checkFirmware = false;
        isMedWandPluggedIn = UtilityManager.isMedWandDevicePluggedIn(this);
//        if (isMedWandPluggedIn) checkFirmware = true;
//        else {
//            if (UtilityManager.shouldWeRequestPlugInMedWandDevice()) checkFirmware = true;
//        }
        //if (UtilityManager.firmwareUpdateFileExist()) checkFirmware = true;
//        boolean isExamRecovery = getIntent().getBooleanExtra(Constants.INTENT_EXTRA_EXAM_RECOVERY, false);
//        boolean isOfflineMode = getIntent().getBooleanExtra(Constants.INTENT_EXTRA_OFFLINE_MODE, false);
//        if (isExamRecovery || isOfflineMode) checkFirmware = false;

        imageViewLogo = findViewById(R.id.imageViewLogo);

//        bottomNavigationView = findViewById(R.id.nav_view);

        MedWandApplication.getInstance().getMedWandComponent().inject(MainActivity.this);

//        setupNavigation();

        UtilityManager.openDrawer = true;
        UtilityManager.processedDeepLink = false;
        UtilityManager.currentDeepLink = null;

        justCreated = true;

        medWandViewModel.getPccSessionToken().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String token) {
                UtilityManager.examType = ExamType.PCC_EXAM;
                if (token == null || token.isEmpty()) return;
//                if (checkFirmware == true) {
//                    NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
//                    if (navHostFragment != null) {
//                        Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
//                        boolean isLoginFragment = currentFragment instanceof LandingFragment;
//                        boolean isSelfExamFragment = currentFragment instanceof SelfExamFragment;
//                        boolean isSelfExamRecordFragment = currentFragment instanceof SummaryFragment;
//                        if ((isLoginFragment || isSelfExamFragment || isSelfExamRecordFragment) && UtilityManager.examType == ExamType.PCC_EXAM) {
//                            notifyUiAboutDeepLinkToken(token);
//                        }
//                    }
//                    return;
//                }
                notifyUiAboutDeepLinkToken(token);
            }
        });
    }

    public void checkForInAppUpdate() {
        Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            // Days since the update became available on the Google Play store
            Integer stalenessDays = appUpdateInfo.clientVersionStalenessDays();
            // Check if update is allowed
            boolean isUpdateAllowed = appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE);
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && isUpdateAllowed) {
                // Navigate to screen that requires user to update
                navController.navigate(NavGraphDirections.actionRequireUpdateFragment());
                // request the update
                AppUpdateOptions appUpdateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build();
                appUpdateManager.startUpdateFlowForResult(appUpdateInfo, activityResultLauncher, appUpdateOptions);
            }
        });
        appUpdateInfoTask.addOnFailureListener(e -> {
            Log.d("MainActivity", "Failed to get app update");
        });
    }

    public void clearActivityCache() {
        File cacheDir = this.getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files == null) return;
        for (File file : files) {
            String fileMessage = file.getName();
            try {
                boolean isDeleted = file.delete();
                if (isDeleted) fileMessage += " successfully deleted";
                else fileMessage += " not deleted";
                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", fileMessage);
            } catch (SecurityException securityException) {
                medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(securityException), fileMessage);
            }
        }
    }

//    public void handleRestartApp(boolean isRecovery) {
//        ComponentName componentName = getPackageManager().getLaunchIntentForPackage(getPackageName()).getComponent();
//        Intent intent = Intent.makeRestartActivityTask(componentName);
//        intent.setPackage(getPackageName());
//        //intent.setData(getIntent().getData());
//        intent.setData(medWandViewModel.intentDataUri);
//        intent.putExtras(getIntent());
//        intent.putExtra(Constants.INTENT_EXTRA_EXAM_RECOVERY, isRecovery);
//        intent.putExtra(Constants.INTENT_EXTRA_OFFLINE_MODE, UtilityManager.examType == ExamType.OFFLINE);
//        startActivity(intent);
//        Runtime.getRuntime().exit(0);
//    }

//    private void clearOldLogsFiles() {
//        medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", "");
//        try {
//            File destinationFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
//            File exportDirectory = new File(destinationFolder + "/MedWand/");
//            if (!exportDirectory.canWrite()) return;
//            File[] files = exportDirectory.listFiles();
//            if (files == null) return;
//            for (File file : files) {
//                String fileMessage = file.getName();
//                if (!fileMessage.contains(".log")) return;
//                if (System.currentTimeMillis() - file.lastModified() <= DELETE_LOG_TIME) continue;
//
//                boolean isDeleted = file.delete();
//                if (isDeleted) fileMessage += " successfully deleted";
//                else fileMessage += " not deleted";
//                medWandViewModel.getMWLogInstance().verbose(UtilityManager.getCurrentMethodName(), "", fileMessage);
//            }
//        } catch (Exception e){
//            medWandViewModel.getMWLogInstance().error(UtilityManager.getCurrentMethodName(), UtilityManager.stringify(e), e.getMessage());
//        }
//    }

    public void processDeepLink(Intent intent) {
        // We always come here when the app is launched
        // If we are recovering then set any values in UtilityManager that don't come from the Intent
//        boolean examRecoveryFlag = intent.getBooleanExtra(Constants.INTENT_EXTRA_EXAM_RECOVERY, false);
//        if (examRecoveryFlag) UtilityManager.initUtilityManagerValuesFromCache();
        // If we are NOT recovering then clear the cache of any saved data to prevent leaks
        //else UtilityManager.clearExamRecoveryCache();
        UtilityManager.clearExamRecoveryCache();
        // Always clear the recovery flag - fixes bug with starting online exam with backgrounded training mode exam
        //intent.putExtra(Constants.INTENT_EXTRA_EXAM_RECOVERY, false);
        // Set the Activity's intent to the intent passed in here
        // Ensures that new exams won't be using an old exams intent
        setIntent(intent);

        if (intent == null || intent.getAction() == null || intent.getData() == null) {
            return;
        }
        // Keeping this in MedWandViewModel because backgrounding the app clears intent.data causing bug in exam recovery
        medWandViewModel.intentDataUri = intent.getData();

        UtilityManager.enableMedWandApp = true;
        String action = intent.getAction();
//        String data = intent.getDataString();
        Uri data = intent.getData();
        String token = data.getQueryParameter("token");


        String platform = data.getQueryParameter("platform");
        if (platform == null || platform.isEmpty()) {
            UtilityManager.MEDWAND_API_HOST = "";
            UtilityManager.closeAppAndKillProcess(this);
        } else {
            if (platform.endsWith(Constants.MEDWAND_API_EXT_DEV))
                UtilityManager.MEDWAND_API_HOST = Constants.MEDWAND_API_BASE + Constants.MEDWAND_API_EXT_DEV;

            else if (platform.endsWith(Constants.MEDWAND_API_EXT_SANDBOX))
                UtilityManager.MEDWAND_API_HOST = Constants.MEDWAND_API_BASE + Constants.MEDWAND_API_EXT_SANDBOX;

            else if (platform.endsWith(Constants.MEDWAND_API_EXT_PROD))
                UtilityManager.MEDWAND_API_HOST = Constants.MEDWAND_API_BASE + Constants.MEDWAND_API_EXT_PROD;

            else {
                UtilityManager.MEDWAND_API_HOST = "";
                UtilityManager.closeAppAndKillProcess(this);
            }
        }


        String mode = data.getQueryParameter("mode");
        if (mode != null && !mode.isEmpty() && mode.equalsIgnoreCase("firmware")) {
            launchOnView = LaunchOnView.LOGIN;
            //checkFirmware = true;
            medWandSession.isFirmwareTest = true;
            UtilityManager.enableMedWandApp = false;
            updateMedWandEnvironment(platform);
            return;
        } else if (token == null || token.isEmpty()) {
            String sessionToken = data.getQueryParameter("session");

            sessionToken = sessionToken.replaceAll(" ", "+");

            if (sessionToken != null && !sessionToken.isEmpty()) {
                updateMedWandEnvironment(platform);

                token = medWandViewModel.decriptSessionInfoForPCC(sessionToken);

//                if(token == null || token.isEmpty()) return;
//
//                MWLog.e("Token received for PCC after decryption is " + token);
//                UtilityManager.examType = ExamType.PCC_EXAM;
//                updateMedWandEnvironment(data.getHost());
//
//                notifyUiAboutDeepLinkToken(token);

                launchOnView = LaunchOnView.PCC_FACILITY;
            }

            return;
        }

        UtilityManager.currentDeepLink = token;

        updateMedWandEnvironment(platform);

        notifyUiAboutDeepLinkToken(token);

        launchOnView = LaunchOnView.REMOTE_EXAM;
    }

    public void updateMedWandEnvironment(String url) {
        if (url.endsWith(Constants.MEDWAND_API_EXT_DEV))
            UtilityManager.medWandEnvironment = MedWandEnvironment.DEVELOPMENT;
        else if (url.endsWith(Constants.MEDWAND_API_EXT_SANDBOX))
            UtilityManager.medWandEnvironment = MedWandEnvironment.SANDBOX;
        else if (url.endsWith(Constants.MEDWAND_API_EXT_PROD))
            UtilityManager.medWandEnvironment = MedWandEnvironment.PRODUCTION;
        else UtilityManager.closeAppAndKillProcess(this);
    }

    public void notifyUiAboutDeepLinkToken(String token) {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
        if (navHostFragment != null) {
            if (navHostFragment.getChildFragmentManager().getFragments() == null || navHostFragment.getChildFragmentManager().getFragments().size() == 0)
                return;
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment != null) {

                if (currentFragment instanceof BasicFragment) {
                    ((BasicFragment) currentFragment).onNewDeepLinkToken(token);
                }
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // We're coming in from a new deep link, set processedDeepLink to false
        // Fixes bug where user can't enter new online exam with a running online exam in the background
        UtilityManager.processedDeepLink = false;
        processDeepLink(intent);
    }

    public void openDrawer() {
//        drawerLayout.open();
    }

    private void setupNavigation() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

//        drawerLayout = findViewById(R.id.drawer_layout);
//        navigationView = findViewById(R.id.navigationView);

        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
//        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(R.id.navigation_home, R.id.navigation_records, R.id.navigation_discover, R.id.navigation_profile).build();

        navController = Navigation.findNavController(this, R.id.nav_host_fragment);

        //Below lines for testing purpose only
//        UtilityManager.MEDWAND_API_HOST = "https://api.medwand.dev";
//        updateMedWandEnvironment(UtilityManager.MEDWAND_API_HOST);

        NavGraph navGraph = navController.getNavInflater().inflate(R.navigation.nav_graph);
//        if (checkFirmware) {
//            navGraph.setStartDestination(R.id.firmwareCheckFragment);
//        } else {
            switch (launchOnView) {
                case LOGIN:
                    navGraph.setStartDestination(R.id.landingFragment);
                    break;
                case REMOTE_EXAM:
                    navGraph.setStartDestination(R.id.remoteExamWelcomeScreen);
                    break;
                case PCC_FACILITY:
                    navGraph.setStartDestination(R.id.searchFacilityFragment);
                    break;
            }
        //}

        navController.setGraph(navGraph);

        NavigationUI.setupActionBarWithNavController(this, navController);
//        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
//        NavigationUI.setupWithNavController(bottomNavigationView, navController);
//        navController.getGraph().setStartDestination(R.id.searchFacilityFragment);


        navController.addOnDestinationChangedListener(this);

//        navigationView.setNavigationItemSelectedListener(this);

//        actionBarDrawerToggle = new ActionBarDrawerToggle( this, drawerLayout, toolbar, 0, 0);
//        drawerLayout.addDrawerListener(actionBarDrawerToggle);
//        actionBarDrawerToggle.syncState();

//        initDrawerButton();

//        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

//        NavHostFragment navHostFragment = (NavnavigationViewHostFragment)getSupportFragmentManager().getPrimaryNavigationFragment();
//        Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
//        currentFragment.setToken()

    }

    @Override
    public void onDestinationChanged(@NonNull NavController controller, @NonNull NavDestination destination, @Nullable Bundle arguments) {
        toolbar.setVisibility(View.GONE);

        //summaryFragmentImageViewLogo(destination.getId() != R.id.oldSummaryFragment);
//        if(destination.getId() == R.id.selfExamFragment)
//            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
//        else
//            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
    }

    public void showImageViewLogo(boolean show) {
//        if(show)
//            imageViewLogo.setVisibility(View.VISIBLE);
//        else
//            imageViewLogo.setVisibility(View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (processOnBack())
            return navController.navigateUp();
        return false;
    }

    public boolean processOnBack() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
        if (navHostFragment != null) {
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment != null) {

                if (currentFragment instanceof LandingFragment) {
//                    medWandCommV2.Dispose();
                    return true;
                }

//                if(currentFragment instanceof SelfExamRecordFragment) {
//                    ((SelfExamRecordFragment) currentFragment).cleanExam();
//                    return true;
//                }else
                if (currentFragment instanceof SelfExamFragment) {
                    ((SelfExamFragment) currentFragment).onEndSelfExam(navController);
                    return false;
                } else {
                }
                return true;
            }
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
        if (navHostFragment != null) {
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment != null) {
                if (currentFragment instanceof SummaryFragment || currentFragment instanceof QtMedicalFullScreenRecordFragment || currentFragment instanceof CameraFullScreenRecordFragment) {
                    if (processOnBack())
                        super.onBackPressed();
                }
            }
        }
        return;
//        if(processOnBack())
//            super.onBackPressed();
    }

    public Toolbar getToolbar() {
        return toolbar;
    }

//    public BottomNavigationView getBottomNavigationView() {
//        return bottomNavigationView;
//    }


    @Override
    protected void onPause() {
        super.onPause();
//        medWandCommV2.OnPause();
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(medWandAttachStateBroadcastReceiver);
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();

        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                AppUpdateOptions appUpdateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build();
                appUpdateManager.startUpdateFlowForResult(appUpdateInfo, activityResultLauncher, appUpdateOptions);
            }
        });

        UtilityManager.updateVolumeControlPreferene(MainActivity.this);

        if (justCreated) {
            processDeepLink(getIntent());
            setupNavigation();
        }

        justCreated = false;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        return false;
    }

    @SuppressLint("RestrictedApi")
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
//        MenuInflater inflater = getMenuInflater();
//        inflater.inflate(R.menu.home_menu,menu);
//
//        optionMenu = menu;
//
//        if(menu instanceof MenuBuilder){
//
//            MenuBuilder menuBuilder = (MenuBuilder) menu;
//            menuBuilder.setOptionalIconsVisible(true);
//        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//        drawerLayout.closeDrawers();
        int id = item.getItemId();

        SelfExamFragment selfExamFragment = null;
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
        if (navHostFragment != null) {
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment != null) {
                if (currentFragment instanceof SelfExamFragment) {
                    selfExamFragment = ((SelfExamFragment) currentFragment);
                }
            }
        }

        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().getPrimaryNavigationFragment();
        if (navHostFragment != null) {
            Fragment currentFragment = navHostFragment.getChildFragmentManager().getFragments().get(0);
            if (currentFragment != null) {
                if (currentFragment instanceof ContainerRemoteExamFragment) {
                    ((ContainerRemoteExamFragment) currentFragment).onKeyPressed(keyCode);
                }
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void finishAndRemoveTask() {
        medWandViewModel.getMWLogInstance().flushAndExport();
        super.finishAndRemoveTask();
    }

//    public boolean connectToMedWandDevice() {
//
//        try {
//            if (UtilityManager.medWandCommV2 == null) {
//                Intent intent = new Intent(this, MainActivity.class);
//                intent.setPackage(getApplicationContext().getPackageName());
//                UtilityManager.medWandCommV2 = new Controller(new MedWandCommLicense(), false, false, this, intent);
//                addMedWandEventListener();
//
//                UtilityManager.medWandCommV2.Connect();
//            } else {
//                if (UtilityManager.medWandCommV2.Status == null || UtilityManager.medWandCommV2.Status == MedWandStatus.NotFound || UtilityManager.medWandCommV2.Status == MedWandStatus.NotReady)
//                    UtilityManager.medWandCommV2.Connect();
//                else return true;
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//
//        return false;
//    }

//    public void addMedWandEventListener() {
//        if (UtilityManager.medWandCommV2 != null)
//            UtilityManager.medWandCommV2.AddEventListener(this);
//    }

//    public void removeMedWandEventListener() {
//        if (UtilityManager.medWandCommV2 != null)
//            UtilityManager.medWandCommV2.RemoveEventListener(this);
//    }

    @Override
    public void DeviceErrorReceived(Exception e) {

    }

    @Override
    public void ReadingReceived(MedWandReading medWandReading) {

    }

    @Override
    public void StatusChanged(MedWandStatus medWandStatus) {
//        if (medWandStatus == MedWandStatus.Ready) {
//            runOnUiThread(() -> {
//                runApiFirmwareCheck();
//                removeMedWandEventListener();
//            });
//
//        }
    }

    @Override
    public void OnDeviceAttached() {

    }

    @Override
    public void OnDeviceDetached() {

    }

    @Override
    public void OnPermissionChanged(boolean b) {

    }

    @Override
    public void OnRequestedPermission() {

    }

    public void runApiFirmwareCheck() {
    }

    public NavController getNavController() {
        return navController;
    }

    public LaunchOnView getLaunchOnView() {
        return launchOnView;
    }

    public InputStream getFirmwareInputStream() { return getResources().openRawResource(R.raw.local_firmware_update); }

}
