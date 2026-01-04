package org.lzr.hospital_ai.controller;

import org.lzr.hospital_ai.common.Result;
import org.lzr.hospital_ai.entity.Message;
import org.lzr.hospital_ai.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@CrossOrigin
public class MessageController {
    @Autowired
    private MessageService messageService;

    // 获取两个用户之间的聊天记录
    @GetMapping("/chat/{userId1}/{userType1}/{userId2}/{userType2}")
    public Result<List<Message>> getChatHistory(@PathVariable Long userId1, 
                                               @PathVariable String userType1,
                                               @PathVariable Long userId2, 
                                               @PathVariable String userType2) {
        List<Message> messages = messageService.getChatHistory(userId1, userType1, userId2, userType2);
        return Result.success(messages);
    }

    // 获取指定用户收到的未读消息
    @GetMapping("/unread/{userId}/{userType}")
    public Result<List<Message>> getUnreadMessages(@PathVariable Long userId, @PathVariable String userType) {
        List<Message> messages = messageService.getUnreadMessages(userId, userType);
        return Result.success(messages);
    }

    // 发送消息
    @PostMapping("/send")
    public Result<String> sendMessage(@RequestBody Message message) {
        int result = messageService.sendMessage(message);
        if (result > 0) {
            return Result.success("消息发送成功");
        } else {
            return Result.error("消息发送失败");
        }
    }

    // 标记消息为已读
    @PutMapping("/read/{userId}/{userType}")
    public Result<String> markAsRead(@PathVariable Long userId, @PathVariable String userType) {
        int result = messageService.markAsRead(userId, userType);
        if (result > 0) {
            return Result.success("消息标记为已读成功");
        } else {
            return Result.error("标记失败");
        }
    }

    // 根据ID标记消息为已读
    @PutMapping("/read/id/{id}")
    public Result<String> markMessageAsRead(@PathVariable Long id) {
        int result = messageService.markMessageAsRead(id);
        if (result > 0) {
            return Result.success("消息标记为已读成功");
        } else {
            return Result.error("标记失败");
        }
    }
}