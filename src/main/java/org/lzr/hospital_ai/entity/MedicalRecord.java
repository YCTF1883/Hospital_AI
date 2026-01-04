package org.lzr.hospital_ai.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MedicalRecord {
    private Long id;
    private Long patientId;  // 患者ID
    private String doctorName; // 医生姓名
    private String diagnosis; // 诊断结果
    private String suggestion; // 医嘱建议
    private LocalDateTime createTime; // 创建时间
}