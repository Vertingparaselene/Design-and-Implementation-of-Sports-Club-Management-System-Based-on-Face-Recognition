package com.club.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MemberDto {
    private Long userId;

    @JsonProperty("name")
    private String name;

    private String phone;
    private String memberNo;
    private String gender;
    private LocalDate birthday;

    @JsonProperty("memberType")
    private String memberType;

    private LocalDate startDate;

    @JsonProperty("expireDate")
    private LocalDate expireDate;

    private String emergencyContact;
    private String emergencyPhone;
    private String remark;
}
