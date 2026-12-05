CREATE TABLE repair_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    created_date DATE NOT NULL,
    requester_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_repair_requests_requester FOREIGN KEY (requester_id) REFERENCES users (id),
    INDEX ix_repair_requests_requester_date (requester_id, created_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO permissions (id, description) VALUES
    (6, 'ROLE_REGISTER_REPAIR_REQUEST'),
    (7, 'ROLE_REMOVE_REPAIR_REQUEST'),
    (8, 'ROLE_SEARCH_REPAIR_REQUEST');

INSERT INTO user_permissions (user_id, permission_id)
SELECT u.id, p.id
FROM users u
CROSS JOIN permissions p
WHERE u.profile = 'MORADOR' AND p.id IN (6, 7, 8);
