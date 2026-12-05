CREATE TABLE repair_services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    created_date DATE NOT NULL,
    provider_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_repair_services_provider FOREIGN KEY (provider_id) REFERENCES users (id),
    CONSTRAINT uk_repair_services_provider_category_title UNIQUE (provider_id, category, title),
    INDEX ix_repair_services_provider_date (provider_id, created_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO permissions (id, description) VALUES
    (3, 'ROLE_REGISTER_REPAIR_SERVICE'),
    (4, 'ROLE_REMOVE_REPAIR_SERVICE'),
    (5, 'ROLE_SEARCH_REPAIR_SERVICE');

INSERT INTO user_permissions (user_id, permission_id)
SELECT u.id, p.id
FROM users u
CROSS JOIN permissions p
WHERE u.profile = 'PRESTADOR' AND p.id IN (3, 4, 5);
