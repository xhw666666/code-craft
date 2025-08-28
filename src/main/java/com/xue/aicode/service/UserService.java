package com.xue.aicode.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.xue.aicode.entity.user.User;
import com.xue.aicode.model.dto.user.UserQueryRequest;
import com.xue.aicode.model.vo.user.LoginUserVO;
import com.xue.aicode.model.vo.user.UserVO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author xuehw
 * @since 2025-08-13
 */
public interface UserService extends IService<User> {
    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);


    /**
     * 用户登录
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @return 新用户 id
     */
    LoginUserVO userLogin(String userAccount, String userPassword,HttpServletRequest request);

    /**
     * 用户注销
     *
     * @param request
     * @return
     */
    boolean userLogout(HttpServletRequest request);


    String getEncryptPassword(String userPassword);

    User getLoginUser(HttpServletRequest request);

    LoginUserVO getLoginUserVo(User user);

    UserVO getUserVo(User user);

    List<UserVO> getUserVoList(List<User> userList);

    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);
}
