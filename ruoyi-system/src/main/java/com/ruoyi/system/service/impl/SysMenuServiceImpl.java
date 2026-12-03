package com.ruoyi.system.service.impl;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.converter.SysMenuConverter;
import com.ruoyi.system.domain.vo.MetaVo;
import com.ruoyi.system.domain.vo.RouterVo;
import com.ruoyi.system.dto.SysMenuCreateDto;
import com.ruoyi.system.dto.SysMenuSortDto;
import com.ruoyi.system.dto.SysMenuUpdateDto;
import com.ruoyi.system.entity.SysMenu;
import com.ruoyi.system.mapper.SysMenuMapper;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.query.SysMenuQuery;
import com.ruoyi.system.service.SysMenuService;
import com.ruoyi.system.vo.SysMenuVo;
import com.ruoyi.system.vo.SysRoleMenuTreeVo;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单权限表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysMenuServiceImpl implements SysMenuService {

    /**
     * 根菜单父ID
     */
    private static final Long ROOT_PARENT_ID = 0L;

    @Resource
    private SysMenuConverter sysMenuConverter;
    @Resource
    private SysMenuMapper sysMenuMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询当前用户的菜单列表
     *
     * @param query 菜单查询参数
     * @return 菜单列表
     */
    @Override
    public List<SysMenuVo> listMenu(SysMenuQuery query) {
        return sysMenuConverter.toVo(this.selectMenus(query));
    }

    /**
     * 查询当前用户的菜单下拉树列表
     *
     * @param query 菜单查询参数
     * @return 菜单下拉树列表
     */
    @Override
    public List<TreeSelect> listMenuTree(SysMenuQuery query) {
        return this.buildMenuTreeSelect(this.selectMenus(query));
    }

    /**
     * 查询菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @Override
    public SysMenuVo getMenu(Long menuId) {
        SysMenu menu = this.validateMenuExists(menuId);
        return sysMenuConverter.toVo(menu);
    }

    /**
     * 查询角色菜单树信息（含选中菜单ID列表）
     *
     * @param roleId 角色ID
     * @return 角色菜单树信息
     */
    @Override
    public SysRoleMenuTreeVo listRoleMenuTree(Long roleId) {
        SysRole role = sysRoleMapper.selectRoleById(roleId);
        if (Objects.isNull(role)) {
            throw new ServiceException("角色不存在");
        }
        SysRoleMenuTreeVo vo = new SysRoleMenuTreeVo();
        vo.setCheckedKeys(sysMenuMapper.selectMenuListByRoleId(roleId, role.isMenuCheckStrictly()));
        vo.setMenus(this.listMenuTree(new SysMenuQuery()));
        return vo;
    }

    /**
     * 查询用户的前端路由列表
     *
     * @param userId 用户ID
     * @return 路由列表
     */
    @Override
    public List<RouterVo> listRouters(Long userId) {
        // 管理员显示所有菜单信息
        List<SysMenu> menus = SecurityUtils.isAdmin(userId)
                ? sysMenuMapper.selectMenuTreeAll()
                : sysMenuMapper.selectMenuTreeByUserId(userId);
        Map<Long, List<SysMenu>> childrenMap = menus.stream().collect(Collectors.groupingBy(SysMenu::getParentId));
        List<SysMenu> roots = menus.stream()
                .filter(menu -> Objects.equals(ROOT_PARENT_ID, menu.getParentId()))
                .collect(Collectors.toList());
        return this.buildRouters(roots, childrenMap);
    }

    /**
     * 根据用户ID查询权限标识集合
     *
     * @param userId 用户ID
     * @return 权限标识集合
     */
    @Override
    public Set<String> listMenuPermsByUserId(Long userId) {
        return this.splitPerms(sysMenuMapper.selectMenuPermsByUserId(userId));
    }

    /**
     * 根据角色ID查询权限标识集合
     *
     * @param roleId 角色ID
     * @return 权限标识集合
     */
    @Override
    public Set<String> listMenuPermsByRoleId(Long roleId) {
        return this.splitPerms(sysMenuMapper.selectMenuPermsByRoleId(roleId));
    }

    /**
     * 新增菜单
     *
     * @param dto 菜单信息
     */
    @Override
    public void createMenu(SysMenuCreateDto dto) {
        this.validateMenuNameUnique(null, dto.getParentId(), dto.getMenuName());
        this.validateParentExists(dto.getParentId());
        this.validateFramePath(dto.getIsFrame(), dto.getPath());
        this.validateRouteConfigUnique(null, dto.getParentId(), dto.getPath(), dto.getRouteName());

        SysMenu entity = sysMenuConverter.toEntity(dto);
        sysMenuMapper.insert(entity);
    }

    /**
     * 修改菜单
     *
     * @param dto 菜单信息
     */
    @Override
    public void updateMenu(SysMenuUpdateDto dto) {
        this.validateMenuExists(dto.getId());
        this.validateMenuNameUnique(dto.getId(), dto.getParentId(), dto.getMenuName());
        this.validateParentCycle(dto.getId(), dto.getParentId());
        this.validateParentExists(dto.getParentId());
        this.validateFramePath(dto.getIsFrame(), dto.getPath());
        this.validateRouteConfigUnique(dto.getId(), dto.getParentId(), dto.getPath(), dto.getRouteName());

        SysMenu entity = sysMenuConverter.toEntity(dto);
        sysMenuMapper.update(entity);
    }

    /**
     * 保存菜单排序
     *
     * @param dto 菜单排序信息
     */
    @Override
    public void updateMenuSort(SysMenuSortDto dto) {
        for (SysMenuSortDto.Item item : dto.getItems()) {
            SysMenu entity = new SysMenu();
            entity.setId(item.getId());
            entity.setOrderNum(item.getOrderNum());
            sysMenuMapper.update(entity);
        }
    }

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     */
    @Override
    public void deleteMenu(Long menuId) {
        if (sysMenuMapper.countChildByMenuId(menuId) > 0) {
            throw new ServiceException("存在子菜单,不允许删除");
        }
        if (sysMenuMapper.countRoleByMenuId(menuId) > 0) {
            throw new ServiceException("菜单已分配,不允许删除");
        }

        sysMenuMapper.deleteById(menuId);
    }

    /**
     * 查询当前用户可见的菜单列表（管理员显示所有菜单信息）
     *
     * @param query 菜单查询参数
     * @return 菜单列表
     */
    private List<SysMenu> selectMenus(SysMenuQuery query) {
        Long userId = SecurityUtils.getUserId();
        return SecurityUtils.isAdmin(userId)
                ? sysMenuMapper.selectListByQuery(query)
                : sysMenuMapper.selectMenuListByUserId(query, userId);
    }

    /**
     * 拆分权限标识（多个权限以逗号分隔）
     *
     * @param perms 权限标识列表
     * @return 权限标识集合
     */
    private Set<String> splitPerms(List<String> perms) {
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms) {
            if (StringUtils.isNotEmpty(perm)) {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 校验菜单是否存在
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    private SysMenu validateMenuExists(Long menuId) {
        SysMenu menu = sysMenuMapper.selectOneById(menuId);
        if (Objects.isNull(menu)) {
            throw new ServiceException("菜单不存在");
        }
        return menu;
    }

    /**
     * 校验父菜单是否存在
     *
     * @param parentId 父菜单ID
     */
    private void validateParentExists(Long parentId) {
        if (ObjectUtils.notEqual(ROOT_PARENT_ID, parentId)) {
            this.validateMenuExists(parentId);
        }
    }

    /**
     * 校验同一父菜单下菜单名称是否唯一
     *
     * @param menuId   菜单ID
     * @param parentId 父菜单ID
     * @param menuName 菜单名称
     */
    private void validateMenuNameUnique(Long menuId, Long parentId, String menuName) {
        SysMenu menu = sysMenuMapper.selectOneByMenuName(menuName, parentId);
        if (Objects.nonNull(menu) && ObjectUtils.notEqual(menu.getId(), menuId)) {
            throw new ServiceException("菜单名称已存在");
        }
    }

    /**
     * 校验外链地址必须以http(s)://开头
     *
     * @param isFrame 是否为外链（0是 1否）
     * @param path    路由地址
     */
    private void validateFramePath(String isFrame, String path) {
        if (StringUtils.equals(UserConstants.YES_FRAME, isFrame) && !StringUtils.ishttp(path)) {
            throw new ServiceException("地址必须以http(s)://开头");
        }
    }

    /**
     * 校验路由地址与路由名称是否唯一
     *
     * @param menuId    菜单ID
     * @param parentId  父菜单ID
     * @param path      路由地址
     * @param routeName 路由名称
     */
    private void validateRouteConfigUnique(Long menuId, Long parentId, String path, String routeName) {
        String effectiveRouteName = StringUtils.isEmpty(routeName) ? path : routeName;
        List<SysMenu> menus = sysMenuMapper.selectListByPathOrRouteName(path, effectiveRouteName);
        for (SysMenu other : menus) {
            if (Objects.equals(other.getId(), menuId)) {
                continue;
            }
            String dbPath = other.getPath();
            String dbRouteName = StringUtils.isEmpty(other.getRouteName()) ? dbPath : other.getRouteName();
            // 同级下路由路径不能重复
            if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && Objects.equals(parentId, other.getParentId())) {
                throw new ServiceException("路由名称或地址已存在");
            }
            // 根目录下路由路径必须唯一
            if (StringUtils.equalsAnyIgnoreCase(path, dbPath) && Objects.equals(ROOT_PARENT_ID, parentId)) {
                throw new ServiceException("路由名称或地址已存在");
            }
            // 路由名称需全局唯一
            if (StringUtils.equalsAnyIgnoreCase(effectiveRouteName, dbRouteName)) {
                throw new ServiceException("路由名称或地址已存在");
            }
        }
    }

    /**
     * 校验上级菜单是否为自己或自己的子菜单
     *
     * @param menuId   菜单ID
     * @param parentId 父菜单ID
     */
    private void validateParentCycle(Long menuId, Long parentId) {
        if (Objects.equals(menuId, parentId)) {
            throw new ServiceException("上级菜单不能选择自己");
        }
        Map<Long, Long> parentMap = sysMenuMapper.selectAll().stream()
                .collect(Collectors.toMap(SysMenu::getId, SysMenu::getParentId, (v1, v2) -> v1));
        Set<Long> visited = new HashSet<>();
        Long currentId = parentId;
        while (Objects.nonNull(currentId) && visited.add(currentId)) {
            if (Objects.equals(menuId, currentId)) {
                throw new ServiceException("上级菜单不能选择自己的子菜单");
            }
            currentId = parentMap.get(currentId);
        }
    }

    /**
     * 构建菜单下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    private List<TreeSelect> buildMenuTreeSelect(List<SysMenu> menus) {
        List<Long> menuIds = menus.stream().map(SysMenu::getId).collect(Collectors.toList());
        // 父节点不在列表中的作为顶级节点
        List<SysMenu> roots = menus.stream()
                .filter(menu -> !menuIds.contains(menu.getParentId()))
                .collect(Collectors.toList());
        if (roots.isEmpty()) {
            roots = menus;
        }
        return roots.stream().map(root -> this.buildTreeSelect(root, menus)).collect(Collectors.toList());
    }

    /**
     * 递归构建下拉树节点
     *
     * @param menu  当前菜单
     * @param menus 菜单列表
     * @return 下拉树节点
     */
    private TreeSelect buildTreeSelect(SysMenu menu, List<SysMenu> menus) {
        TreeSelect node = new TreeSelect();
        node.setId(menu.getId());
        node.setLabel(menu.getMenuName());
        node.setChildren(menus.stream()
                .filter(child -> Objects.equals(menu.getId(), child.getParentId()))
                .map(child -> this.buildTreeSelect(child, menus))
                .collect(Collectors.toList()));
        return node;
    }

    /**
     * 递归构建前端路由
     *
     * @param menus       当前层菜单列表
     * @param childrenMap 父菜单ID与子菜单列表的映射
     * @return 路由列表
     */
    private List<RouterVo> buildRouters(List<SysMenu> menus, Map<Long, List<SysMenu>> childrenMap) {
        List<RouterVo> routers = new LinkedList<>();
        for (SysMenu menu : menus) {
            RouterVo router = new RouterVo();
            router.setHidden("1".equals(menu.getVisible()));
            router.setName(this.getRouteName(menu));
            router.setPath(this.getRouterPath(menu));
            router.setComponent(this.getComponent(menu));
            router.setQuery(menu.getQuery());
            router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), StringUtils.equals("1", menu.getIsCache()), menu.getPath()));
            List<SysMenu> cMenus = childrenMap.getOrDefault(menu.getId(), Collections.emptyList());
            if (!cMenus.isEmpty() && UserConstants.TYPE_DIR.equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(this.buildRouters(cMenus, childrenMap));
            } else if (this.isMenuFrame(menu)) {
                router.setMeta(null);
                List<RouterVo> childrenList = new ArrayList<>();
                RouterVo children = new RouterVo();
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(this.getRouteName(menu.getRouteName(), menu.getPath()));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), StringUtils.equals("1", menu.getIsCache()), menu.getPath()));
                children.setQuery(menu.getQuery());
                childrenList.add(children);
                router.setChildren(childrenList);
            } else if (this.isRootMenu(menu) && this.isInnerLink(menu)) {
                router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon()));
                router.setPath("/");
                List<RouterVo> childrenList = new ArrayList<>();
                RouterVo children = new RouterVo();
                String routerPath = this.innerLinkReplaceEach(menu.getPath());
                children.setPath(routerPath);
                children.setComponent(UserConstants.INNER_LINK);
                children.setName(this.getRouteName(menu.getRouteName(), routerPath));
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), menu.getPath()));
                childrenList.add(children);
                router.setChildren(childrenList);
            }
            routers.add(router);
        }
        return routers;
    }

    /**
     * 获取路由名称
     *
     * @param menu 菜单信息
     * @return 路由名称
     */
    private String getRouteName(SysMenu menu) {
        // 非外链并且是一级菜单（类型为菜单）
        if (this.isMenuFrame(menu)) {
            return StringUtils.EMPTY;
        }
        return this.getRouteName(menu.getRouteName(), menu.getPath());
    }

    /**
     * 获取路由名称，如没有配置路由名称则取路由地址
     *
     * @param name 路由名称
     * @param path 路由地址
     * @return 路由名称（驼峰格式）
     */
    private String getRouteName(String name, String path) {
        String routerName = StringUtils.isNotEmpty(name) ? name : path;
        return StringUtils.capitalize(routerName);
    }

    /**
     * 获取路由地址
     *
     * @param menu 菜单信息
     * @return 路由地址
     */
    private String getRouterPath(SysMenu menu) {
        String routerPath = menu.getPath();
        // 内链打开外网方式
        if (!this.isRootMenu(menu) && this.isInnerLink(menu)) {
            routerPath = this.innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (this.isRootMenu(menu) && UserConstants.TYPE_DIR.equals(menu.getMenuType())
                && UserConstants.NO_FRAME.equals(menu.getIsFrame())) {
            routerPath = "/" + menu.getPath();
        }
        // 非外链并且是一级菜单（类型为菜单）
        else if (this.isMenuFrame(menu)) {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     *
     * @param menu 菜单信息
     * @return 组件信息
     */
    private String getComponent(SysMenu menu) {
        String component = UserConstants.LAYOUT;
        if (StringUtils.isNotEmpty(menu.getComponent()) && !this.isMenuFrame(menu)) {
            component = menu.getComponent();
        } else if (StringUtils.isEmpty(menu.getComponent()) && !this.isRootMenu(menu) && this.isInnerLink(menu)) {
            component = UserConstants.INNER_LINK;
        } else if (StringUtils.isEmpty(menu.getComponent()) && this.isParentView(menu)) {
            component = UserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为根菜单
     *
     * @param menu 菜单信息
     * @return 结果
     */
    private boolean isRootMenu(SysMenu menu) {
        return Objects.equals(ROOT_PARENT_ID, menu.getParentId());
    }

    /**
     * 是否为菜单内部跳转
     *
     * @param menu 菜单信息
     * @return 结果
     */
    private boolean isMenuFrame(SysMenu menu) {
        return this.isRootMenu(menu) && UserConstants.TYPE_MENU.equals(menu.getMenuType())
                && UserConstants.NO_FRAME.equals(menu.getIsFrame());
    }

    /**
     * 是否为parent_view组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    private boolean isParentView(SysMenu menu) {
        return !this.isRootMenu(menu) && UserConstants.TYPE_DIR.equals(menu.getMenuType());
    }

    /**
     * 是否为内链组件
     *
     * @param menu 菜单信息
     * @return 结果
     */
    private boolean isInnerLink(SysMenu menu) {
        return UserConstants.NO_FRAME.equals(menu.getIsFrame()) && StringUtils.ishttp(menu.getPath());
    }

    /**
     * 内链域名特殊字符替换
     *
     * @param path 内链地址
     * @return 替换后的内链域名
     */
    private String innerLinkReplaceEach(String path) {
        return StringUtils.replaceEach(path, new String[]{Constants.HTTP, Constants.HTTPS, Constants.WWW, ".", ":"},
                new String[]{"", "", "", "/", "/"});
    }

}
