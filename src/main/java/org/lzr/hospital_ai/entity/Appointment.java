package org.lzr.hospital_ai.entity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Appointment {
    private Long id;
    private Long patientId;  // 对应 sys_user 的 id
    private Long doctorId;   // 对应 sys_doctor 的 id
    private String apptTime; // 预约时间段
    private String symptoms; // 症状描述
    private Integer status;  // 0-待就诊，1-已完成，2-已取消

    // 冗余字段方便前端显示
    private String patientName;
    private String doctorName;
    private String deptName;
}