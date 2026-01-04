package org.lzr.hospital_ai.service;

import org.lzr.hospital_ai.entity.Notice;

import java.util.List;

public interface NoticeService {
    List<Notice> findAll();
    Notice findById(Long id);
    int addNotice(Notice notice);
    int updateNotice(Notice notice);
    int deleteNotice(Long id);
}