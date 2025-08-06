package com.medwand.clientapp.model.pcc;

/**
 * Created by Yadrian Serrano Garcia on 11/28/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class PccPatientResponse {
    public String bedId;
    public String firstName;
    public String lastName;
    public String floorId;
    public String patientId;
    public String bedDesc;
    public String floorDesc;

    public String getFullName(){
        return lastName + ", " + firstName;
    }

    /*
    {
        "admissionDate": "2015-10-23",
        "admissionDateTime": "2015-10-23T18:10:00Z",
        "birthDate": "1927-02-09",
        "bedDesc": "A",
        "bedId": "3881",
        "canadianHCNs": null,
        "citizenship": "U.S.",
        "deathDateTime": null,
        "deceased": "false",
        "dischargeDate": null,
        "ethnicityDesc": "White, not of Hispanic Origin",
        "facId": "22",
        "firstName": "Sammie",
        "floorDesc": "Main",
        "floorId": "243",
        "gender": "FEMALE",
        "hasPhoto": "true",
        "isOnLeave": "false",
        "languageCode": "en",
        "languageDesc": "English",
        "lastName": "Abernathy",
        "maritalStatus": "Widowed",
        "medicaidNumber": "7980F33F-",
        "medicalRecordNumber": "95913",
        "medicareBeneficiaryIdentifier": null,
        "middleName": null,
        "ompId": "150197",
        "orgUuid": "F62CA489-9FFE-4170-849A-9A7F65FF5987",
        "outpatient": "false",
        "patientExternalId": "95913",
        "patientId": "388159",
        "patientStatus": "Current",
        "preferredName": null,
        "prefix": null,
        "religion": "Baptist",
        "roomDesc": "07",
        "roomId": "2066",
        "suffix": null,
        "unitDesc": "44C8D75E-",
        "unitId": "494",
        "waitingList": "false",
        "actionResult": true,
        "actionResponse": "Success",
        "actionMessages": "",
        "actionDateUtc": "2022-11-28T06:04:49.6714272Z",
        "environment": "Development"
    }
     */
}
