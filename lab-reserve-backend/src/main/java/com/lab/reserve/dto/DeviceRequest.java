package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceRequest {
    @NotNull(message = "所属实验室不能为空")
    private Long labId;

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    private String deviceNo;
    private String status;
}
