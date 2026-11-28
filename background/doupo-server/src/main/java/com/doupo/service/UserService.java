package com.doupo.service;

import com.doupo.dto.UserLoginDTO;
import com.doupo.entity.User;

public interface UserService {

    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    User wxLogin(UserLoginDTO userLoginDTO);

    /**
     * 本地演示登录，仅在缺少微信凭据时用于 H5 调试
     */
    User demoLogin(String name);
}
