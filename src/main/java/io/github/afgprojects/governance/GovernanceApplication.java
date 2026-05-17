package io.github.afgprojects.governance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 服务治理模块启动类
 *
 * <p>提供配置中心核心功能，包括：
 * <ul>
 *   <li>配置分组管理</li>
 *   <li>配置项元数据管理</li>
 *   <li>配置值管理</li>
 *   <li>配置变更历史记录</li>
 *   <li>gRPC 配置推送</li>
 *   <li>用户认证与登录</li>
 * </ul>
 *
 * @author afg-projects
 * @since 1.0.0
 */
@SpringBootApplication
public class GovernanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GovernanceApplication.class, args);
    }
}
