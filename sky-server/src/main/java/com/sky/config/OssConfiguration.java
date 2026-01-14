package com.sky.config;

import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-14
 */
@Configuration
@Slf4j
public class OssConfiguration {
    @Bean
    @ConditionalOnMissingBean
   public AliOssUtil aliOssUtil(AliOssProperties aliOssProperties) {
       log.info("开始创建阿里云文件上传工具类对象");
      String endpoint = aliOssProperties.getEndpoint();
      String accessKeyId = aliOssProperties.getAccessKeyId();
      String accessKeySecret = aliOssProperties.getAccessKeySecret();
      String bucketName = aliOssProperties.getBucketName();
      return new AliOssUtil(endpoint, accessKeyId, accessKeySecret, bucketName);
   }
}
