package org.example.domain;

import lombok.Data;

@Data
public class UserInfo {

    private Long id;
    private String fullName;
    private String phoneNumber;
    private String passportSeries;
    private String passportNumber;
}
