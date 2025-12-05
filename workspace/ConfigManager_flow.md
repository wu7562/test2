```mermaid
sequenceDiagram
    actor ClientThread
    participant ConfigManager
    participant ConfigMap as ConcurrentHashMap<Class, BaseConfig>
    participant Factory as CommonConfigFactory

    ClientThread->>ConfigManager: getConfig(FooConfig.class)
    ConfigManager->>ConfigMap: get(FooConfig.class)
    alt 已存在
        ConfigMap-->>ConfigManager: FooConfig
        ConfigManager-->>ClientThread: FooConfig instance
    else 未命中
        ConfigManager->>ConfigManager: synchronized block
        ConfigManager->>ConfigMap: get(FooConfig.class)
        alt 第二次仍为空
            ConfigManager->>Factory: createConfig(FooConfig.class)
            Factory-->>ConfigManager: new FooConfig
            ConfigManager->>ConfigMap: put(FooConfig.class, FooConfig instance)
        else 已被其它线程填充
            ConfigManager-->>ConfigManager: 使用已有的 FooConfig
        end
        ConfigManager-->>ClientThread: FooConfig instance
    end

    Note over ConfigMap,ConfigManager: setConfig(FooConfig) 可能由其他线程调用并直接 put, 因此需要 ConcurrentHashMap 保证可见性
```

### 场景说明
1. **调用动机**：
   - 每个配置类（举例 `FooConfig`）都是通过 `ConfigManager.getConfig(FooConfig.class)` 统一获取，避免到处自己实例化。
   - 框架启动期间可能同时有多个线程请求同一配置（比如日志、过滤器等 Bean 初始化时），因此需要确保只创建一次。
   - 运行期也允许调用 `ConfigManager.setConfig(newConfig)` 来热更新配置，这意味着写操作不只发生在启动阶段。

2. **调用示例**：
   ```java
   // 某个组件需要 FooConfig
   FooConfig cfg = ConfigManager.getConfig(FooConfig.class);
   if (cfg.isFeatureEnabled()) {
       // 执行业务逻辑
   }
   
   // 运维或后台任务更新配置
   FooConfig newCfg = loadNewConfigFromDB();
   ConfigManager.setConfig(newCfg); // 立刻覆盖旧值，其它线程读取可见
   ```

3. **为什么用 ConcurrentHashMap**：
   - `getConfig()` 在进入同步块前会先读一次，如果命中就无需加锁，因此读操作发生在锁外，必须依赖 `ConcurrentHashMap` 保证可见性及线程安全。
   - `setConfig()` 随时可能从其他线程调用；如果使用普通 `HashMap` 会破坏内部结构，甚至抛出 `ConcurrentModificationException`。
   - 与其在所有读写上都加 `synchronized`，使用 `ConcurrentHashMap` 能降低争用，提高配置访问性能。
```
