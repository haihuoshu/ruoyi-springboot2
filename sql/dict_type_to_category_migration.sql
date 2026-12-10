-- ============================================================================
-- 字典类型 → 字典类别 数据库迁移脚本
-- 文件：sql/dict_type_to_category_migration.sql
-- 适用：MySQL 5.7 / 8.0（在目标业务库中执行，如需可先取消下一行注释）
-- -- USE `ry-vue`;
--
-- 【结构说明（必读）】
-- 上游若依原版采用 sys_dict_type（字典类型表）+ sys_dict_data（字典数据表）双表结构；
-- 本仓库已在字典模块重构中（见 sql/ry_20261117.sql）将两表合并为单表 sys_dict：
--   - parent_id = 0 的行为字典类别节点（原 sys_dict_type 记录）
--   - parent_id <> 0 的行为字典数据节点（原 sys_dict_data 记录）
-- 因此本脚本针对当前实际结构执行：
--   1) sys_dict.dict_type 列改名为 dict_category（保留 varchar(100)、默认值 ''）；
--   2) 唯一索引 uk_dict_type_value 更名为 uk_dict_category_value；
--   3) 列注释 / 表注释中的「字典类型」文案统一改为「字典类别」；
--   4) sys_menu 中菜单名称「字典类型」→「字典类别」，
--      path / component 如含 system/dict/type 前缀，同步替换为 system/dict/category
--      （权限标识 system:dict:* 与 Redis 缓存前缀 sys_dict: 不变）。
--
-- 原版契约中的 RENAME TABLE sys_dict_type → sys_dict_category 及
-- sys_dict_data.dict_type 列改名，对当前合并结构不适用；等价参考语句见文末
-- 「附：旧版双表结构兼容（仅注释，不执行）」。
--
-- 【执行前】
--   1. 备份数据库（mysqldump）。
--   2. 确认当前库为合并后结构：sys_dict 表存在且含 dict_type 列；
--      若库中仍为旧版 sys_dict_type / sys_dict_data 双表，请先升级到本代码版本
--      对应的合并结构（当前后端代码不读取旧双表）。
--   3. 本脚本仅需执行一次。
--
-- 【执行后】
--   重启应用。SysDictServiceImpl 启动时会清空并重建 sys_dict:* 字典缓存，
--   旧缓存中的 dictType 字段会被自动淘汰，无需手工清理 Redis。
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. 列改名：dict_type → dict_category（保留类型与默认值，注释改为「字典类别」）
-- ----------------------------------------------------------------------------
ALTER TABLE sys_dict
    CHANGE COLUMN dict_type dict_category varchar(100) DEFAULT '' COMMENT '字典类别';

-- ----------------------------------------------------------------------------
-- 2. 相关列注释同步（类型/默认值保持不变，仅更新注释文案）
-- ----------------------------------------------------------------------------
ALTER TABLE sys_dict
    MODIFY COLUMN parent_id bigint(20) DEFAULT 0 COMMENT '父字典ID（0为字典类别节点）',
    MODIFY COLUMN dict_name varchar(100) DEFAULT '' COMMENT '字典名称（类别节点）',
    MODIFY COLUMN dict_value varchar(100) DEFAULT '' COMMENT '字典键值（数据节点，类别节点为空串）';

-- ----------------------------------------------------------------------------
-- 3. 唯一索引更名：uk_dict_type_value → uk_dict_category_value
--    （列已改名，索引自动指向新列；此处仅重建索引名。MySQL 5.7 不支持 RENAME INDEX，
--      故采用 DROP + ADD；若当前库索引名不同，请先核对后再执行）
-- ----------------------------------------------------------------------------
ALTER TABLE sys_dict
    DROP INDEX uk_dict_type_value,
    ADD UNIQUE KEY uk_dict_category_value (dict_category, dict_value);

-- ----------------------------------------------------------------------------
-- 4. 表注释（本仓库表注释为「字典表」，无需变更；如存量库为「字典类型表」，一并修正）
-- ----------------------------------------------------------------------------
ALTER TABLE sys_dict
    COMMENT = '字典表';

-- ----------------------------------------------------------------------------
-- 5. 菜单数据同步（sys_menu）
--    menu_name：字典类型 → 字典类别
--    path / component：如含 system/dict/type 前缀则替换为 system/dict/category
--    （本仓库种子数据中菜单为「字典管理」，component 为 system/dict/index、
--      path 为 dict，不命中下述条件，语句为幂等空操作；
--      若前端最终路由以 system/dict/category 为准，执行本段即可对齐）
-- ----------------------------------------------------------------------------
UPDATE sys_menu
SET menu_name = REPLACE(menu_name, '字典类型', '字典类别')
WHERE menu_name LIKE '%字典类型%';

UPDATE sys_menu
SET path = REPLACE(path, 'system/dict/type', 'system/dict/category')
WHERE path LIKE '%system/dict/type%';

UPDATE sys_menu
SET component = REPLACE(component, 'system/dict/type', 'system/dict/category')
WHERE component LIKE '%system/dict/type%';

-- 权限标识（perms）保持 system:dict:* 不变，无需处理。

-- ============================================================================
-- 6. 验证查询（建议逐条执行核对）
-- ============================================================================

-- 6.1 列已改名：期望仅返回 dict_category，且类型 varchar(100)、默认值为空串、注释为「字典类别」
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_DEFAULT, COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'sys_dict'
  AND COLUMN_NAME IN ('dict_type', 'dict_category');

-- 6.2 唯一索引已更名：期望返回 uk_dict_category_value(dict_category, dict_value)
SELECT INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS COLUMNS
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'sys_dict'
  AND NON_UNIQUE = 0
GROUP BY INDEX_NAME;

-- 6.3 数据完整性：期望返回 0
SELECT COUNT(*) AS null_category_rows
FROM sys_dict
WHERE dict_category = '';

-- 6.4 菜单残留检查：期望 0 行
SELECT id, menu_name, path, component
FROM sys_menu
WHERE menu_name LIKE '%字典类型%'
   OR path LIKE '%system/dict/type%'
   OR component LIKE '%system/dict/type%';

-- ============================================================================
-- 7. 回滚脚本（注释形式；确认业务回退后再执行）
-- ============================================================================
-- -- 7.1 菜单文案与路由回滚
-- UPDATE sys_menu SET menu_name = REPLACE(menu_name, '字典类别', '字典类型')
--  WHERE menu_name LIKE '%字典类别%';
-- UPDATE sys_menu SET path = REPLACE(path, 'system/dict/category', 'system/dict/type')
--  WHERE path LIKE '%system/dict/category%';
-- UPDATE sys_menu SET component = REPLACE(component, 'system/dict/category', 'system/dict/type')
--  WHERE component LIKE '%system/dict/category%';
--
-- -- 7.2 列注释回滚
-- ALTER TABLE sys_dict
--     MODIFY COLUMN parent_id  bigint(20)   DEFAULT 0  COMMENT '父字典ID（0为字典类型节点）',
--     MODIFY COLUMN dict_name  varchar(100) DEFAULT '' COMMENT '字典名称（类型节点）',
--     MODIFY COLUMN dict_value varchar(100) DEFAULT '' COMMENT '字典键值（数据节点，类型节点为空串）';
--
-- -- 7.3 列名回滚
-- ALTER TABLE sys_dict
--     CHANGE COLUMN dict_category dict_type varchar(100) DEFAULT '' COMMENT '字典类型';
--
-- -- 7.4 唯一索引名回滚
-- ALTER TABLE sys_dict
--     DROP INDEX uk_dict_category_value,
--     ADD UNIQUE KEY uk_dict_type_value (dict_type, dict_value);
--
-- -- 7.5 表注释回滚（如存量库表注释为「字典类型表」）
-- ALTER TABLE sys_dict COMMENT = '字典表';

-- ============================================================================
-- 附：旧版双表结构兼容（仅注释，不执行）
-- 仅当数据库仍是重构前的 sys_dict_type + sys_dict_data 双表结构时供参考。
-- 注意：当前后端代码使用合并后的 sys_dict，本段不能使旧库直接兼容新代码，
--       仅为满足旧结构库单独做「类型 → 类别」改名的场景。
-- ============================================================================
-- -- 字典类型表改名为字典类别表
-- RENAME TABLE sys_dict_type TO sys_dict_category;
--
-- -- 字典类别表列改名 + 表注释 + 唯一索引更名（原表唯一索引为 dict_type）
-- ALTER TABLE sys_dict_category
--     CHANGE COLUMN dict_type dict_category varchar(100) DEFAULT '' COMMENT '字典类别';
-- ALTER TABLE sys_dict_category
--     DROP INDEX dict_type,
--     ADD UNIQUE KEY uk_dict_category (dict_category);
-- ALTER TABLE sys_dict_category COMMENT = '字典类别表';
--
-- -- 字典数据表列改名 + 唯一索引更名
-- ALTER TABLE sys_dict_data
--     CHANGE COLUMN dict_type dict_category varchar(100) DEFAULT '' COMMENT '字典类别';
-- ALTER TABLE sys_dict_data
--     DROP INDEX uk_dict_type_value,
--     ADD UNIQUE KEY uk_dict_category_value (dict_category, dict_value);
-- ALTER TABLE sys_dict_data COMMENT = '字典数据表';
