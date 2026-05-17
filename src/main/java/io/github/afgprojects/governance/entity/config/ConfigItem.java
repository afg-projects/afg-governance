package io.github.afgprojects.governance.entity.config;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_config_item", indexes = {
    @Index(name = "idx_config_item_code", columnList = "code"),
    @Index(name = "idx_config_item_tenant", columnList = "tenant_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_config_item_group_code", columnNames = {"group_id", "code"})
})
public class ConfigItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_id", nullable = false)
    private Long groupId;

    @Column(name = "code", nullable = false, length = 100)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "type", nullable = false, length = 20)
    private String type = "STRING";

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    @Column(name = "options", columnDefinition = "TEXT")
    private String options;

    @Column(name = "validation", columnDefinition = "TEXT")
    private String validation;

    @Column(name = "placeholder", length = 200)
    private String placeholder;

    @Column(name = "is_secret")
    private Boolean isSecret = false;

    @Column(name = "is_required")
    private Boolean isRequired = false;

    @Column(name = "is_dynamic")
    private Boolean isDynamic = true;

    @Column(name = "sort")
    private Integer sort = 0;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "deleted")
    private Boolean deleted = false;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}