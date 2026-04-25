package com.example.dataoxtask.dto;

import lombok.Data;
import java.util.List;

@Data
public class GetroResponse {

    private List<GetroJob> results;
}