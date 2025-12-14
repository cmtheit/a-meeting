package com.meeting.controller;

import com.meeting.common.Result;
import com.meeting.entity.Meeting;
import com.meeting.service.MeetingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/meeting")
public class MeetingController {

    @Autowired
    private MeetingService meetingService;

    /**
     * 查询所有会议
     */
    @GetMapping("/list")
    public Result<List<Meeting>> list() {
        List<Meeting> list = meetingService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询会议
     */
    @GetMapping("/{id}")
    public Result<Meeting> getById(@PathVariable Long id) {
        Meeting meeting = meetingService.getById(id);
        return Result.success(meeting);
    }

    /**
     * 根据申请人ID查询会议
     */
    @GetMapping("/my")
    public Result<List<Meeting>> listMyMeetings(@RequestParam Long applicantId) {
        List<Meeting> list = meetingService.listByApplicant(applicantId);
        return Result.success(list);
    }

    /**
     * 查询待审批的会议（管理员）
     */
    @GetMapping("/pending")
    public Result<List<Meeting>> listPending() {
        List<Meeting> list = meetingService.listPending();
        return Result.success(list);
    }

    /**
     * 预约会议（检查冲突和人数）
     */
    @PostMapping("/book")
    public Result<Meeting> bookMeeting(@RequestBody Meeting meeting) {
        try {
            Meeting savedMeeting = meetingService.bookMeeting(meeting);
            return Result.success("预约成功，等待审批", savedMeeting);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 审批会议（管理员）
     */
    @PostMapping("/approve")
    public Result<?> approveMeeting(@RequestBody Map<String, Object> params) {
        Long meetingId = Long.parseLong(params.get("meetingId").toString());
        Long approverId = Long.parseLong(params.get("approverId").toString());
        Boolean approved = Boolean.parseBoolean(params.get("approved").toString());
        String rejectReason = (String) params.get("rejectReason");

        try {
            boolean success = meetingService.approveMeeting(meetingId, approverId, approved, rejectReason);
            if (success) {
                return Result.success(approved ? "审批通过" : "已拒绝", null);
            } else {
                return Result.error("审批失败：该时间段会议室已被预约");
            }
        } catch (Exception e) {
            return Result.error("审批失败：" + e.getMessage());
        }
    }

    /**
     * 保存会议（兼容旧接口）
     */
    @PostMapping("/save")
    public Result<Meeting> save(@RequestBody Meeting meeting) {
        meetingService.save(meeting);
        return Result.success("保存成功", meeting);
    }

    /**
     * 更新会议
     */
    @PutMapping("/update")
    public Result<Meeting> update(@RequestBody Meeting meeting) {
        meetingService.update(meeting);
        return Result.success("更新成功", meeting);
    }

    /**
     * 删除会议
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        meetingService.removeById(id);
        return Result.success("删除成功", null);
    }
}

