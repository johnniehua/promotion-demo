package com.promotion.application.DTOs;

import lombok.Data;

@Data
public class BewerbungDTO {

    private Long id;

    private String status;

    private StelleDTO stelle;

    private StudentDTO student;
}
