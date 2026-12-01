package com.leansofx.qaserviceuser.store;

import com.leansofx.qaserviceuser.db.Database;
import com.leansofx.qaserviceuser.model.AuthToken;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private final Database database;
    private final Map<String, AuthToken> memoryTokens = new ConcurrentHashMap<>();

    public TokenStore(Database database) {
        this.database = database;
    }

    public void save(AuthToken token) {
        if (database.isMemory()) {
            deleteExpired();
            memoryTokens.put(token.token(), token);
            return;
        }
        String sql = """
                INSERT INTO auth_tokens (token, user_id, username, expires_at)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), username = VALUES(username), expires_at = VALUES(expires_at)
                """;
        try (Connection connection = database.connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, token.token());
            statement.setString(2, token.userId());
            statement.setString(3, token.username());
            statement.setTimestamp(4, Timestamp.from(token.expiresAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("保存登录令牌失败：" + e.getMessage(), e);
        }
    }

    public Optional<AuthToken> find(String token) {
        if (database.isMemory()) {
            AuthToken found = memoryTokens.get(token);
            if (found != null && found.isExpired()) {
                memoryTokens.remove(token);
                return Optional.empty();
            }
            return Optional.ofNullable(found);
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT token, user_id, username, expires_at FROM auth_tokens WHERE token = ?")) {
            statement.setString(1, token);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                AuthToken found = new AuthToken(
                        result.getString("token"),
                        result.getString("user_id"),
                        result.getString("username"),
                        result.getTimestamp("expires_at").toInstant());
                if (found.isExpired()) {
                    delete(token);
                    return Optional.empty();
                }
                return Optional.of(found);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("查询登录令牌失败：" + e.getMessage(), e);
        }
    }

    public void delete(String token) {
        if (database.isMemory()) {
            memoryTokens.remove(token);
            return;
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM auth_tokens WHERE token = ?")) {
            statement.setString(1, token);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("删除登录令牌失败：" + e.getMessage(), e);
        }
    }

    public void deleteExpired() {
        Instant now = Instant.now();
        if (database.isMemory()) {
            memoryTokens.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
            return;
        }
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM auth_tokens WHERE expires_at < ?")) {
            statement.setTimestamp(1, Timestamp.from(now));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("清理过期令牌失败：" + e.getMessage(), e);
        }
    }
}
