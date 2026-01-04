package org.lzr.hospital_ai.mapper;

import org.apache.ibatis.annotations.*;
import org.lzr.hospital_ai.entity.Message;
import java.util.List;

@Mapper
public interface MessageMapper {
    // 获取两个用户之间的聊天记录
    @Select("SELECT * FROM biz_message WHERE " +
            "(sender_id = #{userId1} AND receiver_id = #{userId2} AND sender_type = #{userType1} AND receiver_type = #{userType2}) " +
            "OR " +
            "(sender_id = #{userId2} AND receiver_id = #{userId1} AND sender_type = #{userType2} AND receiver_type = #{userType1}) " +
            "ORDER BY create_time ASC")
    List<Message> getChatHistory(@Param("userId1") Long userId1, 
                                @Param("userType1") String userType1,
                                @Param("userId2") Long userId2, 
                                @Param("userType2") String userType2);

    // 获取指定用户收到的未读消息
    @Select("SELECT * FROM biz_message WHERE receiver_id = #{userId} AND receiver_type = #{userType} AND is_read = 0 ORDER BY create_time DESC")
    List<Message> getUnreadMessages(@Param("userId") Long userId, @Param("userType") String userType);

    // 获取指定用户收到的所有消息
    @Select("SELECT * FROM biz_message WHERE receiver_id = #{userId} AND receiver_type = #{userType} ORDER BY create_time DESC LIMIT #{limit}")
    List<Message> getReceivedMessages(@Param("userId") Long userId, @Param("userType") String userType, @Param("limit") int limit);

    // 获取指定用户发送的所有消息
    @Select("SELECT * FROM biz_message WHERE sender_id = #{userId} AND sender_type = #{userType} ORDER BY create_time DESC LIMIT #{limit}")
    List<Message> getSentMessages(@Param("userId") Long userId, @Param("userType") String userType, @Param("limit") int limit);

    // 发送消息
    @Insert("INSERT INTO biz_message(sender_id, sender_type, receiver_id, receiver_type, content, create_time, is_read) " +
            "VALUES(#{message.senderId}, #{message.senderType}, #{message.receiverId}, #{message.receiverType}, #{message.content}, NOW(), 0)")
    @Options(useGeneratedKeys = true, keyProperty = "message.id")
    int sendMessage(@Param("message") Message message);

    // 标记消息为已读
    @Update("UPDATE biz_message SET is_read = 1 WHERE receiver_id = #{userId} AND receiver_type = #{userType} AND is_read = 0")
    int markAsRead(@Param("userId") Long userId, @Param("userType") String userType);

    // 根据ID标记消息为已读
    @Update("UPDATE biz_message SET is_read = 1 WHERE id = #{id}")
    int markMessageAsRead(@Param("id") Long id);
}