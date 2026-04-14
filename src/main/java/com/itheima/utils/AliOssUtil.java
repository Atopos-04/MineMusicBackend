package com.itheima.utils;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.comm.SignVersion;
import lombok.extern.slf4j.Slf4j;
import java.io.ByteArrayInputStream;

@Slf4j
public class AliOssUtil {

    // 固定的配置信息
    private static final String ENDPOINT = "https://oss-cn-chengdu.aliyuncs.com";
    private static final String ACCESS_KEY_ID = System.getenv("OSS_ACCESS_KEY_ID");
    private static final String ACCESS_KEY_SECRET = System.getenv("OSS_ACCESS_KEY_SECRET");
    private static final String BUCKET_NAME = "cloud--music";
    private static final String REGION = "cn-chengdu";

    /**
     * 上传文件到阿里云 OSSgit
     * @param bytes 文件字节数组
     * @param objectName 在OSS中存储的文件路径和名称 (例如: avatars/test.jpg)
     * @return 文件的访问URL
     */
    public static String upload(byte[] bytes, String objectName) {
        // 使用提供的 Key 创建凭证
        CredentialsProvider credentialsProvider = new DefaultCredentialProvider(ACCESS_KEY_ID, ACCESS_KEY_SECRET);

        // 配置 V4 签名（根据官方示例）
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);

        // 创建 OSSClient 实例
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(ENDPOINT)
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(clientBuilderConfiguration)
                .region(REGION)
                .build();

        try {
            // 上传字节数组
            ossClient.putObject(BUCKET_NAME, objectName, new ByteArrayInputStream(bytes));

            // 组装并返回访问地址 (格式: https://bucketName.endpoint/objectName)
            // 注意：endpoint 去掉 https:// 协议头部分
            String url = "https://" + BUCKET_NAME + "." + ENDPOINT.replace("https://", "") + "/" + objectName;
            log.info("文件上传成功，访问路径: {}", url);
            return url;

        } catch (Exception e) {
            log.error("阿里云OSS上传失败: {}", e.getMessage());
            throw new RuntimeException("文件上传失败");
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}