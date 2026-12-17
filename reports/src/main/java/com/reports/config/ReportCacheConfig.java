package com.reports.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 报表查询缓存配置
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "reports.cache")
public class ReportCacheConfig {

    /** 查询结果缓存时长(如30s/1m/2m, 0s关闭缓存), 默认1分钟 */
    private Duration ttl = Duration.ofMinutes(1);

    public long getTtlMillis() {
        return ttl == null ? 0L : ttl.toMillis();
    }

}
