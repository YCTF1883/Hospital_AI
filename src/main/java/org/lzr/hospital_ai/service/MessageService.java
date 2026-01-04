package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.Message;

import java.util.List;

public interface MessageService {
    // 获取两个用户之间的聊天记录
    List<Message> getChatHistory(Long userId1, String userType1, Long userId2, String userType2);

    // 获取指定用户收到的未读消息
    List<Message> getUnreadMessages(Long userId, String userType);

    // 发送消息
    int sendMessage(Message message);

    // 标记消息为已读
    int markAsRead(Long userId, String userType);

    // 根据ID标记消息为已读
    int markMessageAsRead(Long id);
}