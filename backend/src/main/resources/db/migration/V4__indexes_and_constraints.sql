-- V4: Performance indexes for core queries
CREATE INDEX idx_tx_owner_deleted_occurred ON transactions (owner_user_id, deleted, occurred_at DESC);
CREATE INDEX idx_tx_workspace_visibility ON transactions (workspace_id, visibility);
CREATE INDEX idx_budgets_owner ON budgets (owner_user_id);
CREATE INDEX idx_goals_owner ON goals (owner_user_id);
CREATE INDEX idx_audit_workspace_created ON audit_events (workspace_id, created_at DESC);
CREATE INDEX idx_notif_user_read ON notifications (user_id, read_flag);
CREATE INDEX idx_sessions_token_hash ON user_sessions (refresh_token_hash);
