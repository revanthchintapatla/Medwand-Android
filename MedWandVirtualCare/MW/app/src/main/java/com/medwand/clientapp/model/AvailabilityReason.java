package com.medwand.clientapp.model;

public enum AvailabilityReason {
    AppInBackground;

    public String getKey() {
        switch (this) {
            case AppInBackground:
                return "AppInBackground";
            default:
                return "";
        }
    }
}
