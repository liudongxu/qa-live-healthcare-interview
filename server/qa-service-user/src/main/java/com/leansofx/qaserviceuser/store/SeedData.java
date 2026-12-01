package com.leansofx.qaserviceuser.store;

import com.leansofx.qaserviceuser.model.Doctor;
import com.leansofx.qaserviceuser.model.PatientUser;
import com.leansofx.qaserviceuser.util.PasswordHasher;

import java.util.List;

public final class SeedData {

    private static final String PASSWORD_HASH = PasswordHasher.hash("123456");

    private SeedData() {
    }

    public static List<Doctor> doctors() {
        return List.of(
                new Doctor(
                        "doc001", "dr-zhang-wei", PASSWORD_HASH,
                        "张伟医生", "Dr. Wei Zhang",
                        "主任医师", "Chief Physician",
                        "心内科", "Cardiology",
                        "https://images.pexels.com/photos/5215024/pexels-photo-5215024.jpeg?auto=compress&cs=tinysrgb&w=400",
                        "15年临床经验", "15 years of clinical experience",
                        List.of("高血压", "冠心病", "心律失常"),
                        List.of("Hypertension", "Coronary heart disease", "Arrhythmia"),
                        true),
                new Doctor(
                        "doc002", "dr-li-na", PASSWORD_HASH,
                        "李娜医生", "Dr. Na Li",
                        "副主任医师", "Associate Chief Physician",
                        "儿科", "Pediatrics",
                        "https://images.pexels.com/photos/5327585/pexels-photo-5327585.jpeg?auto=compress&cs=tinysrgb&w=400",
                        "10年临床经验", "10 years of clinical experience",
                        List.of("儿童感冒", "儿童发育", "疫苗接种"),
                        List.of("Childhood cold", "Child development", "Vaccination"),
                        true),
                new Doctor(
                        "doc003", "dr-wang-qiang", PASSWORD_HASH,
                        "王强医生", "Dr. Qiang Wang",
                        "主治医师", "Attending Physician",
                        "骨科", "Orthopedics",
                        "https://images.pexels.com/photos/5452293/pexels-photo-5452293.jpeg?auto=compress&cs=tinysrgb&w=400",
                        "8年临床经验", "8 years of clinical experience",
                        List.of("骨折", "关节炎", "运动损伤"),
                        List.of("Fracture", "Arthritis", "Sports injury"),
                        true),
                new Doctor(
                        "doc004", "dr-liu-min", PASSWORD_HASH,
                        "刘敏医生", "Dr. Min Liu",
                        "主任医师", "Chief Physician",
                        "妇产科", "Obstetrics & Gynecology",
                        "https://images.pexels.com/photos/5452201/pexels-photo-5452201.jpeg?auto=compress&cs=tinysrgb&w=400",
                        "18年临床经验", "18 years of clinical experience",
                        List.of("孕期保健", "妇科炎症", "产后恢复"),
                        List.of("Prenatal care", "Gynecological inflammation", "Postpartum recovery"),
                        false),
                new Doctor(
                        "doc005", "dr-chen-jie", PASSWORD_HASH,
                        "陈杰医生", "Dr. Jie Chen",
                        "副主任医师", "Associate Chief Physician",
                        "消化内科", "Gastroenterology",
                        "https://images.pexels.com/photos/5215024/pexels-photo-5215024.jpeg?auto=compress&cs=tinysrgb&w=400",
                        "12年临床经验", "12 years of clinical experience",
                        List.of("胃炎", "肠道疾病", "肝病"),
                        List.of("Gastritis", "Intestinal disease", "Liver disease"),
                        true)
        );
    }

    public static PatientUser demoPatient() {
        return new PatientUser(
                "patient-demo", "patient_demo", PASSWORD_HASH,
                "演示患者", "1990-01-01", "", "2026-01-01 00:00:00");
    }
}
