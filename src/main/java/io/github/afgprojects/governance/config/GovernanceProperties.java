package io.github.afgprojects.governance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 服务治理模块配置属性
 *
 * @author afg-projects
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "afg.governance.server")
public class GovernanceProperties {

    /**
     * 是否启用服务治理服务端
     */
    private boolean enabled = true;

    /**
     * gRPC 服务端口
     */
    private int port = 9090;

    /**
     * 配置变更通知是否启用
     */
    private boolean enableConfigNotification = true;

    /**
     * 配置历史保留天数
     */
    private int historyRetentionDays = 90;
}
