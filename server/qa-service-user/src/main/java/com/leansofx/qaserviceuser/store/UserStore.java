package com.leansofx.qaserviceuser.store;

import com.leansofx.qaserviceuser.db.Database;
import com.leansofx.qaserviceuser.model.PatientUser;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class UserStore {

    private static final String INSERT = """
            INSERT INTO patient_users (id, username, password_hash, display_name, birthday, phone)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private final Database database;
    private final List<PatientUser> memoryUsers = new ArrayList<>();

    public UserStore(Database database) {
        this.database = database;
    }

    @PostConstruct
    public void initialize() {
        if (database.isMemory()) {
            memoryUsers.add(SeedData.demoPatient());
            return;
        }
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            try (ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM patient_users")) {
                if (result.next() && result.getInt(1) > 0) {
                    return;
                }
            }
            save(SeedData.demoPatient());
        } catch (SQLException e) {
            throw new IllegalStateException("初始化患者用户失败：" + e.getMessage(), e);
        }
    }

    public PatientUser save(PatientUser user) {
        if (database.isMemory()) {
            memoryUsers.removeIf(item -> item.username().equals(user.username()));
            memoryUsers.add(user);
            return user;
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, user.id());
            statement.setString(2, user.username());
            statement.setString(3, user.passwordHash());
            statement.setString(4, user.displayName());
            setNullable(statement, 5, user.birthday());
            setNullable(statement, 6, user.phone());
            statement.executeUpdate();
            return user;
        } catch (SQLException e) {
            throw new IllegalStateException("保存患者用户失败：" + e.getMessage(), e);
        }
    }

    public Optional<PatientUser> findByUsername(String username) {
        if (database.isMemory()) {
            return memoryUsers.stream().filter(user -> user.username().equals(username)).findFirst();
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM patient_users WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询患者用户失败：" + e.getMessage(), e);
        }
    }

    public Optional<PatientUser> findById(String id) {
        if (database.isMemory()) {
            return memoryUsers.stream().filter(user -> user.id().equals(id)).findFirst();
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM patient_users WHERE id = ?")) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询患者用户失败：" + e.getMessage(), e);
        }
    }

    private void setNullable(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private PatientUser map(ResultSet result) throws SQLException {
        return new PatientUser(
                result.getString("id"),
                result.getString("username"),
                result.getString("password_hash"),
                result.getString("display_name"),
                result.getString("birthday"),
                result.getString("phone"),
                result.getString("created_at"));
    }
}
