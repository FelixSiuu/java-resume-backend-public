CREATE TABLE IF NOT EXISTS `contact_message` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` VARCHAR(255) NOT NULL COMMENT '用戶ID',
  `name` VARCHAR(255) NOT NULL COMMENT '姓名',
  `email` VARCHAR(255) NOT NULL COMMENT '訪客郵箱',
  `subject` VARCHAR(255) NULL COMMENT '標題/主題',
  `message` TEXT NOT NULL COMMENT 'Message 主要內容',
  `status` VARCHAR(32) NOT NULL DEFAULT 'NEW' COMMENT '該留言的已讀狀態',
  `notify_status` VARCHAR(32) NULL DEFAULT 'PENDING' COMMENT '通知狀態',
  `user_agent` VARCHAR(255) NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `fk_contact_message_user_id_idx` (`user_id` ASC) VISIBLE,
  CONSTRAINT `fk_contact_message_user_id`
    FOREIGN KEY (`user_id`)
    REFERENCES `user` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;