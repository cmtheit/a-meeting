package com.meeting.service;

import com.meeting.entity.Meeting;

import java.util.List;

public interface MeetingService {
    
    /**
     * 查询所有会议
     */
    List<Meeting> list();
    
    /**
     * 根据ID查询会议
     */
    Meeting getById(Long id);
    
    /**
     * 根据申请人ID查询会议
     */
    List<Meeting> listByApplicant(Long applicantId);
    
    /**
     * 查询待审批的会议
     */
    List<Meeting> listPending();
    
    /**
     * 预约会议（检查冲突和人数）
     */
    Meeting bookMeeting(Meeting meeting) throws Exception;
    
    /**
     * 审批会议（管理员）
     */
    boolean approveMeeting(Long meetingId, Long approverId, boolean approved, String rejectReason);
    
    /**
     * 保存会议
     */
    boolean save(Meeting meeting);
    
    /**
     * 更新会议
     */
    boolean update(Meeting meeting);
    
    /**
     * 根据ID删除会议
     */
    boolean removeById(Long id);
}
