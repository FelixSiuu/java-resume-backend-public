ALTER TABLE `about`
    ADD COLUMN `paragraph_zh_hk` LONGTEXT NULL AFTER `paragraph`,
    ADD COLUMN `paragraph_zh_cn` LONGTEXT NULL AFTER `paragraph_zh_hk`;

ALTER TABLE `core_skills`
    ADD COLUMN `summary_zh_hk` VARCHAR(255) NULL AFTER `summary`,
    ADD COLUMN `summary_zh_cn` VARCHAR(255) NULL AFTER `summary_zh_hk`,
    ADD COLUMN `details_zh_hk` LONGTEXT NULL AFTER `details`,
    ADD COLUMN `details_zh_cn` LONGTEXT NULL AFTER `details_zh_hk`;

ALTER TABLE `working_experience`
    ADD COLUMN `job_title_zh_hk` VARCHAR(255) NULL AFTER `job_title`,
    ADD COLUMN `job_title_zh_cn` VARCHAR(255) NULL AFTER `job_title_zh_hk`,
    ADD COLUMN `company_zh_hk` VARCHAR(255) NULL AFTER `company`,
    ADD COLUMN `company_zh_cn` VARCHAR(255) NULL AFTER `company_zh_hk`,
    ADD COLUMN `location_zh_hk` VARCHAR(255) NULL AFTER `location`,
    ADD COLUMN `location_zh_cn` VARCHAR(255) NULL AFTER `location_zh_hk`;

ALTER TABLE `key_responsibilities`
    ADD COLUMN `title_zh_hk` VARCHAR(255) NULL AFTER `title`,
    ADD COLUMN `title_zh_cn` VARCHAR(255) NULL AFTER `title_zh_hk`,
    ADD COLUMN `responsibility_zh_hk` LONGTEXT NULL AFTER `responsibility`,
    ADD COLUMN `responsibility_zh_cn` LONGTEXT NULL AFTER `responsibility_zh_hk`;

ALTER TABLE `education`
    ADD COLUMN `degree_zh_hk` VARCHAR(255) NULL AFTER `degree`,
    ADD COLUMN `degree_zh_cn` VARCHAR(255) NULL AFTER `degree_zh_hk`,
    ADD COLUMN `major_zh_hk` VARCHAR(255) NULL AFTER `major`,
    ADD COLUMN `major_zh_cn` VARCHAR(255) NULL AFTER `major_zh_hk`,
    ADD COLUMN `institution_zh_hk` VARCHAR(255) NULL AFTER `institution`,
    ADD COLUMN `institution_zh_cn` VARCHAR(255) NULL AFTER `institution_zh_hk`,
    ADD COLUMN `location_zh_hk` VARCHAR(255) NULL AFTER `location`,
    ADD COLUMN `location_zh_cn` VARCHAR(255) NULL AFTER `location_zh_hk`;

ALTER TABLE `contact`
    ADD COLUMN `title_zh_hk` VARCHAR(100) NULL AFTER `title`,
    ADD COLUMN `title_zh_cn` VARCHAR(100) NULL AFTER `title_zh_hk`,
    ADD COLUMN `address_zh_hk` VARCHAR(255) NULL AFTER `address`,
    ADD COLUMN `address_zh_cn` VARCHAR(255) NULL AFTER `address_zh_hk`;

ALTER TABLE `projects`
    ADD COLUMN `name_zh_hk` VARCHAR(255) NULL AFTER `name`,
    ADD COLUMN `name_zh_cn` VARCHAR(255) NULL AFTER `name_zh_hk`,
    ADD COLUMN `value_zh_hk` TEXT NULL AFTER `value`,
    ADD COLUMN `value_zh_cn` TEXT NULL AFTER `value_zh_hk`,
    ADD COLUMN `summary_zh_hk` TEXT NULL AFTER `summary`,
    ADD COLUMN `summary_zh_cn` TEXT NULL AFTER `summary_zh_hk`;

ALTER TABLE `project_detail`
    ADD COLUMN `role_zh_hk` VARCHAR(255) NULL AFTER `role`,
    ADD COLUMN `role_zh_cn` VARCHAR(255) NULL AFTER `role_zh_hk`,
    ADD COLUMN `duration_zh_hk` VARCHAR(255) NULL AFTER `duration`,
    ADD COLUMN `duration_zh_cn` VARCHAR(255) NULL AFTER `duration_zh_hk`,
    ADD COLUMN `challenge_zh_hk` TEXT NULL AFTER `challenge`,
    ADD COLUMN `challenge_zh_cn` TEXT NULL AFTER `challenge_zh_hk`,
    ADD COLUMN `solution_zh_hk` TEXT NULL AFTER `solution`,
    ADD COLUMN `solution_zh_cn` TEXT NULL AFTER `solution_zh_hk`,
    ADD COLUMN `impact_zh_hk` TEXT NULL AFTER `impact`,
    ADD COLUMN `impact_zh_cn` TEXT NULL AFTER `impact_zh_hk`;

ALTER TABLE `project_images`
    ADD COLUMN `caption_zh_hk` TEXT NULL AFTER `caption`,
    ADD COLUMN `caption_zh_cn` TEXT NULL AFTER `caption_zh_hk`;
