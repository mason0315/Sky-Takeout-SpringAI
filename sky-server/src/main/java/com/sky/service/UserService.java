package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.vo.UserLoginVO;
import org.springframework.stereotype.Service;

import javax.security.auth.login.LoginException;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-18
 */
@Service
public interface UserService {
    public User wxLogin(UserLoginDTO userLoginDTO) throws LoginException;
}
