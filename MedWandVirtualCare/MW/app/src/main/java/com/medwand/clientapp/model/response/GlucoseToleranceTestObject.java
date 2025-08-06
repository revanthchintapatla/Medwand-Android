package com.medwand.clientapp.model.response;

public class GlucoseToleranceTestObject {
    Integer gttInitial;
    Integer gtt1Hour;
    Integer gtt2Hour;
    Integer gtt3Hour;

    public GlucoseToleranceTestObject(Integer gttInitial, Integer gtt1Hour, Integer gtt2Hour, Integer gtt3Hour) {
        this.gttInitial = gttInitial;
        this.gtt1Hour = gtt1Hour;
        this.gtt2Hour = gtt2Hour;
        this.gtt3Hour = gtt3Hour;
    }

    public Integer getGttInitial() { return gttInitial; }
    public Integer getGtt1Hour() { return gtt1Hour; }
    public Integer getGtt2Hour() { return gtt2Hour; }
    public Integer getGtt3Hour() { return gtt3Hour; }

    public void setGttInitial(Integer gttInitial) { this.gttInitial = gttInitial; }
    public void setGtt1Hour(Integer gtt1Hour) { this.gtt1Hour = gtt1Hour; }
    public void setGtt2Hour(Integer gtt2Hour) { this.gtt2Hour = gtt2Hour; }
    public void setGtt3Hour(Integer gtt3Hour) { this.gtt3Hour = gtt3Hour; }
}
