-- ============================================================================
-- 字典表历史列删除迁移脚本（删除类别/数据的父子字段与旧名称字段）
-- 文件：sql/dict_drop_legacy_columns_migration.sql
-- 适用：MySQL 5.7 / 8.0
--
-- 【目标】
--   删除 sys_dict 中已下线的两个历史列及父ID索引，使表结构与新代码一致：
--     parent_id、dict_name、idx_sys_dict_parent_id
--   类别节点继续通过 dict_category = 'dict_category' 识别；
--   数据节点通过 dict_category = 类别节点 dict_value 识别。
--
-- 【前置条件（必须）】
--   1. 已执行 sql/dict_semantics_normalization_migration.sql；
--   2. 规范化脚本文末验证查询全部通过；
--   3. 已使用 mysqldump 完成数据库备份；
--   4. 已停止字典管理写操作（建议低峰期执行）。
--
-- 【执行方式】
--   在目标业务库中执行；脚本使用存储过程做检查与幂等保护，
--   MySQL CLI / Navicat / DataGrip 均支持 DELIMITER。
--
--   脚本可重复执行：
--     - 两列已删除时直接跳过；
--     - 仅剩一列时只删除仍存在的列。
--   任一语义检查不通过时，存储过程会 SIGNAL 中止，不会执行删列。
--
-- 【执行后】
--   重启应用，或调用 POST /system/dict/refreshCache 重建字典缓存。
-- ============================================================================

DROP PROCEDURE IF EXISTS tmp_drop_dict_legacy_columns;

DELIMITER $$

CREATE PROCEDURE tmp_drop_dict_legacy_columns()
BEGIN
    DECLARE v_schema VARCHAR(64);
    DECLARE v_table_exists INT DEFAULT 0;
    DECLARE v_has_parent INT DEFAULT 0;
    DECLARE v_has_dict_name INT DEFAULT 0;
    DECLARE v_has_parent_index INT DEFAULT 0;
    DECLARE v_invalid BIGINT DEFAULT 0;
    DECLARE v_sql LONGTEXT;

    SET v_schema = DATABASE();

    IF v_schema IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '请先 USE 目标业务库后再执行本脚本';
    END IF;

    SELECT COUNT(*)
    INTO v_table_exists
    FROM information_schema.TABLES
    WHERE TABLE_SCHEMA = v_schema
      AND TABLE_NAME = 'sys_dict';

    IF v_table_exists = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'sys_dict 表不存在，请确认数据库与表名';
    END IF;

    SELECT COUNT(*)
    INTO v_has_parent
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = v_schema
      AND TABLE_NAME = 'sys_dict'
      AND COLUMN_NAME = 'parent_id';

    SELECT COUNT(*)
    INTO v_has_dict_name
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = v_schema
      AND TABLE_NAME = 'sys_dict'
      AND COLUMN_NAME = 'dict_name';

    SELECT COUNT(*)
    INTO v_has_parent_index
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = v_schema
      AND TABLE_NAME = 'sys_dict'
      AND INDEX_NAME = 'idx_sys_dict_parent_id';

    IF v_has_parent = 0 AND v_has_dict_name = 0 THEN
        SELECT 'sys_dict 已无历史列，无需执行删除' AS result;
    ELSE
        -- --------------------------------------------------------------------
        -- 1. 语义检查：类别节点
        -- --------------------------------------------------------------------
        SELECT COUNT(*)
        INTO v_invalid
        FROM sys_dict
        WHERE dict_category = 'dict_category'
          AND deleted = 0
          AND (
            COALESCE(TRIM(dict_label), '') = ''
                OR COALESCE(TRIM(dict_value), '') = ''
            );

        IF v_invalid > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '存在类别名称或类别编码为空的类别节点，请先修复或恢复备份';
        END IF;

        SELECT COUNT(*)
        INTO v_invalid
        FROM (SELECT dict_value
              FROM sys_dict
              WHERE dict_category = 'dict_category'
                AND deleted = 0
                AND dict_value IS NOT NULL
                AND dict_value <> ''
              GROUP BY dict_value
              HAVING COUNT(*) > 1) duplicate_category;

        IF v_invalid > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '存在重复的类别编码，请先修复或恢复备份';
        END IF;

        -- --------------------------------------------------------------------
        -- 2. 语义检查：数据节点
        -- --------------------------------------------------------------------
        SELECT COUNT(*)
        INTO v_invalid
        FROM sys_dict
        WHERE dict_category <> 'dict_category'
          AND deleted = 0
          AND (
            COALESCE(TRIM(dict_category), '') = ''
                OR COALESCE(TRIM(dict_label), '') = ''
                OR COALESCE(TRIM(dict_value), '') = ''
            );

        IF v_invalid > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '存在类别编码、标签或键值为空的数据节点，请先修复或恢复备份';
        END IF;

        SELECT COUNT(*)
        INTO v_invalid
        FROM sys_dict d
                 LEFT JOIN sys_dict c
                           ON c.dict_category = 'dict_category'
                               AND c.deleted = 0
                               AND c.dict_value = d.dict_category
        WHERE d.dict_category <> 'dict_category'
          AND d.deleted = 0
          AND c.id IS NULL;

        IF v_invalid > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '存在找不到所属类别的数据节点，请先修复或恢复备份';
        END IF;

        -- --------------------------------------------------------------------
        -- 3. 历史字段检查：旧名称字段是否仍承载唯一名称
        -- --------------------------------------------------------------------
        IF v_has_dict_name > 0 THEN
            SET v_sql = 'SELECT COUNT(*) INTO @tmp_dict_invalid
                         FROM sys_dict
                         WHERE deleted = 0
                           AND COALESCE(TRIM(dict_label), '''') = ''''
                           AND COALESCE(TRIM(dict_name), '''') <> ''''';
            PREPARE stmt FROM v_sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
            SET v_invalid = @tmp_dict_invalid;

            IF v_invalid > 0 THEN
                SIGNAL SQLSTATE '45000'
                    SET MESSAGE_TEXT = '存在仅旧名称字段有值、dict_label 为空的行，请先迁移名称到 dict_label';
            END IF;
        END IF;

        -- --------------------------------------------------------------------
        -- 4. 历史字段检查：父子字段与类别编码是否一致
        -- --------------------------------------------------------------------
        IF v_has_parent > 0 THEN
            SET v_sql = 'SELECT COUNT(*) INTO @tmp_dict_invalid
                         FROM sys_dict d
                                  LEFT JOIN sys_dict c
                                            ON c.id = d.parent_id
                                                AND c.dict_category = ''dict_category''
                                                AND c.deleted = 0
                         WHERE d.dict_category <> ''dict_category''
                           AND d.deleted = 0
                           AND (
                                 d.parent_id = 0
                                 OR c.id IS NULL
                                 OR NOT (d.dict_category <=> c.dict_value)
                             )';
            PREPARE stmt FROM v_sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
            SET v_invalid = @tmp_dict_invalid;

            IF v_invalid > 0 THEN
                SIGNAL SQLSTATE '45000'
                    SET MESSAGE_TEXT = '存在父子字段与类别编码不一致的数据节点，请先核对并修复归属';
            END IF;
        END IF;

        -- --------------------------------------------------------------------
        -- 5. 幂等删除索引与历史列
        -- --------------------------------------------------------------------
        IF v_has_parent_index > 0 THEN
            SET v_sql = 'ALTER TABLE sys_dict DROP INDEX idx_sys_dict_parent_id';
            PREPARE stmt FROM v_sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;

        IF v_has_parent > 0 THEN
            SET v_sql = 'ALTER TABLE sys_dict DROP COLUMN parent_id';
            PREPARE stmt FROM v_sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;

        IF v_has_dict_name > 0 THEN
            SET v_sql = 'ALTER TABLE sys_dict DROP COLUMN dict_name';
            PREPARE stmt FROM v_sql;
            EXECUTE stmt;
            DEALLOCATE PREPARE stmt;
        END IF;

        SELECT 'sys_dict 历史列删除完成' AS result;
    END IF;
END$$

DELIMITER ;

CALL tmp_drop_dict_legacy_columns();

-- 确认执行成功后，可手工清理临时存储过程；
-- 失败时保留该过程，修复数据后再次 CALL 即可。
-- DROP PROCEDURE IF EXISTS tmp_drop_dict_legacy_columns;

-- ============================================================================
-- 6. 执行后验证
-- ============================================================================
-- 6.1 结构：应只剩 id、dict_category、dict_label、dict_value 等业务列
SHOW COLUMNS FROM sys_dict;

-- 6.2 索引：不应再出现 idx_sys_dict_parent_id
SHOW INDEX FROM sys_dict;

-- 6.3 数据抽样
SELECT id, dict_category, dict_label, dict_value, dict_sort, status, deleted
FROM sys_dict
ORDER BY dict_category, dict_sort, id;

-- 6.4 行数统计（与执行前对比）
SELECT SUM(CASE WHEN dict_category = 'dict_category' THEN 1 ELSE 0 END)  AS category_rows,
       SUM(CASE WHEN dict_category <> 'dict_category' THEN 1 ELSE 0 END) AS data_rows,
       COUNT(*)                                                          AS total_rows
FROM sys_dict;

-- ============================================================================
-- 7. 回滚说明
-- ============================================================================
-- 首选方案：使用执行前的 mysqldump 备份恢复。
--
-- 若必须做结构级回滚，可按以下顺序执行（假设两列均已删除）：
--
-- ALTER TABLE sys_dict
--     ADD COLUMN parent_id bigint(20) DEFAULT 0 COMMENT '父字典ID（0为字典类别节点）' AFTER id,
--     ADD COLUMN dict_name varchar(100) DEFAULT '' COMMENT '字典名称（类别节点）' AFTER parent_id;
--
-- UPDATE sys_dict
-- SET parent_id = 0,
--     dict_name = dict_label
-- WHERE dict_category = 'dict_category';
--
-- UPDATE sys_dict d
--     JOIN sys_dict c
--     ON c.dict_category = 'dict_category'
--         AND c.deleted = 0
--         AND c.dict_value = d.dict_category
-- SET d.parent_id = c.id,
--     d.dict_name = ''
-- WHERE d.dict_category <> 'dict_category';
--
-- CREATE INDEX idx_sys_dict_parent_id ON sys_dict (parent_id);
--
-- 注意：
--   1. 旧名称字段已删除，回滚只能按 dict_label 重建类别名称；
--   2. 找不到所属类别的数据节点回滚后 parent_id 仍为 0，需要人工补录归属；
--   3. 回滚后需重启应用或刷新字典缓存。
-- ============================================================================
