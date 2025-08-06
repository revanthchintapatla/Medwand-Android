package com.medwand.clientapp.model.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 12/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRoomPatientEntryResponse extends MedWandApiResponse implements Parcelable {
    private String examId;
    private String doctorToken;
    private String doctorName;
    private String patientToken;
    private String patientName;
    private String guestToken;
    private String scheduledDateUtc;
    private String applicationId;
    private String sharedSecret;
    private String gatewayUrl;
    private String examRoom;
    private String thermometerUnit;
    private String weightUnit;
    private String heightUnit;
    private String waistUnit;
    private String pulseOximeterOption;
    private boolean thermometerEnabled;
    private boolean pulseOximeterEnabled;
    private boolean stethoscopeEnabled;
    private boolean otoscopeEnabled;
    private boolean weightScaleEnabled;
    private boolean spirometerEnabled;
    private boolean glucometerEnabled;
    private boolean bloodPressureEnabled;
    private boolean respiratoryEnabled;
    private boolean heightScaleEnabled;
    private boolean painLevelEnabled;
    private boolean inviteDoctorEnabled;
    private boolean qtMedicalEcgEnabled;
    private boolean waistSizeEnabled;
    private boolean glucoseToleranceTestEnabled;
    private boolean cholesterolEnabled;
    private boolean labNotesEnabled;
    private String liveSwitchConnectionType;

    public ExamRoomPatientEntryResponse() {
        this.thermometerUnit = UtilityManager.getMWSettings().isThermometerScaleIsCelsius() ? "Celsius" : "Fahrenheit";
        this.weightUnit = UtilityManager.getMWSettings().isCurrentReadingWeightScaleIsKilograms() ? "Kilograms" : "Pounds";
        this.waistUnit = UtilityManager.getMWSettings().isWaistUnitCentimeters() ? "Centimeters" : "Inches";
        this.pulseOximeterOption = "ManualEntry";
        this.thermometerEnabled = true;
        this.pulseOximeterEnabled = true;
        this.stethoscopeEnabled = true;
        this.otoscopeEnabled = true;
        this.weightScaleEnabled = true;
        this.spirometerEnabled = true;
        this.glucometerEnabled = true;
        this.bloodPressureEnabled = true;
        this.painLevelEnabled = true;
        this.inviteDoctorEnabled = false;
        this.qtMedicalEcgEnabled = true;
        this.waistSizeEnabled = true;
        this.glucoseToleranceTestEnabled = true;
        this.cholesterolEnabled = true;
        this.labNotesEnabled = true;
    }

    public ExamRoomPatientEntryResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
    }

    public ExamRoomPatientEntryResponse(String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled) {
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
    }

    public ExamRoomPatientEntryResponse(String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled, boolean respiratoryEnabled, boolean heightScaleEnabled, String liveSwitchConnectionType) {
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
        this.respiratoryEnabled = respiratoryEnabled;
        this.heightScaleEnabled = heightScaleEnabled;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public ExamRoomPatientEntryResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment, String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled, boolean respiratoryEnabled, boolean heightScaleEnabled, String liveSwitchConnectionType) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
        this.respiratoryEnabled = respiratoryEnabled;
        this.heightScaleEnabled = heightScaleEnabled;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public ExamRoomPatientEntryResponse(String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, String heightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled, boolean respiratoryEnabled, boolean heightScaleEnabled, String liveSwitchConnectionType) {
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.heightUnit = heightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
        this.respiratoryEnabled = respiratoryEnabled;
        this.heightScaleEnabled = heightScaleEnabled;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public ExamRoomPatientEntryResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment, String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, String heightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled, boolean respiratoryEnabled, boolean heightScaleEnabled, String liveSwitchConnectionType) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.heightUnit = heightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
        this.respiratoryEnabled = respiratoryEnabled;
        this.heightScaleEnabled = heightScaleEnabled;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public ExamRoomPatientEntryResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment, String examId, String doctorToken, String doctorName, String patientToken, String patientName, String guestToken, String scheduledDateUtc, String applicationId, String sharedSecret, String gatewayUrl, String examRoom, String thermometerUnit, String weightUnit, String heightUnit, boolean thermometerEnabled, boolean pulseOximeterEnabled, boolean stethoscopeEnabled, boolean otoscopeEnabled, boolean ecgEnabled, boolean weightScaleEnabled, boolean spirometerEnabled, boolean glucometerEnabled, boolean bloodPressureEnabled, boolean respiratoryEnabled, boolean heightScaleEnabled, boolean painLevelEnabled, String liveSwitchConnectionType, boolean inviteDoctorEnabled) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
        this.examId = examId;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.guestToken = guestToken;
        this.scheduledDateUtc = scheduledDateUtc;
        this.applicationId = applicationId;
        this.sharedSecret = sharedSecret;
        this.gatewayUrl = gatewayUrl;
        this.examRoom = examRoom;
        this.thermometerUnit = thermometerUnit;
        this.weightUnit = weightUnit;
        this.heightUnit = heightUnit;
        this.thermometerEnabled = thermometerEnabled;
        this.pulseOximeterEnabled = pulseOximeterEnabled;
        this.stethoscopeEnabled = stethoscopeEnabled;
        this.otoscopeEnabled = otoscopeEnabled;
        this.weightScaleEnabled = weightScaleEnabled;
        this.spirometerEnabled = spirometerEnabled;
        this.glucometerEnabled = glucometerEnabled;
        this.bloodPressureEnabled = bloodPressureEnabled;
        this.respiratoryEnabled = respiratoryEnabled;
        this.heightScaleEnabled = heightScaleEnabled;
        this.painLevelEnabled = painLevelEnabled;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
        this.inviteDoctorEnabled = inviteDoctorEnabled;
    }

    protected ExamRoomPatientEntryResponse(Parcel in) {
        actionResult = Boolean.parseBoolean(in.readString());
        actionResponse = in.readString();
        actionMessages = in.readString();
        actionDateUtc = in.readString();
        environment = in.readString();

        examId = in.readString();
        doctorToken = in.readString();
        doctorName = in.readString();
        patientToken = in.readString();
        patientName = in.readString();
        guestToken = in.readString();
        scheduledDateUtc = in.readString();
        applicationId = in.readString();
        sharedSecret = in.readString();
        gatewayUrl = in.readString();
        examRoom = in.readString();

        thermometerUnit = in.readString();
        weightUnit = in.readString();
        heightUnit = in.readString();
        thermometerEnabled = in.readBoolean();
        pulseOximeterEnabled = in.readBoolean();
        stethoscopeEnabled = in.readBoolean();
        otoscopeEnabled = in.readBoolean();
        weightScaleEnabled = in.readBoolean();
        spirometerEnabled = in.readBoolean();
        glucometerEnabled = in.readBoolean();
        bloodPressureEnabled = in.readBoolean();
        respiratoryEnabled = in.readBoolean();
        heightScaleEnabled = in.readBoolean();
        painLevelEnabled = in.readBoolean();
        qtMedicalEcgEnabled = in.readBoolean();
        liveSwitchConnectionType = in.readString();
        inviteDoctorEnabled = in.readBoolean();

    }

    public static final Creator<ExamRoomPatientEntryResponse> CREATOR = new Creator<ExamRoomPatientEntryResponse>() {
        @Override
        public ExamRoomPatientEntryResponse createFromParcel(Parcel in) {
            return new ExamRoomPatientEntryResponse(in);
        }

        @Override
        public ExamRoomPatientEntryResponse[] newArray(int size) {
            return new ExamRoomPatientEntryResponse[size];
        }
    };

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getDoctorToken() {
        return doctorToken;
    }

    public void setDoctorToken(String doctorToken) {
        this.doctorToken = doctorToken;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientToken() {
        return patientToken;
    }

    public void setPatientToken(String patientToken) {
        this.patientToken = patientToken;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getScheduledDateUtc() {
        return scheduledDateUtc;
    }

    public void setScheduledDateUtc(String scheduledDateUtc) {
        this.scheduledDateUtc = scheduledDateUtc;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getSharedSecret() {
        return sharedSecret;
    }

    public void setSharedSecret(String sharedSecret) {
        this.sharedSecret = sharedSecret;
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }

    public void setGatewayUrl(String gatewayUrl) {
        this.gatewayUrl = gatewayUrl;
    }

    public String getExamRoom() {
        return examRoom;
    }

    public void setExamRoom(String examRoom) {
        this.examRoom = examRoom;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(actionResult ? "true" : "false");
        parcel.writeString(actionResponse);
        parcel.writeString(actionMessages);
        parcel.writeString(actionDateUtc);
        parcel.writeString(environment);

        parcel.writeString(examId);
        parcel.writeString(doctorToken);
        parcel.writeString(doctorName);
        parcel.writeString(patientToken);
        parcel.writeString(patientName);
        parcel.writeString(guestToken);
        parcel.writeString(scheduledDateUtc);
        parcel.writeString(applicationId);
        parcel.writeString(sharedSecret);
        parcel.writeString(gatewayUrl);
        parcel.writeString(examRoom);

        parcel.writeString(thermometerUnit);
        parcel.writeString(weightUnit);
        parcel.writeString(heightUnit);
        parcel.writeBoolean(thermometerEnabled);
        parcel.writeBoolean(pulseOximeterEnabled);
        parcel.writeBoolean(stethoscopeEnabled);
        parcel.writeBoolean(otoscopeEnabled);
        parcel.writeBoolean(weightScaleEnabled);
        parcel.writeBoolean(spirometerEnabled);
        parcel.writeBoolean(glucometerEnabled);
        parcel.writeBoolean(bloodPressureEnabled);
        parcel.writeBoolean(respiratoryEnabled);
        parcel.writeBoolean(heightScaleEnabled);
        parcel.writeBoolean(painLevelEnabled);
        parcel.writeBoolean(qtMedicalEcgEnabled);
        parcel.writeString(liveSwitchConnectionType);
        parcel.writeBoolean(inviteDoctorEnabled);
    }

    public String getGuestToken() {
        return guestToken;
    }

    public void setGuestToken(String guestToken) {
        this.guestToken = guestToken;
    }

    public String getThermometerUnit() {
        return thermometerUnit;
    }

    public void setThermometerUnit(String thermometerUnit) {
        this.thermometerUnit = thermometerUnit;
    }

    public String getWeightUnit() {
        return weightUnit;
    }

    public void setWeightUnit(String weightUnit) {
        this.weightUnit = weightUnit;
    }

    public boolean isThermometerEnabled() {
        return thermometerEnabled;
    }

    public void setThermometerEnabled(boolean thermometerEnabled) {
        this.thermometerEnabled = thermometerEnabled;
    }

    public boolean isPulseOximeterEnabled() {
        return pulseOximeterEnabled;
    }

    public String getPulseOximeterOption() { return pulseOximeterOption; }

    public void setPulseOximeterEnabled(boolean pulseOximeterEnabled) {
        this.pulseOximeterEnabled = pulseOximeterEnabled;
    }

    public boolean isStethoscopeEnabled() {
        return stethoscopeEnabled;
    }

    public void setStethoscopeEnabled(boolean stethoscopeEnabled) {
        this.stethoscopeEnabled = stethoscopeEnabled;
    }

    public boolean isOtoscopeEnabled() {
        return otoscopeEnabled;
    }

    public void setOtoscopeEnabled(boolean otoscopeEnabled) {
        this.otoscopeEnabled = otoscopeEnabled;
    }

    public boolean isWeightScaleEnabled() {
        return weightScaleEnabled;
    }

    public void setWeightScaleEnabled(boolean weightScaleEnabled) {
        this.weightScaleEnabled = weightScaleEnabled;
    }

    public boolean isSpirometerEnabled() {
        return spirometerEnabled;
    }

    public void setSpirometerEnabled(boolean spirometerEnabled) {
        this.spirometerEnabled = spirometerEnabled;
    }

    public boolean isGlucometerEnabled() {
        return glucometerEnabled;
    }

    public void setGlucometerEnabled(boolean glucometerEnabled) {
        this.glucometerEnabled = glucometerEnabled;
    }

    public boolean isBloodPressureEnabled() {
        return bloodPressureEnabled;
    }

    public void setBloodPressureEnabled(boolean bloodPressureEnabled) {
        this.bloodPressureEnabled = bloodPressureEnabled;
    }

    public String getLiveSwitchConnectionType() {
        return liveSwitchConnectionType;
    }

    public void setLiveSwitchConnectionType(String liveSwitchConnectionType) {
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public boolean isRespiratoryEnabled() {
        return respiratoryEnabled;
    }

    public void setRespiratoryEnabled(boolean respiratoryEnabled) {
        this.respiratoryEnabled = respiratoryEnabled;
    }

    public boolean isHeightScaleEnabled() {
        return heightScaleEnabled;
    }

    public void setHeightScaleEnabled(boolean heightScaleEnabled) {
        this.heightScaleEnabled = heightScaleEnabled;
    }

    public String getHeightUnit() {
        return heightUnit;
    }

    public void setHeightUnit(String heightUnit) {
        this.heightUnit = heightUnit;
    }

    public boolean isPainLevelEnabled() {
        return painLevelEnabled;
    }

    public void setPainLevelEnabled(boolean painLevelEnabled) {
        this.painLevelEnabled = painLevelEnabled;
    }

    public boolean isInviteDoctorEnabled() {
        return inviteDoctorEnabled;
    }

    public void setInviteDoctorEnabled(boolean inviteDoctorEnabled) {
        this.inviteDoctorEnabled = inviteDoctorEnabled;
    }

    public boolean isQtMedicalEcgEnabled() {
        return qtMedicalEcgEnabled;
    }

    public void setQtMedicalEcgEnabled(boolean qtMedicalEcgEnabled) {
        this.qtMedicalEcgEnabled = qtMedicalEcgEnabled;
    }

    public boolean isGlucoseToleranceTestEnabled() { return glucoseToleranceTestEnabled; }
    public void setGlucoseToleranceTestEnabled(boolean glucoseToleranceTestEnabled) { this.glucoseToleranceTestEnabled = glucoseToleranceTestEnabled; }
    public boolean isWaistSizeEnabled() { return waistSizeEnabled; }
    public void setWaistSizeEnabled(boolean waistSizeEnabled) { this.waistSizeEnabled = waistSizeEnabled; }
    public boolean isCholesterolEnabled() { return cholesterolEnabled; }
    public void setCholesterolEnabled(boolean choleserolEnabled) { this.cholesterolEnabled = choleserolEnabled; }
    public boolean isLabNotesEnabled() { return labNotesEnabled; }
    public void setLabNotesEnabled(boolean labNotesEnabled) { this.labNotesEnabled = labNotesEnabled; }
    public String getWaistUnit() { return waistUnit; }
}
