package com.ruoyi.system.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.converter.SysPostConverter;
import com.ruoyi.system.dto.SysPostCreateDto;
import com.ruoyi.system.dto.SysPostUpdateDto;
import com.ruoyi.system.entity.SysPost;
import com.ruoyi.system.mapper.SysPostMapper;
import com.ruoyi.system.query.SysPostQuery;
import com.ruoyi.system.service.SysPostService;
import com.ruoyi.system.vo.SysPostVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 岗位表 服务层实现
 *
 * @author haihuoshu
 */
@Transactional(rollbackFor = Exception.class)
@Service
public class SysPostServiceImpl implements SysPostService {

    @Resource
    private SysPostConverter sysPostConverter;
    @Resource
    private SysPostMapper sysPostMapper;

    /**
     * 分页查询岗位列表
     *
     * @param query 岗位查询参数
     * @return 岗位分页对象
     */
    @Override
    public Page<SysPostVo> pagePost(SysPostQuery query) {
        return sysPostMapper.selectPageByQuery(query)
                .map(sysPostConverter::toVo);
    }

    /**
     * 查询岗位列表（不分页，用于导出）
     *
     * @param query 岗位查询参数
     * @return 岗位列表
     */
    @Override
    public List<SysPostVo> listPost(SysPostQuery query) {
        return sysPostConverter.toVo(sysPostMapper.selectListByQuery(query));
    }

    /**
     * 查询岗位信息
     *
     * @param postId 岗位ID
     * @return 岗位信息
     */
    @Override
    public SysPostVo getPost(Long postId) {
        SysPost post = this.validatePostExists(postId);
        return sysPostConverter.toVo(post);
    }

    /**
     * 查询所有岗位（用于选择框）
     *
     * @return 岗位列表
     */
    @Override
    public List<SysPostVo> listPostAll() {
        return sysPostConverter.toVo(sysPostMapper.selectPostAll());
    }

    /**
     * 根据用户ID查询岗位ID列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    @Override
    public List<Long> listPostIdsByUserId(Long userId) {
        return sysPostMapper.selectPostListByUserId(userId);
    }

    /**
     * 新增岗位
     *
     * @param dto 岗位信息
     */
    @Override
    public void createPost(SysPostCreateDto dto) {
        this.validatePostNameUnique(null, dto.getPostName());
        this.validatePostCodeUnique(null, dto.getPostCode());

        SysPost entity = sysPostConverter.toEntity(dto);
        entity.setStatus(StringUtils.defaultIfBlank(entity.getStatus(), UserConstants.NORMAL));

        sysPostMapper.insert(entity);
    }

    /**
     * 修改岗位
     *
     * @param dto 岗位信息
     */
    @Override
    public void updatePost(SysPostUpdateDto dto) {
        this.validatePostExists(dto.getId());
        this.validatePostNameUnique(dto.getId(), dto.getPostName());
        this.validatePostCodeUnique(dto.getId(), dto.getPostCode());

        SysPost entity = sysPostConverter.toEntity(dto);

        sysPostMapper.update(entity);
    }

    /**
     * 批量删除岗位
     *
     * @param postIds 需要删除的岗位ID
     */
    @Override
    public void deletePost(List<Long> postIds) {
        List<SysPost> postList = sysPostMapper.selectListByIds(postIds);

        if (CollectionUtils.isNotEmpty(postList)) {
            postList.forEach(post -> {
                if (sysPostMapper.countUserByPostId(post.getId()) > 0) {
                    throw new ServiceException(String.format("%1$s已分配,不能删除", post.getPostName()));
                }
            });
        }

        sysPostMapper.deleteBatchByIds(postIds);
    }

    /**
     * 校验岗位是否存在
     *
     * @param postId 岗位ID
     * @return 岗位信息
     */
    private SysPost validatePostExists(Long postId) {
        SysPost post = sysPostMapper.selectOneById(postId);
        if (Objects.isNull(post)) {
            throw new ServiceException("岗位不存在");
        }
        return post;
    }

    /**
     * 校验岗位名称是否唯一
     *
     * @param postId   岗位ID
     * @param postName 岗位名称
     */
    private void validatePostNameUnique(Long postId, String postName) {
        SysPost post = sysPostMapper.selectOneByPostName(postName);
        if (Objects.nonNull(post) && ObjectUtils.notEqual(post.getId(), postId)) {
            throw new ServiceException("岗位名称已存在");
        }
    }

    /**
     * 校验岗位编码是否唯一
     *
     * @param postId   岗位ID
     * @param postCode 岗位编码
     */
    private void validatePostCodeUnique(Long postId, String postCode) {
        SysPost post = sysPostMapper.selectOneByPostCode(postCode);
        if (Objects.nonNull(post) && ObjectUtils.notEqual(post.getId(), postId)) {
            throw new ServiceException("岗位编码已存在");
        }
    }

}