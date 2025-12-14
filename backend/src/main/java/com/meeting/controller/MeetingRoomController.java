package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.MeetingRoom;
import com.meeting.service.MeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/room")
public class MeetingRoomController {

    @Autowired
    private MeetingRoomService meetingRoomService;

    /**
     * 查询所有会议室
     */
    @GetMapping("/list")
    public Result<List<MeetingRoom>> list() {
        List<MeetingRoom> list = meetingRoomService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询会议室
     */
    @GetMapping("/{id}")
    public Result<MeetingRoom> getById(@PathVariable Long id) {
        MeetingRoom room = meetingRoomService.getById(id);
        return Result.success(room);
    }

    /**
     * 查询可用会议室（根据时间、人数筛选）
     */
    @PostMapping("/available")
    public Result<List<MeetingRoom>> getAvailableRooms(@RequestBody Map<String, Object> params) {
        String startTimeStr = (String) params.get("startTime");
        String endTimeStr = (String) params.get("endTime");
        Integer capacity = params.get("capacity") != null ? 
            Integer.parseInt(params.get("capacity").toString()) : null;

        LocalDateTime startTime = LocalDateTime.parse(startTimeStr.replace(" ", "T"));
        LocalDateTime endTime = LocalDateTime.parse(endTimeStr.replace(" ", "T"));

        List<MeetingRoom> rooms = meetingRoomService.getAvailableRooms(startTime, endTime, capacity);
        return Result.success(rooms);
    }

    /**
     * 保存会议室（普通用户和管理员都可以）
     */
    @PostMapping("/save")
    public Result<MeetingRoom> save(@RequestBody MeetingRoom room) {
        meetingRoomService.save(room);
        return Result.success("保存成功", room);
    }

    /**
     * 更新会议室
     */
    @PutMapping("/update")
    public Result<MeetingRoom> update(@RequestBody MeetingRoom room) {
        meetingRoomService.update(room);
        return Result.success("更新成功", room);
    }

    /**
     * 删除会议室
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        meetingRoomService.removeById(id);
        return Result.success("删除成功", null);
    }
}

