package io.github.afgprojects.governance;

import io.github.afgprojects.framework.apt.module.AfgModuleAnnotation;

/**
 * 服务治理中心模块配置
 * id 和 basePackage 默认使用包名最后一部分: governance
 * contextPath 默认为 /governance-api
 */
@AfgModuleAnnotation(
    name = "服务治理中心模块",
    dependencies = {"auth"}
)
public class GovernanceModuleConfig {
}