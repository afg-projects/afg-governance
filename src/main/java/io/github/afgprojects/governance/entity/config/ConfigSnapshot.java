package io.github.afgprojects.governance.entity.config;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sys_config_snapshot", indexes = {
    @Index(name = "idx_config_snapshot_tag", columnList = "tag"),
    @Index(name = "idx_config_snapshot_group", columnList = "group_id"),
    @Index(name = "idx_config_snapshot_tenant", columnList = "tenant_id")
})
public class ConfigSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "tag", length = 50)
    private String tag;

    @Column(name = "data", columnDefinition = "LONGTEXT")
    private String data;

    @Column(name = "group_id")
    private Long groupId;

    @Column(name = "creator_id")
    private Long creatorId;

    @Column(name = "creator_name", length = 50)
    private String creatorName;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
