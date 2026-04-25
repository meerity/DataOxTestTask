package com.example.dataoxtask.dto;

import lombok.Data;

import java.util.List;

@Data
public class GetroJob {

    private Long id;
    private String title;
    private String url;
    private String organizationName;
    private List<String> locations;
    private List<String> skills;
}