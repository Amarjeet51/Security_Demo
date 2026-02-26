package com.understanding_userDetail_Services.demo.dto;

import lombok.Data;

@Data
public class EmployeeResponseDTO {
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private Integer salary;
    private Long phoneNumber;
    private String role;
}
