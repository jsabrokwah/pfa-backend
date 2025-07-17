
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       first_name VARCHAR(255) NOT NULL,
                       last_name VARCHAR(255) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       current_balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
                       role VARCHAR(50) NOT NULL,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

----------------------------------------------------------------------


CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            is_custom BOOLEAN NOT NULL DEFAULT FALSE,
                            user_id BIGINT,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            UNIQUE (name, user_id),
                            FOREIGN KEY (user_id) REFERENCES users (id)
);

INSERT INTO categories (name, is_custom, user_id, created_at, updated_at) VALUES
                                                                              ('Food', FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                              ('Transport', FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                              ('Salary', FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                                                                              ('Utilities', FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

----------------------------------------------------------------------

CREATE TABLE transactions (
                              id BIGSERIAL PRIMARY KEY,
                              user_id BIGINT NOT NULL,
                              recipient_sender VARCHAR(255) NOT NULL,
                              amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
                              type VARCHAR(50) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE')),
                              category_id BIGINT NOT NULL,
                              transaction_date DATE NOT NULL,
                              is_recurring BOOLEAN NOT NULL DEFAULT FALSE,
                              frequency VARCHAR(50) CHECK (frequency IN ('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY')),
                              end_date DATE,
                              transaction_image VARCHAR(255),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (user_id) REFERENCES users (id),
                              FOREIGN KEY (category_id) REFERENCES categories (id)
);

----------------------------------------------------------------------

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_transactions_user_id ON transactions (user_id);
CREATE INDEX idx_transactions_category_id ON transactions (category_id);
CREATE INDEX idx_transactions_date ON transactions (transaction_date);
CREATE INDEX idx_categories_user_id ON categories (user_id);
CREATE INDEX idx_categories_name ON categories (name);