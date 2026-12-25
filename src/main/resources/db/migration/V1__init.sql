CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,
                       username VARCHAR(20) NOT NULL,
                       email VARCHAR(100) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       nickname VARCHAR(20) NOT NULL,
                       avatar_url VARCHAR(500) DEFAULT NULL,
                       bio VARCHAR(200) DEFAULT NULL,
                       gender VARCHAR(16) NOT NULL DEFAULT 'SECRET',
                       ip_region VARCHAR(50) DEFAULT NULL,
                       role VARCHAR(20) NOT NULL DEFAULT 'USER',
                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                       last_login_at DATETIME DEFAULT NULL,
                       created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       PRIMARY KEY (id),
                       UNIQUE KEY uk_users_username (username),
                       UNIQUE KEY uk_users_email (email),
                       KEY idx_users_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE user_sessions (
                               id BIGINT NOT NULL AUTO_INCREMENT,
                               user_id BIGINT NOT NULL,
                               refresh_token_hash CHAR(64) NOT NULL,
                               expires_at DATETIME NOT NULL,
                               revoked_at DATETIME DEFAULT NULL,
                               ip VARCHAR(45) DEFAULT NULL,
                               user_agent VARCHAR(255) DEFAULT NULL,
                               created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               PRIMARY KEY (id),
                               UNIQUE KEY uk_sessions_token (refresh_token_hash),
                               KEY idx_sessions_user (user_id),
                               KEY idx_sessions_expire (expires_at),
                               CONSTRAINT fk_sessions_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;