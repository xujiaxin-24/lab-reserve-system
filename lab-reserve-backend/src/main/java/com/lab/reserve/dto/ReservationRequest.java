package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReservationRequest {
    @NotNull(message = "实验室不能为空")
    private Long labId;

    @NotBlank(message = "预约主题不能为空")
    private String title;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private String purpose;

    /** 关联的设备ID列表 */
    private List<Long> deviceIds;
}
