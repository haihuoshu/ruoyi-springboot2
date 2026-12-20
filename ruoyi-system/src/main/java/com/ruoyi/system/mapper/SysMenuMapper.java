package com.ruoyi.system.mapper;

import com.github.haihuoshu.framework.mybatis.BaseMapperPlus;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.row.Db;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.entity.SysMenu;
import com.ruoyi.system.query.SysMenuQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * 菜单权限表 数据访问层
 *
 * @author haihuoshu
 */
@Mapper
public interface SysMenuMapper extends BaseMapperPlus<SysMenu> {

    /**
     * 根据查询参数查询菜单列表
     *
     * @param query 菜单查询参数
     * @return 菜单列表
     */
    default List<SysMenu> selectListByQuery(SysMenuQuery query) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysMenu::getMenuName).like(query.getMenuName(), StringUtils::isNotBlank)
                .and(SysMenu::getVisible).eq(query.getVisible(), StringUtils::isNotBlank)
                .and(SysMenu::getStatus).eq(query.getStatus(), StringUtils::isNotBlank)
                .orderBy(SysMenu::getParentId).asc()
                .orderBy(SysMenu::getOrderNum).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 查询所有正常状态的目录与菜单（用于构建路由树）
     *
     * @return 菜单列表
     */
    default List<SysMenu> selectMenuTreeAll() {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysMenu::getMenuType).in(Arrays.asList(UserConstants.TYPE_DIR, UserConstants.TYPE_MENU))
                .and(SysMenu::getStatus).eq(UserConstants.NORMAL)
                .orderBy(SysMenu::getParentId).asc()
                .orderBy(SysMenu::getOrderNum).asc();

        return selectListByQuery(wrapper);
    }

    /**
     * 根据菜单名称与父菜单ID查询菜单
     *
     * @param menuName 菜单名称
     * @param parentId 父菜单ID
     * @return 菜单信息
     */
    default SysMenu selectOneByMenuName(String menuName, Long parentId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysMenu::getMenuName).eq(menuName)
                .and(SysMenu::getParentId).eq(parentId);

        return selectOneByQuery(wrapper);
    }

    /**
     * 根据路由地址或路由名称查询目录与菜单（用于路由唯一性校验）
     *
     * @param path      路由地址
     * @param routeName 路由名称
     * @return 匹配的菜单列表
     */
    default List<SysMenu> selectListByPathOrRouteName(String path, String routeName) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysMenu::getMenuType).in(Arrays.asList(UserConstants.TYPE_DIR, UserConstants.TYPE_MENU))
                .and((Consumer<QueryWrapper>) qw -> qw.or(SysMenu::getPath).eq(path)
                        .or(SysMenu::getPath).eq(routeName)
                        .or(SysMenu::getRouteName).eq(path)
                        .or(SysMenu::getRouteName).eq(routeName));

        return selectListByQuery(wrapper);
    }

    /**
     * 根据菜单ID统计直接子菜单数
     *
     * @param menuId 菜单ID
     * @return 直接子菜单数
     */
    default long countChildByMenuId(Long menuId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .and(SysMenu::getParentId).eq(menuId);

        return selectCountByQuery(wrapper);
    }

    /**
     * 根据菜单ID统计角色分配数
     *
     * @param menuId 菜单ID
     * @return 角色分配数
     */
    default long countRoleByMenuId(Long menuId) {
        QueryWrapper wrapper = QueryWrapper.create()
                .from("sys_role_menu")
                .and("menu_id = " + menuId);

        return Db.selectCountByQuery(wrapper);
    }

    /**
     * 根据用户ID查询菜单列表
     *
     * @param query  菜单查询参数
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenuListByUserId(@Param("query") SysMenuQuery query, @Param("userId") Long userId);

    /**
     * 根据用户ID查询正常状态的目录与菜单（用于构建路由树）
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * 根据角色ID查询菜单ID列表
     *
     * @param roleId            角色ID
     * @param menuCheckStrictly 菜单树选择项是否关联显示
     * @return 选中菜单ID列表
     */
    List<Long> selectMenuListByRoleId(@Param("roleId") Long roleId, @Param("menuCheckStrictly") boolean menuCheckStrictly);

    /**
     * 根据用户ID查询权限标识列表
     *
     * @param userId 用户ID
     * @return 权限标识列表
     */
    List<String> selectMenuPermsByUserId(Long userId);

    /**
     * 根据角色ID查询权限标识列表
     *
     * @param roleId 角色ID
     * @return 权限标识列表
     */
    List<String> selectMenuPermsByRoleId(Long roleId);

}