-- PennyWise Extended Schema (V2): Invitations, Shares, Recurring, Goals, AI, Notifications, System Categories

ALTER TABLE users ADD COLUMN role VARCHAR(32) NOT NULL DEFAULT 'USER';
ALTER TABLE users ADD COLUMN notify_email BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ADD COLUMN notify_push BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE verification_tokens (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    purpose VARCHAR(32) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vt_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE recurring_rules (
    id VARCHAR(36) PRIMARY KEY,
    owner_user_id VARCHAR(36) NOT NULL,
    category_id VARCHAR(36),
    type VARCHAR(16) NOT NULL,
    amount_minor BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    title VARCHAR(160) NOT NULL,
    frequency VARCHAR(16) NOT NULL,
    next_run_at DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rr_owner FOREIGN KEY (owner_user_id) REFERENCES users(id)
);

CREATE TABLE goal_contributions (
    id VARCHAR(36) PRIMARY KEY,
    goal_id VARCHAR(36) NOT NULL,
    contributor_user_id VARCHAR(36) NOT NULL,
    amount_minor BIGINT NOT NULL,
    note VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gc_goal FOREIGN KEY (goal_id) REFERENCES goals(id),
    CONSTRAINT fk_gc_user FOREIGN KEY (contributor_user_id) REFERENCES users(id)
);

CREATE TABLE workspace_invitations (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) NOT NULL,
    invited_by_user_id VARCHAR(36) NOT NULL,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wi_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id),
    CONSTRAINT fk_wi_inviter FOREIGN KEY (invited_by_user_id) REFERENCES users(id)
);

CREATE TABLE record_shares (
    id VARCHAR(36) PRIMARY KEY,
    workspace_id VARCHAR(36) NOT NULL,
    entity_type VARCHAR(24) NOT NULL,
    entity_id VARCHAR(36) NOT NULL,
    shared_by_user_id VARCHAR(36) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMP,
    CONSTRAINT fk_rs_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id),
    CONSTRAINT fk_rs_user FOREIGN KEY (shared_by_user_id) REFERENCES users(id)
);

CREATE TABLE ai_conversations (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    workspace_id VARCHAR(36),
    title VARCHAR(160) NOT NULL,
    include_workspace_context BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aic_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE ai_messages (
    id VARCHAR(36) PRIMARY KEY,
    conversation_id VARCHAR(36) NOT NULL,
    role VARCHAR(16) NOT NULL,
    content TEXT NOT NULL,
    source_period VARCHAR(64),
    suggestion_json TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aim_conv FOREIGN KEY (conversation_id) REFERENCES ai_conversations(id)
);

CREATE TABLE notifications (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(160) NOT NULL,
    body TEXT NOT NULL,
    read_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE device_tokens (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    platform VARCHAR(16) NOT NULL,
    token VARCHAR(512) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dt_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Seed system categories
INSERT INTO categories (id, user_id, name, type, icon, color, is_system) VALUES
('cat-groceries', NULL, 'Groceries', 'EXPENSE', 'shopping-cart', '#1B6B46', TRUE),
('cat-dining', NULL, 'Dining', 'EXPENSE', 'utensils', '#855400', TRUE),
('cat-housing', NULL, 'Housing', 'EXPENSE', 'home', '#004352', TRUE),
('cat-utilities', NULL, 'Utilities', 'EXPENSE', 'zap', '#2F3B65', TRUE),
('cat-transport', NULL, 'Transport', 'EXPENSE', 'car', '#0F5C6E', TRUE),
('cat-health', NULL, 'Healthcare', 'EXPENSE', 'heart', '#BA1A1A', TRUE),
('cat-salary', NULL, 'Salary', 'INCOME', 'briefcase', '#1B6B46', TRUE),
('cat-freelance', NULL, 'Freelance', 'INCOME', 'laptop', '#004352', TRUE),
('cat-savings', NULL, 'Savings', 'SAVINGS', 'piggy-bank', '#2F3B65', TRUE),
('cat-transfer', NULL, 'Transfer', 'TRANSFER', 'arrow-left-right', '#70787C', TRUE);
