package org.lzr.hospital_ai.service.impl;

import org.lzr.hospital_ai.entity.Notice;
import org.lzr.hospital_ai.mapper.NoticeMapper;
import org.lzr.hospital_ai.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public List<Notice> findAll() {
        return noticeMapper.findAll();
    }

    @Override
    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    @Override
    public int addNotice(Notice notice) {
        return noticeMapper.insert(notice);
    }

    @Override
    public int updateNotice(Notice notice) {
        return noticeMapper.update(notice);
    }

    @Override
    public int deleteNotice(Long id) {
        return noticeMapper.deleteById(id);
    }
}