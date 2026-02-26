package com.understanding_userDetail_Services.demo.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class EmployeeRegisterDTO {
    private String name;
    private String email;
    private String password;
    private Integer age;
    private Integer salary;
    private Long phoneNumber;
    private String role;
}
