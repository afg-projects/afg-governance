package io.github.afgprojects.governance.grpc;

import io.github.afgprojects.framework.data.core.DataManager;
import io.github.afgprojects.framework.integration.governance.api.*;
import io.github.afgprojects.governance.entity.config.ConfigHistory;
import io.github.afgprojects.governance.entity.config.ConfigItem;
import io.github.afgprojects.governance.entity.config.ConfigValue;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.afgprojects.framework.data.core.condition.Conditions.*;

/**
 * gRPC service implementation for governance configuration management.
 * Provides configuration subscription, retrieval, and publishing capabilities.
 * Uses DataManager for all data operations.
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class GovernanceGrpcServiceImpl extends GovernanceServiceGrpc.GovernanceServiceImplBase {

    private final ConfigStreamManager streamManager;
    private final DataManager dataManager;

    /**
     * Subscribe to configuration changes.
     * This is a server-side streaming RPC that keeps the connection open
     * and pushes configuration changes to the client.
     */
    @Override
    public void subscribeConfig(SubscribeConfigRequest request,
                                StreamObserver<ConfigChangeNotification> responseObserver) {
        String serviceName = request.getServiceName();
        log.info("Config subscription request from service: {}", serviceName);

        // Register the stream
        streamManager.registerStream(serviceName, responseObserver);

        // Push current configurations immediately
        Map<String, String> configs = getAllConfigValues();
        configs.forEach((key, value) -> {
            ConfigChangeNotification notification = ConfigChangeNotification.newBuilder()
                .setKey(key)
                .setValue(value)
                .setChangeType(ChangeType.CHANGE_TYPE_CREATE)
                .setTimestamp(System.currentTimeMillis())
                .build();
            responseObserver.onNext(notification);
        });

        // Keep the stream open, do not call onCompleted
    }

    /**
     * Get configurations by keys or prefix.
     */
    @Override
    public void getConfigs(GetConfigsRequest request, StreamObserver<GetConfigsResponse> responseObserver) {
        Map<String, String> configs;

        if (!request.getKeysList().isEmpty()) {
            // Get specific keys
            configs = new HashMap<>();
            for (String key : request.getKeysList()) {
                getConfigValueByKey(key)
                    .ifPresent(value -> configs.put(key, value));
            }
        } else if (!request.getPrefix().isEmpty()) {
            // Get by prefix
            configs = getConfigValuesByPrefix(request.getPrefix());
        } else {
            // Get all
            configs = getAllConfigValues();
        }

        GetConfigsResponse response = GetConfigsResponse.newBuilder()
            .putAllConfigs(configs)
            .setVersion(System.currentTimeMillis())
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    /**
     * Publish a configuration change.
     */
    @Override
    public void publishConfig(PublishConfigRequest request, StreamObserver<PublishConfigResponse> responseObserver) {
        String key = request.getKey();
        String value = request.getValue();
        String reason = request.getReason();
        String operator = request.getOperator();

        log.info("Publish config request: key={}, operator={}", key, operator);

        try {
            // Find the config item by code
            ConfigItem item = findConfigItemByCode(key);

            if (item == null) {
                responseObserver.onNext(PublishConfigResponse.newBuilder()
                    .setSuccess(false)
                    .setErrorMessage("Config item not found: " + key)
                    .build());
                responseObserver.onCompleted();
                return;
            }

            // Update the config value
            updateConfigValue(item.getId(), value, reason, operator);

            // Push change notification
            streamManager.pushConfigChange(key, value, ChangeType.CHANGE_TYPE_UPDATE);

            responseObserver.onNext(PublishConfigResponse.newBuilder()
                .setSuccess(true)
                .setVersion(System.currentTimeMillis())
                .build());
        } catch (Exception e) {
            log.error("Failed to publish config: {}", key, e);
            responseObserver.onNext(PublishConfigResponse.newBuilder()
                .setSuccess(false)
                .setErrorMessage(e.getMessage())
                .build());
        }

        responseObserver.onCompleted();
    }

    // ==================== Phase 3 Placeholders ====================

    /**
     * Register a service instance (Phase 3 implementation).
     */
    @Override
    public void registerService(RegisterServiceRequest request, StreamObserver<RegisterServiceResponse> responseObserver) {
        log.info("RegisterService called (Phase 3 placeholder): {}", request.getServiceName());
        responseObserver.onNext(RegisterServiceResponse.newBuilder()
            .setInstanceId("")
            .build());
        responseObserver.onCompleted();
    }

    /**
     * Deregister a service instance (Phase 3 implementation).
     */
    @Override
    public void deregisterService(DeregisterServiceRequest request, StreamObserver<DeregisterServiceResponse> responseObserver) {
        log.info("DeregisterService called (Phase 3 placeholder): {}", request.getInstanceId());
        responseObserver.onNext(DeregisterServiceResponse.newBuilder()
            .setSuccess(true)
            .build());
        responseObserver.onCompleted();
    }

    /**
     * Heartbeat stream for service health monitoring (Phase 3 implementation).
     */
    @Override
    public StreamObserver<HeartbeatRequest> heartbeatStream(StreamObserver<HeartbeatResponse> responseObserver) {
        return new StreamObserver<>() {
            @Override
            public void onNext(HeartbeatRequest request) {
                responseObserver.onNext(HeartbeatResponse.newBuilder()
                    .setAck(true)
                    .setServerTimestamp(System.currentTimeMillis())
                    .build());
            }

            @Override
            public void onError(Throwable t) {
                log.warn("Heartbeat stream error", t);
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }

    /**
     * Discover services (Phase 3 implementation).
     */
    @Override
    public void discoverServices(DiscoverServicesRequest request, StreamObserver<DiscoverServicesResponse> responseObserver) {
        log.info("DiscoverServices called (Phase 3 placeholder): {}", request.getServiceName());
        responseObserver.onNext(DiscoverServicesResponse.newBuilder().build());
        responseObserver.onCompleted();
    }

    // ==================== Private Helper Methods ====================

    /**
     * Find a config item by its code.
     */
    private ConfigItem findConfigItemByCode(String code) {
        return dataManager.findOneByField(ConfigItem.class, ConfigItem::getCode, code)
            .orElse(null);
    }

    /**
     * Get a config value by its key (config item code).
     */
    private java.util.Optional<String> getConfigValueByKey(String key) {
        ConfigItem item = findConfigItemByCode(key);
        if (item == null) {
            return java.util.Optional.empty();
        }
        return dataManager.findOneByField(ConfigValue.class, ConfigValue::getItemId, item.getId())
            .map(ConfigValue::getValue);
    }

    /**
     * Get all config values as a map of key -> value.
     */
    private Map<String, String> getAllConfigValues() {
        return getConfigValuesByPrefix("");
    }

    /**
     * Get config values by prefix.
     */
    private Map<String, String> getConfigValuesByPrefix(String prefix) {
        Map<String, String> result = new HashMap<>();
        List<ConfigItem> items = dataManager.findAll(ConfigItem.class);

        for (ConfigItem item : items) {
            if (prefix.isEmpty() || item.getCode().startsWith(prefix)) {
                dataManager.findOneByField(ConfigValue.class, ConfigValue::getItemId, item.getId())
                    .ifPresent(v -> result.put(item.getCode(), v.getValue()));
            }
        }

        return result;
    }

    /**
     * Update a config value and record history.
     */
    private void updateConfigValue(Long itemId, String newValue, String reason, String operatorName) {
        ConfigValue value = dataManager.findOneByField(ConfigValue.class, ConfigValue::getItemId, itemId)
            .orElseGet(() -> {
                ConfigValue v = new ConfigValue();
                v.setItemId(itemId);
                v.setVersion(0);
                return v;
            });

        String oldValue = value.getValue();

        // Record history
        ConfigHistory history = new ConfigHistory();
        history.setItemId(itemId);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setChangeType(value.getId() == null ? "CREATE" : "UPDATE");
        history.setReason(reason);
        history.setOperatorName(operatorName);
        dataManager.save(ConfigHistory.class, history);

        // Update value
        value.setValue(newValue);
        value.setVersion(value.getVersion() + 1);
        dataManager.save(ConfigValue.class, value);

        log.info("Updated config value for item {}: {} -> {}", itemId, oldValue, newValue);
    }
}