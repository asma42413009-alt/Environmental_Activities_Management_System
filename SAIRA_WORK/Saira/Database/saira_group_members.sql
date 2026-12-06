-- Run this in phpMyAdmin after selecting the eams database.
-- The groups and users tables are created by the other project modules.

CREATE TABLE IF NOT EXISTS group_members (
    id INT NOT NULL AUTO_INCREMENT,
    group_id INT NOT NULL,
    user_id INT NOT NULL,
    joined_on DATE NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_group_user (group_id, user_id),
    CONSTRAINT fk_group_members_group
        FOREIGN KEY (group_id) REFERENCES `groups` (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_group_members_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;
