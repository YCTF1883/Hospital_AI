package org.lzr.hospital_ai.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Message {
    private Long id;
    private Long senderId;      // 发送者ID（用户ID）
    private String senderType;  // 发送者类型：PATIENT, DOCTOR
    private Long receiverId;    // 接收者ID（用户ID）
    private String receiverType; // 接收者类型：PATIENT, DOCTOR
    private String content;     // 消息内容
    private LocalDateTime createTime; // 创建时间
    private Boolean isRead;     // 是否已读
}