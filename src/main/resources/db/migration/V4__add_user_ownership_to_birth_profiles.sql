ALTER TABLE birth_profiles
    ADD COLUMN user_id BIGINT;

ALTER TABLE birth_profiles
    ADD CONSTRAINT fk_birth_profiles_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE;

CREATE INDEX idx_birth_profiles_user_id
    ON birth_profiles(user_id);
