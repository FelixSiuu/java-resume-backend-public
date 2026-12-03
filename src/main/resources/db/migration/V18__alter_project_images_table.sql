ALTER TABLE `project_images`
ADD COLUMN `content_type` VARCHAR(50) NOT NULL COMMENT '文件類型' AFTER `image_path`,
ADD COLUMN `file_size` INT NOT NULL COMMENT '文件字節數' AFTER `content_type` ;