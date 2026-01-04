package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.Notice;
import org.lzr.hospital_ai.mapper.NoticeMapper;
import org.lzr.hospital_ai.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
@CrossOrigin
public class NoticeController {
    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result list() {
        List<Notice> notices = noticeService.findAll();
        return Result.success(notices);
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        Notice notice = noticeService.findById(id);
        return Result.success(notice);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Notice notice) {
        int result = noticeService.addNotice(notice);
        if (result > 0) {
            return Result.success("公告添加成功");
        } else {
            return Result.error("公告添加失败");
        }
    }

    @PutMapping("/update")
    public Result update(@RequestBody Notice notice) {
        int result = noticeService.updateNotice(notice);
        if (result > 0) {
            return Result.success("公告更新成功");
        } else {
            return Result.error("公告更新失败");
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = noticeService.deleteNotice(id);
        if (result > 0) {
            return Result.success("公告删除成功");
        } else {
            return Result.error("公告删除失败");
        }
    }
}