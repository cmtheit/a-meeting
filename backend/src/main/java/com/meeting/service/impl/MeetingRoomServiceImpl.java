package com.meeting.service.impl;

import com.meeting.entity.MeetingRoom;
import com.meeting.mapper.MeetingRoomMapper;
import com.meeting.service.MeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MeetingRoomServiceImpl implements MeetingRoomService {

    @Autowired
    private MeetingRoomMapper meetingRoomMapper;

    @Override
    public List<MeetingRoom> list() {
        return meetingRoomMapper.selectAll();
    }

    @Override
    public MeetingRoom getById(Long id) {
        return meetingRoomMapper.selectById(id);
    }

    @Override
    public List<MeetingRoom> getAvailableRooms(LocalDateTime startTime, LocalDateTime endTime, Integer capacity) {
        return meetingRoomMapper.selectAvailableRooms(startTime, endTime, capacity);
    }

    @Override
    public boolean save(MeetingRoom room) {
        if (room.getStatus() == null) {
            room.setStatus(0); // 默认可用
        }
        return meetingRoomMapper.insert(room) > 0;
    }

    @Override
    public boolean update(MeetingRoom room) {
        return meetingRoomMapper.update(room) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return meetingRoomMapper.deleteById(id) > 0;
    }
}

