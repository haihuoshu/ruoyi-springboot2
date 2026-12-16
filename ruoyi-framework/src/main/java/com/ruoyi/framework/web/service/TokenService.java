package com.ruoyi.framework.web.service;

import com.github.haihuoshu.framework.redis.CacheConstants;
import com.github.haihuoshu.framework.redis.RedisCache;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.UserAgentUtils;
import com.ruoyi.common.utils.ip.AddressUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.crypto.SecretKey;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * token验证处理
 *
 * @author ruoyi
 */
@Component
public class TokenService {
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    // 令牌自定义标识
    @Value("${token.header}")
    private String header;

    // 令牌秘钥
    @Value("${token.secret}")
    private String secret;

    // 令牌有效期（默认30分钟）
    @Value("${token.expireTime}")
    private int expireTime;

    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    private static final Long MILLIS_MINUTE_TWENTY = 20 * 60 * 1000L;

    @Resource
    private RedisCache redisCache;

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginUser getLoginUser(HttpServletRequest request) {
        // 获取请求携带的令牌
        String token = getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            try {
                Claims claims = parseToken(token);
                // 解析对应的权限以及用户信息
                String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
                String userKey = getTokenKey(uuid);
                return redisCache.getCacheObject(userKey);
            } catch (Exception e) {
                log.error("获取用户信息异常'{}'", e.getMessage());
            }
        }
        return null;
    }

    /**
     * 设置用户身份信息
     */
    public void setLoginUser(LoginUser loginUser) {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 删除用户身份信息
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = getTokenKey(token);
            redisCache.deleteObject(userKey);
        }
    }

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser) {
        String token = IdUtils.fastUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        refreshToken(loginUser);

        Map<String, Object> claims = new HashMap<>();
        claims.put(Constants.LOGIN_USER_KEY, token);
        claims.put(Constants.JWT_USERNAME, loginUser.getUsername());
        return createToken(claims);
    }

    /**
     * 验证令牌有效期，相差不足20分钟，自动刷新缓存
     *
     * @param loginUser 登录信息
     */
    public void verifyToken(LoginUser loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TWENTY) {
            refreshToken(loginUser);
        }
    }

    /**
     * 刷新令牌有效期
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginUser loginUser) {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        redisCache.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 设置用户代理信息
     *
     * @param loginUser 登录信息
     */
    public void setUserAgent(LoginUser loginUser) {
        String userAgent = ServletUtils.getRequest().getHeader("User-Agent");
        String ip = IpUtils.getIpAddr();
        loginUser.setIpaddr(ip);
        loginUser.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
        loginUser.setBrowser(UserAgentUtils.getBrowser(userAgent));
        loginUser.setOs(UserAgentUtils.getOperatingSystem(userAgent));
    }

    /**
     * 从数据声明生成令牌
     *
     * @param claims 数据声明
     * @return 令牌
     */
    private String createToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .signWith(getSigningKey(), Jwts.SIG.HS512).compact();
    }

    /**
     * 从配置的秘钥派生签名密钥
     */
    private SecretKey getSigningKey() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            return Keys.hmacShaKeyFor(digest.digest(secret.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 algorithm not available", e);
        }
    }

    /**
     * 从令牌中获取数据声明
     *
     * @param token 令牌
     * @return 数据声明
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取请求token
     *
     * @param request 请求对象
     * @return token
     */
    private String getToken(HttpServletRequest request) {
        String token = request.getHeader(header);
        if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.replace(Constants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid) {
        return CacheConstants.LOGIN_TOKEN_KEY + uuid;
    }

    /**
     * 角色权限、状态或数据范围变更后，刷新所有持有该角色的在线用户信息与权限
     *
     * @param roleId            变更的角色ID
     * @param userLoader        按用户ID重新加载用户（含角色）的方法
     * @param permissionService 权限服务
     */
    public void refreshPermissionByRoleId(Long roleId,
                                          Function<Long, SysUser> userLoader,
                                          Function<SysUser, Set<String>> permissionService) {
        refreshOnlineUsers(loginUser -> hasRole(loginUser, roleId), userLoader, permissionService,
                "角色[" + roleId + "]权限变更");
    }

    /**
     * 用户角色关联变更后，刷新受影响在线用户的用户信息与权限
     *
     * @param userIds           受影响用户ID集合
     * @param userLoader        按用户ID重新加载用户（含角色）的方法
     * @param permissionService 权限服务
     */
    public void refreshPermissionByUserIds(Collection<Long> userIds,
                                           Function<Long, SysUser> userLoader,
                                           Function<SysUser, Set<String>> permissionService) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        Set<Long> affectedUserIds = new java.util.HashSet<>(userIds);
        refreshOnlineUsers(loginUser -> affectedUserIds.contains(resolveUserId(loginUser)), userLoader,
                permissionService, "用户角色变更");
    }

    /**
     * 菜单权限变更后，刷新所有在线非管理员用户的权限
     *
     * @param userLoader        按用户ID重新加载用户（含角色）的方法
     * @param permissionService 权限服务
     */
    public void refreshAllOnlineUsers(Function<Long, SysUser> userLoader,
                                      Function<SysUser, Set<String>> permissionService) {
        refreshOnlineUsers(loginUser -> true, userLoader, permissionService, "菜单权限变更");
    }

    /**
     * 遍历在线 token，按条件重新加载用户信息并刷新权限缓存
     *
     * @param filter            受影响在线用户过滤条件
     * @param userLoader        按用户ID重新加载用户（含角色）的方法
     * @param permissionService 权限服务
     * @param reason            刷新原因（日志用）
     */
    private void refreshOnlineUsers(Predicate<LoginUser> filter,
                                    Function<Long, SysUser> userLoader,
                                    Function<SysUser, Set<String>> permissionService,
                                    String reason) {
        Collection<String> keys = redisCache.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");
        if (keys == null || keys.isEmpty()) {
            return;
        }
        Map<Long, SysUser> loadedUsers = new HashMap<>();
        for (String key : keys) {
            try {
                LoginUser loginUser = redisCache.getCacheObject(key);
                if (loginUser == null || loginUser.getUser() == null || loginUser.getUser().isAdmin()) {
                    // 管理员拥有所有权限，跳过
                    continue;
                }
                if (!filter.test(loginUser)) {
                    continue;
                }
                Long userId = resolveUserId(loginUser);
                if (userId == null) {
                    continue;
                }
                SysUser latestUser = loadedUsers.computeIfAbsent(userId, userLoader);
                if (latestUser == null) {
                    log.warn("{}，在线用户[{}]已不存在，跳过权限刷新", reason, loginUser.getUsername());
                    continue;
                }
                // 同步刷新缓存中的角色状态、数据范围等用户信息，再重算权限
                loginUser.setUser(latestUser);
                loginUser.setDeptId(latestUser.getDeptId());
                loginUser.setPermissions(permissionService.apply(latestUser));
                refreshToken(loginUser);
                log.info("{}，已刷新在线用户[{}]的用户信息与权限缓存", reason, loginUser.getUsername());
            } catch (Exception e) {
                log.error("{}，刷新在线 token[{}] 权限失败", reason, key, e);
            }
        }
    }

    /**
     * 判断在线用户是否持有指定角色
     */
    private boolean hasRole(LoginUser loginUser, Long roleId) {
        List<SysRole> roles = loginUser.getUser().getRoles();
        return roles != null && roles.stream().anyMatch(role -> roleId.equals(role.getRoleId()));
    }

    /**
     * 获取在线用户的用户ID（兼容 userId 未单独赋值的登录缓存）
     */
    private Long resolveUserId(LoginUser loginUser) {
        if (loginUser.getUserId() != null) {
            return loginUser.getUserId();
        }
        return loginUser.getUser() == null ? null : loginUser.getUser().getUserId();
    }
}
