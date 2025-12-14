package com.meeting.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Meeting {
    private Long id;
    private String title; // 会议主题
    private String description; // 会议描述
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime; // 结束时间
    private Long roomId; // 会议室ID
    private String location; // 会议地点（保留兼容）
    private String organizer; // 组织者
    private Integer attendeeCount; // 参会人数
    private Integer status; // 状态：0-待审批，1-已批准，2-已拒绝，3-已取消
    private Long applicantId; // 申请人ID
    private Long approverId; // 审批人ID（管理员）
    private String rejectReason; // 拒绝原因
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
