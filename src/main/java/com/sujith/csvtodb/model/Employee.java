package com.sujith.csvtodb.model;

import lombok.Data;

import java.util.Date;

@Data
public class Employee {

    private Integer id;
    private String name;
    private String department;
    private Integer salary;
    private Date time;
}
