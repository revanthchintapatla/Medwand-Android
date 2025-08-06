package com.medwand.clientapp.model.response;

public class CholesterolObject {
    int hdl;
    int ldl;
    int total;

    public CholesterolObject(int hdl, int ldl, int total) {
        this.hdl = hdl;
        this.ldl = ldl;
        this.total = total;
    }

    public int getHdl() { return hdl; }
    public int getLdl() { return ldl; }
    public int getTotal() { return total; }

    public void setHdl(int hdl) { this.hdl = hdl; }
    public void setLdl(int ldl) { this.ldl = ldl; }
    public void setTotal(int total) { this.total = total; }
}
