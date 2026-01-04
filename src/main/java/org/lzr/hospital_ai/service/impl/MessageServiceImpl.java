package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.Message;
import org.lzr.hospital_ai.mapper.MessageMapper;
import org.lzr.hospital_ai.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    @Autowired
    private MessageMapper messageMapper;

    @Override
    public List<Message> getChatHistory(Long userId1, String userType1, Long userId2, String userType2) {
        return messageMapper.getChatHistory(userId1, userType1, userId2, userType2);
    }

    @Override
    public List<Message> getUnreadMessages(Long userId, String userType) {
        return messageMapper.getUnreadMessages(userId, userType);
    }

    @Override
    public int sendMessage(Message message) {
        return messageMapper.sendMessage(message);
    }

    @Override
    public int markAsRead(Long userId, String userType) {
        return messageMapper.markAsRead(userId, userType);
    }

    @Override
    public int markMessageAsRead(Long id) {
        return messageMapper.markMessageAsRead(id);
    }
}