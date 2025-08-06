package com.medwand.clientapp.utility;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import com.medwand.clientapp.data.MedWandViewModel;
import com.medwand.clientapp.model.request.CreateSingleLogEntryCommand;
import com.medwand.clientapp.model.MedWandEnvironment;

import java.io.*;
import java.util.ArrayList;
import java.util.Calendar;

public class MWLog {

    private MedWandViewModel medWandViewModel;
    private final String SOURCE = "ANDR";
    private final String SAVE_LOG_TAG = "SAVE_LOG";
    private boolean isDebuggable = false;
    private final ContentResolver contentResolver;
    private final File cacheDir;
    private ArrayList<CreateSingleLogEntryCommand> createSingleLogEntryCommandList;

    public MWLog(MedWandViewModel medWandViewModel, ContentResolver contentResolver, File cacheDir, boolean isDebuggable) {
        this.medWandViewModel = medWandViewModel;
        this.contentResolver = contentResolver;
        this.cacheDir = cacheDir;
        this.isDebuggable = isDebuggable;
        createSingleLogEntryCommandList = new ArrayList<>();
    }

    public void verbose(String method, String object, String information) {
        if (UtilityManager.medWandEnvironment != MedWandEnvironment.DEVELOPMENT) return;
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.VERBOSE.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.v(SOURCE, log);
    }

    public void debug(String method, String object, String information) {
        if (UtilityManager.medWandEnvironment != MedWandEnvironment.DEVELOPMENT) return;
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.DEBUG.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.d(SOURCE, log);
    }

    public void info(String method, String object, String information) {
        // Only log important events with "info" logging will appear in Sandbox and Production
        //if (UtilityManager.medWandEnvironment == MedWandEnvironment.PRODUCTION) return;
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.INFO.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.i(SOURCE, log);
    }

    public void warn(String method, String object, String information) {
        if (UtilityManager.medWandEnvironment == MedWandEnvironment.PRODUCTION) return;
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.WARN.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.w(SOURCE, log);
    }

    public void command(String method, String object, String information) {
        if (UtilityManager.medWandEnvironment == MedWandEnvironment.PRODUCTION) return;
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.COMMAND.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.d(SOURCE, log);
    }

    public void error(String method, String object, String information) {
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.ERROR.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.e(SOURCE, log);
    }

    public void fatal(String method, String object, String information) {
        String examId = getExamId();
        String occuredDateUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
        CreateSingleLogEntryCommand createSingleLogEntryCommand = new CreateSingleLogEntryCommand(CreateSingleLogEntryCommand.Level.FATAL.getString(), SOURCE, method, object, information, examId, occuredDateUtc);
        addLog(createSingleLogEntryCommand);
        String log = createSingleLogEntryCommand.generateLogString();
        if (isDebuggable) Log.e(SOURCE, log);
    }

    public void logDeviceAndVersionInfo(String locale, String currentMethod) {
        info(currentMethod, UtilityManager.stringify(new DeviceAndVersionInfo(locale)), "");
    }

    private void addLog(CreateSingleLogEntryCommand createSingleLogEntryCommand) {
        createSingleLogEntryCommandList.add(createSingleLogEntryCommand);
        if (createSingleLogEntryCommandList.size() >= 30) flush();
    }

    private class DeviceAndVersionInfo {
        private DeviceAndVersionInfo(String languageTag) {
            this.languageTag = languageTag;
        }

        String medWandSoftwareVersion = UtilityManager.getMedWandVersionName();
        String medWandFirmwareVersion = getMedWandFirmwareVersion();
        String languageTag = "";
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String brand = Build.BRAND;
        String board = Build.BOARD;
        int androidSDK = Build.VERSION.SDK_INT;
        String incremental = Build.VERSION.INCREMENTAL;
        String id = Build.ID;
        String[] supportedAbis = Build.SUPPORTED_ABIS;
    }

    public void logStartExam(String currentMethod) {
        verbose(currentMethod, UtilityManager.stringify(UtilityManager.examType), "Exam Started");
    }

    public void logEndExam(String currentMethod) {
        verbose(currentMethod, UtilityManager.stringify(UtilityManager.examType), "Exam Ended");
    }

    private static String getMedWandFirmwareVersion() {
        String firmwareVersion = "unavailable";
        // TODO get firmware version here
//        if (UtilityManager.medWandCommV2 != null && UtilityManager.medWandCommV2.FirmwareVersion != null)
//            firmwareVersion = UtilityManager.medWandCommV2.FirmwareVersion.toString();
        return firmwareVersion;
    }

    public void flushAndExport() {
        flush();
        handleSaveLogsToPublicFile();
    }

    public void flush() {
        if (UtilityManager.MEDWAND_API_HOST != null && !UtilityManager.MEDWAND_API_HOST.isEmpty())
            handleSendLogsApi();
        try {
            if (hasErrorOrFatalLogs()) handleSaveLogsToCacheFile();
        } catch (Exception ex) {
            if (isDebuggable) Log.e(SAVE_LOG_TAG, ex.toString());
        }
        createSingleLogEntryCommandList.clear();
    }

    private boolean hasErrorOrFatalLogs() {
        for (CreateSingleLogEntryCommand createSingleLogEntryCommand : createSingleLogEntryCommandList) {
            if (createSingleLogEntryCommand.level.equals(CreateSingleLogEntryCommand.Level.ERROR.getString()) || createSingleLogEntryCommand.level.equals(CreateSingleLogEntryCommand.Level.FATAL.getString())) {
                return true;
            }
        }
        return false;
    }

    private String getExamId() {
        if (medWandViewModel.getExamRoomCheckInResponseData() != null && medWandViewModel.getExamRoomCheckInResponseData().getValue() != null)
            return medWandViewModel.getExamRoomCheckInResponseData().getValue().getExamId();
        return null;
    }

    private void handleSendLogsApi() {
        //medWandViewModel.commitMultipleLogEntryCommand(createSingleLogEntryCommandList);
    }

    private void handleSaveLogsToPublicFile() {
        try {
            String cachedLogs = getLogsFromCache();
            if (cachedLogs == null || cachedLogs.isEmpty()) return;
            String saveTimeUtc = UtilityManager.formatDateTimeStampUTC(Calendar.getInstance().getTime());
            String fileName = saveTimeUtc + ".log";
            String directory = Environment.DIRECTORY_DOCUMENTS + "/MedWand";
            OutputStream outputStream;
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
            Uri extVolumeUri = MediaStore.Files.getContentUri("external");
            Uri fileUri = contentResolver.insert(extVolumeUri, values);
            outputStream = contentResolver.openOutputStream(fileUri);
            byte[] bytes = cachedLogs.getBytes();
            outputStream.write(bytes);
            outputStream.close();
        } catch (IOException ioException) {
            if (isDebuggable) Log.e(SAVE_LOG_TAG, ioException.toString());
        }
    }

    private void handleSaveLogsToCacheFile() throws IOException{
        String saveDate = UtilityManager.formatDateForCacheFileName(Calendar.getInstance().getTime());
        File exportDirectory = cacheDir;
        if (!exportDirectory.exists()) exportDirectory.mkdirs();
        File logFile = new File(exportDirectory + "/" + saveDate + ".log");
        FileWriter fileWriter = new FileWriter(logFile, true);
        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
        for (CreateSingleLogEntryCommand createSingleLogEntryCommand : createSingleLogEntryCommandList)
            bufferedWriter.append(createSingleLogEntryCommand.generateLogString());
        bufferedWriter.close();
    }

    private String getLogsFromCache() {
        String saveDate = UtilityManager.formatDateForCacheFileName(Calendar.getInstance().getTime());
        File logFile = new File(cacheDir + "/" + saveDate + ".log");
        if (logFile.exists() && logFile.canRead()) {
            try {
                StringBuilder stringBuilder = new StringBuilder();
                BufferedReader br = new BufferedReader(new FileReader(logFile));
                String line;
                while ((line = br.readLine()) != null) stringBuilder.append(line).append("\n");
                br.close();
                logFile.delete();
                return stringBuilder.toString();
            }catch (Exception ex) {
                return null;
            }
        }
        else return null;
    }
}
