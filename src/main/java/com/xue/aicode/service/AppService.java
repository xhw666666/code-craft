package com.xue.aicode.service;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.xue.aicode.entity.app.App;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.model.dto.app.AppAddRequest;
import com.xue.aicode.model.dto.app.AppQueryRequest;
import com.xue.aicode.model.dto.app.AppUpdateRequest;
import com.xue.aicode.model.vo.app.AppVO;
import jakarta.servlet.http.HttpServletRequest;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
public interface AppService extends IService<App> {

    /**
     * 创建应用
     *
     * @param appAddRequest 应用添加请求
     * @param request       HTTP请求
     * @return 新应用 id
     */
    long addApp(AppAddRequest appAddRequest, HttpServletRequest request);

    /**
     * 根据 id 获取应用
     *
     * @param id 应用id
     * @return 应用信息
     */
    App getAppById(Long id);

    /**
     * 根据 id 获取应用VO
     *
     * @param id 应用id
     * @return 应用VO信息
     */
    AppVO getAppVOById(Long id);

    /**
     * 更新应用
     *
     * @param appUpdateRequest 应用更新请求
     * @param request          HTTP请求
     * @return 是否成功
     */
    boolean updateApp(AppUpdateRequest appUpdateRequest, HttpServletRequest request);

    /**
     * 删除应用
     *
     * @param id      应用id
     * @param request HTTP请求
     * @return 是否成功
     */
    boolean deleteApp(Long id, HttpServletRequest request);

    /**
     * 分页获取应用列表（用户自己的应用）
     *
     * @param appQueryRequest 查询请求
     * @param request         HTTP请求
     * @return 分页结果
     */
    Page<AppVO> listMyAppByPage(AppQueryRequest appQueryRequest, HttpServletRequest request);

    /**
     * 分页获取精选应用列表
     *
     * @param appQueryRequest 查询请求
     * @return 分页结果
     */
    Page<AppVO> listFeaturedAppByPage(AppQueryRequest appQueryRequest);

    /**
     * 分页获取应用列表（管理员）
     *
     * @param appQueryRequest 查询请求
     * @return 分页结果
     */
    Page<AppVO> listAppByPage(AppQueryRequest appQueryRequest);

    /**
     * 获取应用VO
     *
     * @param app 应用实体
     * @return 应用VO
     */
    AppVO getAppVO(App app);

    /**
     * 获取应用VO列表
     *
     * @param appList 应用实体列表
     * @return 应用VO列表
     */
    List<AppVO> getAppVOList(List<App> appList);

    /**
     * 获取查询包装器
     *
     * @param appQueryRequest 查询请求
     * @return 查询包装器
     */
    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);

    /**
     * 验证应用是否属于当前用户
     *
     * @param app    应用
     * @param userId 用户id
     * @return 是否属于
     */
    boolean isAppBelongToUser(App app, Long userId);

    Flux<String> chatToGenCode(Long appId, String message, User loginUser);

    String deployApp(Long appId, User loginUser);

    void generateAppScreenshotAsync(Long appId, String appUrl);

    /**
     * 停止代码生成
     *
     * @param appId     应用ID
     * @param loginUser 登录用户
     * @return 是否成功停止
     */
    boolean stopCodeGeneration(Long appId, User loginUser);
}
