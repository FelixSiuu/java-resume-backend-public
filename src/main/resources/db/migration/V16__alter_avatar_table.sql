ALTER TABLE `avatar`
ADD COLUMN `image_path` VARCHAR(255) NULL COMMENT '存儲圖片路徑' AFTER `image_data`,
CHANGE COLUMN `image_data` `image_data` LONGBLOB NULL COMMENT '存儲圖片二進制' ;