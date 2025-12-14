package com.meeting.service.impl;

import com.meeting.entity.Meeting;
import com.meeting.entity.MeetingRoom;
import com.meeting.mapper.MeetingMapper;
import com.meeting.service.MeetingService;
import com.meeting.service.MeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MeetingServiceImpl implements MeetingService {

    @Autowired
    private MeetingMapper meetingMapper;
    
    @Autowired
    private MeetingRoomService meetingRoomService;

    @Override
    public List<Meeting> list() {
        return meetingMapper.selectAll();
    }

    @Override
    public Meeting getById(Long id) {
        return meetingMapper.selectById(id);
    }

    @Override
    public List<Meeting> listByApplicant(Long applicantId) {
        return meetingMapper.selectByApplicantId(applicantId);
    }

    @Override
    public List<Meeting> listPending() {
        return meetingMapper.selectPendingMeetings();
    }

    @Override
    @Transactional
    public Meeting bookMeeting(Meeting meeting) throws Exception {
        // 检查会议室是否存在
        MeetingRoom room = meetingRoomService.getById(meeting.getRoomId());
        if (room == null) {
            throw new Exception("会议室不存在");
        }
        
        // 检查会议室是否可用
        if (room.getStatus() != 0) {
            throw new Exception("会议室当前不可用（维护中）");
        }
        
        // 检查人数是否足够
        if (meeting.getAttendeeCount() != null && meeting.getAttendeeCount() > room.getCapacity()) {
            throw new Exception("参会人数超过会议室容量（最大容量：" + room.getCapacity() + "人）");
        }
        
        // 检查时间冲突
        int conflictCount = meetingMapper.checkTimeConflict(
            meeting.getRoomId(),
            meeting.getStartTime(),
            meeting.getEndTime(),
            null
        );
        if (conflictCount > 0) {
            throw new Exception("该时间段会议室已被预约，请选择其他时间或会议室");
        }
        
        // 检查时间是否合理
        if (meeting.getStartTime().isAfter(meeting.getEndTime()) || 
            meeting.getStartTime().equals(meeting.getEndTime())) {
            throw new Exception("开始时间必须早于结束时间");
        }
        
        // 设置默认状态为待审批
        if (meeting.getStatus() == null) {
            meeting.setStatus(0);
        }
        
        // 保存会议
        meetingMapper.insert(meeting);
        return meeting;
    }

    @Override
    @Transactional
    public boolean approveMeeting(Long meetingId, Long approverId, boolean approved, String rejectReason) {
        Meeting meeting = meetingMapper.selectById(meetingId);
        if (meeting == null) {
            return false;
        }
        
        if (approved) {
            // 再次检查时间冲突（审批时）
            int conflictCount = meetingMapper.checkTimeConflict(
                meeting.getRoomId(),
                meeting.getStartTime(),
                meeting.getEndTime(),
                meetingId
            );
            if (conflictCount > 0) {
                return false; // 审批时发现冲突，返回 false，由 Controller 处理
            }
            
            meeting.setStatus(1); // 已批准
            meeting.setApproverId(approverId);
            meeting.setRejectReason(null);
        } else {
            meeting.setStatus(2); // 已拒绝
            meeting.setApproverId(approverId);
            meeting.setRejectReason(rejectReason);
        }
        
        return meetingMapper.update(meeting) > 0;
    }

    @Override
    public boolean save(Meeting meeting) {
        if (meeting.getStatus() == null) {
            meeting.setStatus(0);
        }
        return meetingMapper.insert(meeting) > 0;
    }

    @Override
    public boolean update(Meeting meeting) {
        return meetingMapper.update(meeting) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return meetingMapper.deleteById(id) > 0;
    }
}
