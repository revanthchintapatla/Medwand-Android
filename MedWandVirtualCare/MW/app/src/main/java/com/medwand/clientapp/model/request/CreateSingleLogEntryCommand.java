package com.medwand.clientapp.model.request;

import com.medwand.clientapp.utility.UtilityManager;

public class CreateSingleLogEntryCommand {

    public String level;
    public String source;
    public String version;
    public String method;
    public String object;
    public String information;
    public String referenceId;
    public String occuredDateUtc;

    public enum Level {
        VERBOSE("Verbose"),
        DEBUG("Debug"),
        INFO("Info"),
        WARN("Warn"),
        COMMAND("Command"),
        ERROR("Error"),
        FATAL("Fatal"),
        NONE("None");

        private String string;
        Level(String string){ this.string = string; }
        public String getString() { return string; }
    }

    public CreateSingleLogEntryCommand(String level, String source, String method, String object, String information, String referenceId, String occuredDateUtc) {
        this.level = level;
        this.source = source;
        this.version = UtilityManager.getMedWandVersionName();
        this.method = method;
        this.object = object;
        this.information = information;
        this.referenceId = referenceId;
        this.occuredDateUtc = occuredDateUtc;
    }

    public String generateLogString(){
        return  "[" + source+ "("+ UtilityManager.getMedWandVersionName() + ")] " +
                level + " " +
                "[" + method + "] " +
                occuredDateUtc + " " +
                information +
                "\n" + object + "\n" ;
    }
}
