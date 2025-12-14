package com.meeting.service;

import com.meeting.entity.MeetingRoom;

import java.time.LocalDateTime;
import java.util.List;

public interface MeetingRoomService {
    
    /**
     * 查询所有会议室
     */
    List<MeetingRoom> list();
    
    /**
     * 根据ID查询会议室
     */
    MeetingRoom getById(Long id);
    
    /**
     * 查询可用会议室（根据时间、人数筛选）
     */
    List<MeetingRoom> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime, Integer capacity);
    
    /**
     * 保存会议室
     */
    boolean save(MeetingRoom room);
    
    /**
     * 更新会议室
     */
    boolean update(MeetingRoom room);
    
    /**
     * 删除会议室
     */
    boolean removeById(Long id);
}

