package com.leansofx.qaserviceuser.store;

import com.leansofx.qaserviceuser.db.Database;
import com.leansofx.qaserviceuser.model.Doctor;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class DoctorStore {

    private static final String INSERT = """
            INSERT INTO doctors (id, username, password_hash, name, name_en, title, title_en,
                                 department, department_en, avatar, experience, experience_en,
                                 specialties, specialties_en, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final Database database;
    private final List<Doctor> memoryDoctors = new ArrayList<>(SeedData.doctors());

    public DoctorStore(Database database) {
        this.database = database;
    }

    @PostConstruct
    public void initialize() {
        if (database.isMemory()) {
            return;
        }
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM doctors")) {
                if (result.next() && result.getInt(1) > 0) {
                    return;
                }
            }
            try (PreparedStatement insert = connection.prepareStatement(INSERT)) {
                for (Doctor doctor : SeedData.doctors()) {
                    insert.setString(1, doctor.id());
                    insert.setString(2, doctor.username());
                    insert.setString(3, doctor.passwordHash());
                    insert.setString(4, doctor.name());
                    insert.setString(5, doctor.nameEn());
                    insert.setString(6, doctor.title());
                    insert.setString(7, doctor.titleEn());
                    insert.setString(8, doctor.department());
                    insert.setString(9, doctor.departmentEn());
                    insert.setString(10, doctor.avatar());
                    insert.setString(11, doctor.experience());
                    insert.setString(12, doctor.experienceEn());
                    insert.setString(13, String.join(",", doctor.specialties()));
                    insert.setString(14, String.join(",", doctor.specialtiesEn()));
                    insert.setBoolean(15, doctor.isActive());
                    insert.addBatch();
                }
                insert.executeBatch();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("初始化医生数据失败：" + e.getMessage(), e);
        }
    }

    public List<Doctor> findAll() {
        if (database.isMemory()) {
            return List.copyOf(memoryDoctors);
        }
        List<Doctor> doctors = new ArrayList<>();
        try (Connection connection = database.connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT * FROM doctors ORDER BY id")) {
            while (result.next()) {
                doctors.add(map(result));
            }
            return doctors;
        } catch (SQLException e) {
            throw new IllegalStateException("查询医生列表失败：" + e.getMessage(), e);
        }
    }

    public Optional<Doctor> findByUsername(String username) {
        if (database.isMemory()) {
            return memoryDoctors.stream().filter(d -> d.username().equals(username)).findFirst();
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM doctors WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询医生失败：" + e.getMessage(), e);
        }
    }

    private Doctor map(ResultSet result) throws SQLException {
        return new Doctor(
                result.getString("id"),
                result.getString("username"),
                result.getString("password_hash"),
                result.getString("name"),
                result.getString("name_en"),
                result.getString("title"),
                result.getString("title_en"),
                result.getString("department"),
                result.getString("department_en"),
                result.getString("avatar"),
                result.getString("experience"),
                result.getString("experience_en"),
                split(result.getString("specialties")),
                split(result.getString("specialties_en")),
                result.getBoolean("is_active"));
    }

    private List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
