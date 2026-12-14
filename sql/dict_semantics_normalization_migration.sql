-- ============================================================================
-- 字典新语义存量数据规范化脚本
-- 文件：sql/dict_semantics_normalization_migration.sql
-- 适用：MySQL 5.7 / 8.0
--
-- 【目标语义】
--   类别节点：dict_category = 'dict_category'、
--             dict_label = 类别名称、dict_value = 类别编码
--   数据节点：dict_category = 所属类别编码（类别节点 dict_value）、
--             dict_label = 数据标签、dict_value = 数据键值
--
-- 【适用范围与限制】
--   本版本字典表已不再保存类别与数据之间的父子字段，无法从表内重建已经丢失的
--   类别归属。因此本脚本只处理无歧义的规范化：
--     1. 去除类别编码、类别名称、数据标签首尾空白；
--     2. 数据节点的类别编码按已有类别编码对齐（含大小写/空白差异）。
--   以下异常无法自动推断，必须先人工修复或从备份恢复，否则不要继续删列：
--     - 类别节点名称或编码为空；
--     - 数据节点类别编码为空；
--     - 数据节点的类别编码找不到对应类别；
--     - 数据节点标签或键值为空。
--
-- 【执行顺序】
--   1. 若 sys_dict 仍有 dict_type 列，先执行 sql/dict_type_to_category_migration.sql；
--   2. 备份数据库（mysqldump）；
--   3. 执行本脚本；
--   4. 逐条执行文末验证查询，全部符合预期；
--   5. 执行 sql/dict_drop_legacy_columns_migration.sql 删除历史列；
--   6. 重启应用，或调用 POST /system/dict/refreshCache 重建字典缓存。
--
--   本脚本幂等，可重复执行。
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. 执行前检查（人工确认；不修改数据）
-- ----------------------------------------------------------------------------
-- 1.1 类别行现状
SELECT id, dict_category, dict_label, dict_value, dict_sort, status, deleted
FROM sys_dict
WHERE dict_category = 'dict_category'
ORDER BY id;

-- 1.2 类别名称或编码为空（含纯空白）：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category = 'dict_category'
  AND deleted = 0
  AND (
    COALESCE(TRIM(dict_label), '') = ''
        OR COALESCE(TRIM(dict_value), '') = ''
    );

-- 1.3 数据节点类别编码为空（含纯空白）：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category <> 'dict_category'
  AND deleted = 0
  AND COALESCE(TRIM(dict_category), '') = '';

-- 1.4 数据节点类别编码找不到对应类别：期望 0 行
SELECT d.id, d.dict_category, d.dict_label, d.dict_value, d.deleted
FROM sys_dict d
         LEFT JOIN sys_dict c
                   ON c.dict_category = 'dict_category'
                       AND c.deleted = 0
                       AND c.dict_value = d.dict_category
WHERE d.dict_category <> 'dict_category'
  AND d.deleted = 0
  AND c.id IS NULL;

-- 1.5 数据节点标签或键值为空（含纯空白）：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category <> 'dict_category'
  AND deleted = 0
  AND (
    COALESCE(TRIM(dict_label), '') = ''
        OR COALESCE(TRIM(dict_value), '') = ''
    );

-- 1.6 类别编码重复：期望 0 行
SELECT dict_value AS category_code, COUNT(*) AS duplicate_count
FROM sys_dict
WHERE dict_category = 'dict_category'
  AND deleted = 0
  AND dict_value IS NOT NULL
  AND dict_value <> ''
GROUP BY dict_value
HAVING COUNT(*) > 1;

-- 1.7 行数统计（迁移前后对比用）
SELECT SUM(CASE WHEN dict_category = 'dict_category' THEN 1 ELSE 0 END)  AS category_rows,
       SUM(CASE WHEN dict_category <> 'dict_category' THEN 1 ELSE 0 END) AS data_rows,
       COUNT(*)                                                          AS total_rows
FROM sys_dict;

-- ----------------------------------------------------------------------------
-- 2. 无歧义规范化
-- ----------------------------------------------------------------------------
-- 2.1 类别编码、类别名称去首尾空白
UPDATE sys_dict
SET dict_value = TRIM(dict_value)
WHERE dict_category = 'dict_category'
  AND dict_value IS NOT NULL
  AND dict_value <> TRIM(dict_value);

UPDATE sys_dict
SET dict_label = TRIM(dict_label)
WHERE dict_category = 'dict_category'
  AND dict_label IS NOT NULL
  AND dict_label <> TRIM(dict_label);

-- 2.2 数据标签、数据类别编码去首尾空白
UPDATE sys_dict
SET dict_label = TRIM(dict_label)
WHERE dict_category <> 'dict_category'
  AND dict_label IS NOT NULL
  AND dict_label <> TRIM(dict_label);

UPDATE sys_dict
SET dict_category = TRIM(dict_category)
WHERE dict_category IS NOT NULL
  AND dict_category <> 'dict_category'
  AND dict_category <> TRIM(dict_category);

-- 2.3 数据节点类别编码对齐到已有类别编码（处理大小写/空白差异）
UPDATE sys_dict d
    JOIN sys_dict c
    ON c.dict_category = 'dict_category'
        AND c.deleted = 0
        AND c.dict_value = d.dict_category
SET d.dict_category = c.dict_value
WHERE d.dict_category <> 'dict_category'
  AND BINARY d.dict_category <> BINARY c.dict_value;

-- ============================================================================
-- 3. 验证查询（逐条执行，除特别说明外均期望 0 行）
-- ============================================================================

-- 3.1 类别节点名称或编码为空：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category = 'dict_category'
  AND deleted = 0
  AND (
    COALESCE(TRIM(dict_label), '') = ''
        OR COALESCE(TRIM(dict_value), '') = ''
    );

-- 3.2 数据节点类别编码为空：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category <> 'dict_category'
  AND deleted = 0
  AND COALESCE(TRIM(dict_category), '') = '';

-- 3.3 数据节点类别编码找不到对应类别：期望 0 行
SELECT d.id, d.dict_category, d.dict_label, d.dict_value, d.deleted
FROM sys_dict d
         LEFT JOIN sys_dict c
                   ON c.dict_category = 'dict_category'
                       AND c.deleted = 0
                       AND c.dict_value = d.dict_category
WHERE d.dict_category <> 'dict_category'
  AND d.deleted = 0
  AND c.id IS NULL;

-- 3.4 数据节点标签或键值为空：期望 0 行
SELECT id, dict_category, dict_label, dict_value, deleted
FROM sys_dict
WHERE dict_category <> 'dict_category'
  AND deleted = 0
  AND (
    COALESCE(TRIM(dict_label), '') = ''
        OR COALESCE(TRIM(dict_value), '') = ''
    );

-- 3.5 类别编码重复：期望 0 行
SELECT dict_value AS category_code, COUNT(*) AS duplicate_count
FROM sys_dict
WHERE dict_category = 'dict_category'
  AND deleted = 0
  AND dict_value IS NOT NULL
  AND dict_value <> ''
GROUP BY dict_value
HAVING COUNT(*) > 1;

-- 3.6 抽样核对类别与数据（人工检查名称/编码/归属）
SELECT id, dict_category, dict_label, dict_value, dict_sort, status, deleted
FROM sys_dict
ORDER BY dict_category, dict_sort, id;

-- 3.7 行数统计（迁移前后对比用）
SELECT SUM(CASE WHEN dict_category = 'dict_category' THEN 1 ELSE 0 END)  AS category_rows,
       SUM(CASE WHEN dict_category <> 'dict_category' THEN 1 ELSE 0 END) AS data_rows,
       COUNT(*)                                                          AS total_rows
FROM sys_dict;

-- ============================================================================
-- 4. 回滚说明
-- ============================================================================
-- 首选方案：使用执行前的 mysqldump 备份恢复。
-- 本脚本只做首尾空白清理和类别编码对齐，不回写业务含义；若需撤销，可依据备份恢复。
-- 注意：
--   1. 异常行必须先人工修复，不能依赖本脚本猜测原类别归属；
--   2. 完成验证后再执行删列脚本，否则后续无法从表内恢复归属信息；
--   3. 规范化后重启应用或调用刷新缓存接口，避免 Redis 中残留旧字典缓存。
-- ============================================================================
