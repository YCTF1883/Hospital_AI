package org.lzr.hospital_ai.entity;
import lombok.Data;
import java.util.Date;

@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private Date createTime;
}