package com.medwand.clientapp.model.request;

import java.util.List;

public class CreateMultipleLogEntryCommand {
    public List<CreateSingleLogEntryCommand> entry;

    public CreateMultipleLogEntryCommand(List<CreateSingleLogEntryCommand> entry){
        this.entry = entry;
    }
}
