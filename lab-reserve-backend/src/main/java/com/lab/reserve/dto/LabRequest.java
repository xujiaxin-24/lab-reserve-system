package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LabRequest {
    @NotBlank(message = "实验室名称不能为空")
    private String labName;

    private String location;

    @NotNull(message = "容纳人数不能为空")
    private Integer capacity;

    private String description;
    private Boolean enabled;
}
