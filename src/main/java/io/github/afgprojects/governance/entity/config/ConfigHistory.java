package io.github.afgprojects.governance.entity.config;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_config_history", indexes = {
    @Index(name = "idx_config_history_item", columnList = "item_id"),
    @Index(name = "idx_config_history_operator", columnList = "operator_id"),
    @Index(name = "idx_config_history_time", columnList = "create_time"),
    @Index(name = "idx_config_history_tenant", columnList = "tenant_id")
})
public class ConfigHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "change_type", nullable = false, length = 20)
    private String changeType;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "operator_id")
    private Long operatorId;

    @Column(name = "operator_name", length = 50)
    private String operatorName;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}