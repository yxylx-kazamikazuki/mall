package com.sky.utils;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "aliyun.oss")
@Data
public class AliOSSYml {

    private String endpoint;

    private String accessKeyId;

    private String accessKeySecrt;

    private String bucketName;

    /*public AliOSSYml() {
    }

    public AliOSSYml(String endpoint, String accessKeyId, String accessKeySecrt, String bucketName) {
        this.endpoint = endpoint;
        this.accessKeyId = accessKeyId;
        this.accessKeySecrt = accessKeySecrt;
        this.bucketName = bucketName;
    }*/

}
