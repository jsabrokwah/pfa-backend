CREATE TABLE color_tag (
                           id BIGSERIAL PRIMARY KEY,
                           hex_code VARCHAR(7) NOT NULL UNIQUE,
                           label VARCHAR(255) NOT NULL UNIQUE
);

INSERT INTO color_tag (hex_code, label) VALUES
('#FF0000', 'Red'),
('#00FF00', 'Green'),
('#0000FF', 'Blue');