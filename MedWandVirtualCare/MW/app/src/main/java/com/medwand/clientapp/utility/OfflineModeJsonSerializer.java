package com.medwand.clientapp.utility;

import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.medwand.clientapp.model.ExamResultsJson;
import com.google.gson.JsonObject;
import com.medwand.clientapp.model.request.ExamReadingRequest;

import java.lang.reflect.Type;
import java.util.List;

public class OfflineModeJsonSerializer implements JsonSerializer<ExamResultsJson> {

    @Override
    public JsonElement serialize(ExamResultsJson examResultsJson, Type type, JsonSerializationContext context) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("appointmentId", context.serialize(examResultsJson.appointmentId));
        jsonObject.add("doctorName", context.serialize(examResultsJson.doctorName));
        jsonObject.add("patientName", context.serialize(examResultsJson.patientName));
        jsonObject.add("examType", context.serialize(examResultsJson.examType));
        jsonObject.add("doctorEnterDateUtc", context.serialize(examResultsJson.doctorEnterDateUtc));
        jsonObject.add("patientEnterDateUtc", context.serialize(examResultsJson.patientEnterDateUtc));
        jsonObject.add("startDateUtc", context.serialize(examResultsJson.startDateUtc));
        jsonObject.add("endDateUtc", context.serialize(examResultsJson.endDateUtc));
        jsonObject.add("durationInMinutes", context.serialize(examResultsJson.durationInMinutes));
        jsonObject.add("practitionerNotes", context.serialize(examResultsJson.practitionerNotes));
        jsonObject.add("patientNotes", context.serialize(examResultsJson.patientNotes));
        jsonObject.add("htmlDocument", context.serialize(examResultsJson.htmlDocument));
        jsonObject.add("locationIdentifier", context.serialize(examResultsJson.locationIdentifier));
        jsonObject.add("patientIdentifier", context.serialize(examResultsJson.patientIdentifier));
        jsonObject.add("patientNumber", context.serialize(examResultsJson.patientNumber));
        jsonObject.add("clinicianName", context.serialize(examResultsJson.clinicianName));
        jsonObject.add("medicalOfficer", context.serialize(examResultsJson.medicalOfficer));
        jsonObject.add("dateOfBirth", context.serialize(examResultsJson.dateOfBirth));
        jsonObject.add("sex", context.serialize(examResultsJson.sex));
        jsonObject.add("readings", context.serialize(examResultsJson.readings));
        jsonObject.add("actionResult", context.serialize(examResultsJson.actionResult));
        jsonObject.add("actionResponse", context.serialize(examResultsJson.actionResponse));
        jsonObject.add("actionMessages", context.serialize(examResultsJson.actionMessages));
        jsonObject.add("actionDateUtc", context.serialize(examResultsJson.actionDateUtc));
        jsonObject.add("environment", context.serialize(examResultsJson.environment));

        return jsonObject;
    }
}
