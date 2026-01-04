package org.lzr.hospital_ai.entity;
import lombok.Data;

@Data
public class Doctor {
    private Long id;
    private Long deptId;    // 外键：关联科室ID
    private String name;
    private String title;   // 职称
    private String specialty; // 擅长
    private Double fee;     // 挂号费

    // 冗余字段，方便显示
    private String deptName;
}