plugins {
    alias(libs.plugins.afg.framework)
}

group = "io.github.afgprojects"
version = providers.gradleProperty("version").get()

// AFG 插件配置
configure<io.github.afgprojects.framework.core.gradle.extension.AfgExtension> {
    springBootVersion.set("4.0.6")
    frameworkVersion.set("1.0.0-SNAPSHOT")
    useLombok.set(true)
    useJsr305.set(true)
    useValidation.set(true)
    standalone.set(true)  // 独立部署模式
}

dependencies {
    // AFG Framework
    implementation(libs.afg.framework.spring.boot.starter)
    implementation(libs.afg.framework.data.jdbc)
    implementation(libs.afg.framework.data.liquibase)
    implementation(libs.afg.framework.core)
    implementation(libs.afg.framework.auth.server)
    implementation(libs.afg.framework.security.core)
    implementation(libs.afg.framework.afg.governance)

    // Spring Boot
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)

    // gRPC
    implementation(libs.grpc.netty.shaded)
    implementation(libs.grpc.protobuf)
    implementation(libs.grpc.stub)
    implementation(libs.grpc.server.spring.boot.starter)

    // Database
    runtimeOnly(libs.h2)

    // Test
    testImplementation(libs.spring.boot.starter.test)
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
