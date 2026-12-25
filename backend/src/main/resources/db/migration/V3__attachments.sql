-- V3: Transaction Attachments metadata
CREATE TABLE transaction_attachments (
    id VARCHAR(36) PRIMARY KEY,
    transaction_id VARCHAR(36) NOT NULL,
    owner_user_id VARCHAR(36) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    size_bytes BIGINT NOT NULL,
    storage_key VARCHAR(512) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_att_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_att_user FOREIGN KEY (owner_user_id) REFERENCES users(id)
);
