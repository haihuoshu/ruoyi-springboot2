-- ============================================================================
-- 部门祖级列表 → 部门闭包表 数据库迁移脚本
-- 文件：sql/dept_closure_migration.sql
-- 适用：MySQL 5.7 / 8.0（在目标业务库中执行，如需可先取消下一行注释）
-- -- USE `ry-vue`;
--
-- 【结构说明（必读）】
-- 原实现用 sys_dept.ancestors（祖级列表，如 '0,100,101'）表达层级关系，
-- 查询依赖 find_in_set(deptId, ancestors)。本脚本将其迁移为闭包表 sys_dept_closure：
--   - 一行 (ancestor_id, descendant_id, depth) 表示 ancestor_id 是 descendant_id
--     的祖先，depth 为两者层级差（0 为自身关系）；
--   - 祖先链中不含伪根 0（原 ancestors 首元素 '0' 无对应部门行，故不落库）。
-- 迁移后 sys_dept.ancestors 列废弃并 DROP。
--
-- 【执行顺序（重要）】
--   1. 停止旧版本应用（迁移期间不要有部门写入；且第 4 步 DROP ancestors 后旧版本无法运行）。
--   2. 备份数据库（mysqldump，例如：
--      mysqldump -u<user> -p --single-transaction --databases <库名> > backup_<日期>.sql）。
--   3. 确认当前库中 sys_dept 表存在且含 ancestors 列。
--   4. 执行本脚本：创建闭包表 → 回填数据 → 执行第 3 步全部验证并确认通过 → 第 4 步 DROP ancestors。
--      本脚本仅需执行一次；建议分段执行，验证未全部通过前不要执行 DROP。
--   5. 确认回填与验证全部通过后，再启动新版本应用。
--
-- 【为什么必须先迁移并验证通过，再启动新版本应用】
--   新版本代码已移除 sys_dept.ancestors 字段，部门树/列表查询（SysDeptMapper）、
--   用户按部门范围查询（SysUserMapper）以及数据权限过滤（DataScopeAspect）
--   均直接依赖闭包表 sys_dept_closure。若迁移未完成就启动新版本，会出现
--   闭包表不存在/数据不完整，导致部门列表、用户部门范围和数据权限结果异常；
--   同时第 4 步删除 ancestors 后旧版本应用也无法继续查询和写入。
--   因此执行顺序必须是：停旧版本 → 备份 → 迁移、回填并验证通过 → 启动新版本。
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. 创建闭包表
--    联合主键 (ancestor_id, descendant_id) 同时覆盖「按祖先查后代」方向；
--    二级索引覆盖「按后代查祖先」方向。
-- ----------------------------------------------------------------------------
CREATE TABLE sys_dept_closure
(
    ancestor_id   bigint(20) NOT NULL COMMENT '祖先部门id',
    descendant_id bigint(20) NOT NULL COMMENT '后代部门id',
    depth         int(11)    NOT NULL COMMENT '层级差（0为自身）',
    PRIMARY KEY (ancestor_id, descendant_id),
    KEY idx_dept_closure_descendant (descendant_id, ancestor_id)
) ENGINE = innodb COMMENT = '部门闭包表';

-- ----------------------------------------------------------------------------
-- 2. 从现有 ancestors 回填数据
--    2.1 自身关系（depth = 0）
--    2.2 祖先关系：按 ancestors 链展开（跳过伪根 0）。
--        depth 推导：depth = ancestors 链中位于该祖先之后的元素个数 + 1
--        （即「从右往左的序号」：父级 depth=1，祖父 depth=2，以此类推）。
--        计算时将 ancestors 首尾补逗号，用 ",p.id," 精确匹配完整 id，
--        再统计其后（含末尾补位逗号）的逗号个数 + 1，避免 id 前缀互相干扰。
-- ----------------------------------------------------------------------------

-- 2.1 自身关系
INSERT INTO sys_dept_closure (ancestor_id, descendant_id, depth)
SELECT id, id, 0
FROM sys_dept
WHERE deleted = 0;

-- 2.2 祖先关系（FIND_IN_SET 精确匹配链中元素；伪根 0 无对应部门行，自然被排除）
INSERT INTO sys_dept_closure (ancestor_id, descendant_id, depth)
SELECT p.id,
       d.id,
       CHAR_LENGTH(SUBSTRING_INDEX(CONCAT(',', d.ancestors, ','), CONCAT(',', p.id, ','), -1))
           - CHAR_LENGTH(REPLACE(SUBSTRING_INDEX(CONCAT(',', d.ancestors, ','), CONCAT(',', p.id, ','), -1), ',', ''))
           + 1 AS depth
FROM sys_dept d
         JOIN sys_dept p ON FIND_IN_SET(p.id, d.ancestors) > 0
WHERE d.deleted = 0
  AND p.deleted = 0;

-- ----------------------------------------------------------------------------
-- 3. 验证查询（建议逐条执行核对后再执行第 4 步）
-- ----------------------------------------------------------------------------

-- 3.1 每个非根部门应有指向父部门的 depth=1 关系：期望 0
SELECT COUNT(*) AS missing_parent_links
FROM sys_dept d
WHERE d.deleted = 0
  AND d.parent_id <> 0
  AND NOT EXISTS(SELECT 1
                 FROM sys_dept_closure c
                 WHERE c.ancestor_id = d.parent_id
                   AND c.descendant_id = d.id
                   AND c.depth = 1);

-- 3.2 每个部门应有自身关系 depth=0：期望 0
SELECT COUNT(*) AS missing_self_links
FROM sys_dept d
WHERE d.deleted = 0
  AND NOT EXISTS(SELECT 1
                 FROM sys_dept_closure c
                 WHERE c.ancestor_id = d.id
                   AND c.descendant_id = d.id
                   AND c.depth = 0);

-- 3.3 闭包行数应与「部门数 + 各非根部门祖先链长度之和」一致：
--     期望「expected_rows」与「actual_rows」相等
SELECT (SELECT COUNT(*) FROM sys_dept WHERE deleted = 0)
           +
       (SELECT SUM(CHAR_LENGTH(ancestors) - CHAR_LENGTH(REPLACE(ancestors, ',', '')))
        FROM sys_dept
        WHERE deleted = 0)                     AS expected_rows,
       (SELECT COUNT(*) FROM sys_dept_closure) AS actual_rows;

-- 3.4 不应存在指向伪根 0 的闭包关系：期望 0
SELECT COUNT(*) AS root_link_rows
FROM sys_dept_closure
WHERE ancestor_id = 0;

-- 3.5 闭包关系不应引用不存在的部门（孤儿行）：期望 0
SELECT COUNT(*) AS orphan_links
FROM sys_dept_closure c
WHERE NOT EXISTS(SELECT 1 FROM sys_dept d WHERE d.id = c.ancestor_id)
   OR NOT EXISTS(SELECT 1 FROM sys_dept d WHERE d.id = c.descendant_id);

-- 3.6 语义抽查（按标准种子数据）：部门 101 及其后代应为 101,103,104,105,106,107
SELECT descendant_id
FROM sys_dept_closure
WHERE ancestor_id = 101
ORDER BY depth, descendant_id;

-- 3.7 depth 断言：每条 (ancestor_id, descendant_id) 的 depth 应等于按 ancestors
--     链计算的实际层级差（自身关系 depth=0，直接父级 depth=1，逐级递增）：期望 0
--     （需在第 4 步删除 ancestors 列之前执行）
SELECT COUNT(*) AS wrong_depth_links
FROM sys_dept_closure c
         LEFT JOIN sys_dept d ON d.id = c.descendant_id AND d.deleted = 0
WHERE c.depth <> CASE
                     WHEN d.id IS NULL THEN -1
                     WHEN c.ancestor_id = c.descendant_id THEN 0
                     WHEN FIND_IN_SET(c.ancestor_id, d.ancestors) > 0 THEN
                         CHAR_LENGTH(SUBSTRING_INDEX(CONCAT(',', d.ancestors, ','),
                                                     CONCAT(',', c.ancestor_id, ','), -1))
                             - CHAR_LENGTH(REPLACE(SUBSTRING_INDEX(CONCAT(',', d.ancestors, ','),
                                                                   CONCAT(',', c.ancestor_id, ','), -1),
                                                   ',', ''))
                             + 1
                     ELSE -1
    END;

-- ----------------------------------------------------------------------------
-- 4. 废弃并删除 ancestors 列（确认第 3 步全部通过后执行）
-- ----------------------------------------------------------------------------
ALTER TABLE sys_dept
    DROP COLUMN ancestors;

-- ============================================================================
-- 5. 回滚说明（注释形式；确认业务回退后再执行）
--    - 首选：从执行前备份恢复数据库（同时恢复 ancestors 列与数据）。
--    - 若需手工回滚（数据量小或不能整体恢复时）：
--      a) 先删除闭包表：
--         DROP TABLE IF EXISTS sys_dept_closure;
--      b) 恢复 ancestors 列：
--         ALTER TABLE sys_dept ADD COLUMN ancestors varchar(500) DEFAULT '' COMMENT '祖级列表' AFTER parent_id;
--      c) 重建祖级列表字符串（含伪根 0）。MySQL 8 可用递归 CTE（示例）：
--         UPDATE sys_dept d
--         JOIN (
--             WITH RECURSIVE cte AS (
--                 SELECT id, parent_id, CAST(id AS CHAR(500)) AS chain
--                 FROM sys_dept WHERE parent_id = 0 AND deleted = 0
--                 UNION ALL
--                 SELECT d2.id, d2.parent_id, CONCAT(c.chain, ',', d2.id)
--                 FROM sys_dept d2 JOIN cte c ON d2.parent_id = c.id
--                 WHERE d2.deleted = 0
--             )
--             SELECT id,
--                    CASE WHEN parent_id = 0 THEN '0'
--                         ELSE CONCAT('0,', SUBSTRING_INDEX(chain, ',',
--                             LENGTH(chain) - LENGTH(REPLACE(chain, ',', '')))) END AS ancestors
--             FROM cte
--         ) t ON d.id = t.id
--         SET d.ancestors = t.ancestors
--         WHERE d.deleted = 0;
--         （MySQL 5.7 不支持递归 CTE，需用应用层脚本按 parent_id 逐级拼接；
--          上述 CTE 仅作示意，请按实际数据核对后再执行。）
-- ============================================================================
