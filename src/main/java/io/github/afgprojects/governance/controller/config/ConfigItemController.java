package io.github.afgprojects.governance.controller.config;

import io.github.afgprojects.framework.data.core.DataManager;
import io.github.afgprojects.framework.data.core.condition.Conditions;
import io.github.afgprojects.governance.entity.config.ConfigItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/governance/config/items")
@RequiredArgsConstructor
public class ConfigItemController {

    private final DataManager dataManager;

    @GetMapping
    public List<ConfigItem> list(@RequestParam(required = false) Long groupId) {
        if (groupId != null) {
            return dataManager.entity(ConfigItem.class)
                .query()
                .where(Conditions.builder(ConfigItem.class)
                    .eq(ConfigItem::getGroupId, groupId)
                    .eq(ConfigItem::getStatus, 1)
                    .eq(ConfigItem::getDeleted, false)
                    .build())
                .list();
        }
        return dataManager.entity(ConfigItem.class)
            .query()
            .where(Conditions.builder(ConfigItem.class)
                .eq(ConfigItem::getDeleted, false)
                .build())
            .list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfigItem> get(@PathVariable Long id) {
        return dataManager.findById(ConfigItem.class, id)
            .filter(i -> !i.getDeleted())
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ConfigItem> getByCode(@PathVariable String code) {
        return dataManager.findOneByField(ConfigItem.class, ConfigItem::getCode, code)
            .filter(i -> !i.getDeleted())
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ConfigItem create(@RequestBody ConfigItem item) {
        // Check if code already exists in the group
        var existing = dataManager.entity(ConfigItem.class)
            .query()
            .where(Conditions.builder(ConfigItem.class)
                .eq(ConfigItem::getGroupId, item.getGroupId())
                .eq(ConfigItem::getCode, item.getCode())
                .build())
            .one();
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Config item code already exists in this group: " + item.getCode());
        }
        item.setDeleted(false);
        return dataManager.save(ConfigItem.class, item);
    }

    @PutMapping("/{id}")
    @Transactional
    public ConfigItem update(@PathVariable Long id, @RequestBody ConfigItem item) {
        ConfigItem existing = dataManager.findById(ConfigItem.class, id)
            .filter(i -> !i.getDeleted())
            .orElseThrow(() -> new IllegalArgumentException("Config item not found: " + id));

        existing.setName(item.getName());
        existing.setDescription(item.getDescription());
        existing.setType(item.getType());
        existing.setDefaultValue(item.getDefaultValue());
        existing.setOptions(item.getOptions());
        existing.setValidation(item.getValidation());
        existing.setPlaceholder(item.getPlaceholder());
        existing.setIsSecret(item.getIsSecret());
        existing.setIsRequired(item.getIsRequired());
        existing.setIsDynamic(item.getIsDynamic());
        existing.setSort(item.getSort());
        existing.setStatus(item.getStatus());

        return dataManager.save(ConfigItem.class, existing);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ConfigItem item = dataManager.findById(ConfigItem.class, id)
            .filter(i -> !i.getDeleted())
            .orElseThrow(() -> new IllegalArgumentException("Config item not found: " + id));
        item.setDeleted(true);
        dataManager.save(ConfigItem.class, item);
        return ResponseEntity.ok().build();
    }
}