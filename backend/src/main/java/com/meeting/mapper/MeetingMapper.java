package com.meeting.mapper;

import com.meeting.entity.Meeting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MeetingMapper {
    
    /**
     * 查询所有会议
     */
    List<Meeting> selectAll();
    
    /**
     * 根据ID查询会议
     */
    Meeting selectById(@Param("id") Long id);
    
    /**
     * 根据申请人ID查询会议
     */
    List<Meeting> selectByApplicantId(@Param("applicantId") Long applicantId);
    
    /**
     * 查询待审批的会议
     */
    List<Meeting> selectPendingMeetings();
    
    /**
     * 插入会议
     */
    int insert(Meeting meeting);
    
    /**
     * 更新会议
     */
    int update(Meeting meeting);
    
    /**
     * 根据ID删除会议
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 检查会议室时间冲突
     */
    int checkTimeConflict(
        @Param("roomId") Long roomId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("excludeMeetingId") Long excludeMeetingId
    );
}
