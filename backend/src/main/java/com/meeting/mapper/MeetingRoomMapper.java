package com.meeting.mapper;

import com.meeting.entity.MeetingRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MeetingRoomMapper {
    
    /**
     * 查询所有会议室
     */
    List<MeetingRoom> selectAll();
    
    /**
     * 根据ID查询会议室
     */
    MeetingRoom selectById(@Param("id") Long id);
    
    /**
     * 查询可用会议室（根据时间、人数筛选）
     */
    List<MeetingRoom> selectAvailableRooms(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("capacity") Integer capacity
    );
    
    /**
     * 插入会议室
     */
    int insert(MeetingRoom room);
    
    /**
     * 更新会议室
     */
    int update(MeetingRoom room);
    
    /**
     * 根据ID删除会议室
     */
    int deleteById(@Param("id") Long id);
}

