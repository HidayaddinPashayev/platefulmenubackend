package com.Plateful.Plateful.dto;

import lombok.Data;

@Data
public class UpdateBranchRequest {
    private String name;
    private Long adminUserId;
}

