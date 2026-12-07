-- A foto pertence à solicitação e é removida junto com ela.
CREATE TABLE repair_request_photos (
    request_id BIGINT NOT NULL,
    position_index INT NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    image_data MEDIUMBLOB NOT NULL,
    PRIMARY KEY (request_id, position_index),
    CONSTRAINT fk_repair_request_photos_request FOREIGN KEY (request_id)
        REFERENCES repair_requests (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
