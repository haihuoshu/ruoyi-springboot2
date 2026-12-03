package com.ruoyi.system.service;

import com.mybatisflex.core.paginate.Page;
import com.ruoyi.system.dto.SysPostCreateDto;
import com.ruoyi.system.dto.SysPostUpdateDto;
import com.ruoyi.system.query.SysPostQuery;
import com.ruoyi.system.vo.SysPostVo;

import javax.validation.Valid;
import java.util.List;

/**
 * 岗位表 服务层
 *
 * @author haihuoshu
 */
public interface SysPostService {

    /**
     * 分页查询岗位列表
     *
     * @param query 岗位查询参数
     * @return 岗位分页对象
     */
    Page<SysPostVo> pagePost(@Valid SysPostQuery query);

    /**
     * 查询岗位列表（不分页，用于导出）
     *
     * @param query 岗位查询参数
     * @return 岗位列表
     */
    List<SysPostVo> listPost(SysPostQuery query);

    /**
     * 查询岗位信息
     *
     * @param postId 岗位ID
     * @return 岗位信息
     */
    SysPostVo getPost(Long postId);

    /**
     * 查询所有岗位（用于选择框）
     *
     * @return 岗位列表
     */
    List<SysPostVo> listPostAll();

    /**
     * 根据用户ID查询岗位ID列表
     *
     * @param userId 用户ID
     * @return 选中岗位ID列表
     */
    List<Long> listPostIdsByUserId(Long userId);

    /**
     * 新增岗位
     *
     * @param dto 岗位信息
     */
    void createPost(@Valid SysPostCreateDto dto);

    /**
     * 修改岗位
     *
     * @param dto 岗位信息
     */
    void updatePost(@Valid SysPostUpdateDto dto);

    /**
     * 批量删除岗位
     *
     * @param postIds 需要删除的岗位ID
     */
    void deletePost(List<Long> postIds);

}