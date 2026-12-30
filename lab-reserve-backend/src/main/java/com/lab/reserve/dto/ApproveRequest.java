package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApproveRequest {
    /** APPROVED 通过 / REJECTED 驳回 / COMPLETED 完成 */
    @NotBlank(message = "审批动作不能为空")
    private String action;

    private String comment;
}
