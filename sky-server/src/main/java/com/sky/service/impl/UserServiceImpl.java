package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import netscape.javascript.JSObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.security.auth.login.LoginException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-18
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {
    public static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";
    
    @Autowired
    private HttpClientUtil httpClientUtil;
    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;

    public User wxLogin(UserLoginDTO userLoginDTO) throws LoginException {
        String openid = getOpenid(userLoginDTO);
        //判断是否登录成功
        if (openid == null || openid.isEmpty()) {
            throw new LoginException("微信登录失败");
        }
        //判断是否为新用户
        User user = userMapper.getByOpenid(openid);
        
        //如果是新用户自动注册
        if(user == null){
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            userMapper.insert(user);
        }
        //返回
        return user;
    }

    private String getOpenid(UserLoginDTO userLoginDTO) {
        //获得Open id
        //httpClient调用微信接口服务，获取微信用户信息
        Map<String,String> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code", userLoginDTO.getCode());
        map.put("grant_type","authorization_code");
        String json=HttpClientUtil.doGet(WX_LOGIN_URL,map);
        log.info("微信登录响应: {}", json); // 添加日志输出
        if(json == null || json.isEmpty()){
            log.error("微信登录接口返回空结果");
            return null;
        }
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject == null){
            log.error("解析微信登录响应JSON失败: {}", json);
            return null;
        }
        // 检查是否包含错误码
        if(jsonObject.containsKey("errcode")){
            Integer errcode = jsonObject.getInteger("errcode");
            String errmsg = jsonObject.getString("errmsg");
            log.error("微信登录接口返回错误，错误码: {}, 错误信息: {}", errcode, errmsg);
            return null;
        }
        String openid = jsonObject.getString("openid");
        log.info("获取到的openid: {}", openid);
        return openid;
    }
}
