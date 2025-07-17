CREATE TABLE budget (
                        id BIGSERIAL PRIMARY KEY,
                        category_id BIGINT NOT NULL,
                        max_spending DOUBLE PRECISION NOT NULL,
                        color_tag_id BIGINT NOT NULL,
                        user_id BIGINT NOT NULL, -- Assuming a budget must always belong to a user
                        created_at DATE NOT NULL,

    -- Foreign key constraint for category
                        CONSTRAINT fk_budget_category
                            FOREIGN KEY (category_id)
                                REFERENCES categories (id)
                                ON DELETE CASCADE, -- Or ON DELETE RESTRICT, depending on your business logic

    -- Foreign key constraint for color_tag
                        CONSTRAINT fk_budget_color_tag
                            FOREIGN KEY (color_tag_id)
                                REFERENCES color_tag (id)
                                ON DELETE RESTRICT, -- Typically restrict deletion of a color tag if it's in use

    -- Foreign key constraint for user
                        CONSTRAINT fk_budget_user
                            FOREIGN KEY (user_id)
                                REFERENCES users (id)
                                ON DELETE CASCADE -- If a user is deleted, their budgets should also be deleted
);
