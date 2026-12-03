CREATE TABLE IF NOT EXISTS `project_images` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `project_id` INT NOT NULL COMMENT '關聯 projects.id',
  `image_path` VARCHAR(255) NOT NULL COMMENT '圖片相對路徑',
  `caption` TEXT NULL COMMENT '圖片 caption',
  `is_hero` TINYINT NOT NULL DEFAULT 0 COMMENT '是否作為封面圖片',
  `only_one_hero` INT GENERATED ALWAYS AS (IF(is_hero = 1, project_id, NULL)) VIRTUAL
    COMMENT '當 is_hero 為 true，該值等於 project_id',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uk_project_id_image_path` (`project_id` ASC, `image_path` ASC),
  UNIQUE INDEX `uk_only_one_hero` (`only_one_hero` ASC),
  CONSTRAINT `fk_project_images_projects_id`
    FOREIGN KEY (`project_id`)
    REFERENCES `projects` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE
);