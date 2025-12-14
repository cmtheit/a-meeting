package com.meeting.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MeetingRoom {
    private Long id;
    private String name; // 会议室名称
    private String location; // 房号
    private Integer capacity; // 容纳人数
    private java.math.BigDecimal area; // 面积（平方米）
    private String purpose; // 用途
    private String equipment; // 设备（投影仪、白板等）
    private String description; // 描述
    private Integer status; // 状态：0-可用，1-维护中
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

