# RFID 重构迁移说明

## 包结构对照

| 旧包 | 新包 |
|---|---|
| `com.leo.uhf.business` | `com.leo.uhf.demo` |
| `com.leo.uhf.rfid.api` | `com.leo.uhf.rfid.core` |
| `com.leo.uhf.rfid.api.model` | `com.leo.uhf.rfid.model` |
| `com.leo.uhf.rfid.demo` | `com.leo.uhf.rfid.ui` |
| `com.leo.uhf.rfid.domain` | `com.leo.uhf.rfid.core` |
| `com.leo.uhf.rfid.session` | `com.leo.uhf.rfid.core` |
| `com.leo.uhf.rfid.sdk` | `com.leo.uhf.rfid.bridge` |
| `com.leo.uhf.rfid.persistence` | `com.leo.uhf.rfid.storage` |
| `com.leo.uhf.rfid.platform.android.service` | `com.leo.uhf.rfid.service` |
| `com.leo.uhf.rfid.platform.android` | `com.leo.uhf.rfid.service` |
| `com.leo.uhf.rfid.transport.*` | `com.leo.uhf.rfid.transport` |

## 类名对照

| 旧类名 | 新类名 |
|---|---|
| `ReaderSessionManager` | `Session` |
| `ReaderSessionCoordinator` | `SessionCoordinator` |
| `ReaderConnectionOrchestrator` | `ConnectionManager` |
| `ReaderConnectionManager` | `ConnectionState` |
| `ReaderConfigurationManager` | `ConfigManager` |
| `ReaderInventoryController` | `InventoryController` |
| `ReaderTagOperations` | `TagOperations` |
| `ReaderObserver` | `Observer` |
| `ReaderStatePublisher` | `StatePublisher` |
| `ReaderState` | `State` |
| `ReaderTag` | `Tag` |
| `ReaderConfiguration` | `Config` |
| `ReaderModuleInfo` | `ModuleInfo` |
| `ReaderConnectionStatus` | `ConnectionStatus` |
| `ReaderConnectionFailure` | `ConnectionFailure` |
| `ReaderQParams` | `QParams` |
| `ReaderAwareActivity` | `RfidActivity` |
| `ReaderFragment` | `RfidFragment` |
| `SingleTagFragment` | `TagFragment` |
| `ReaderConfigFragment` | `ConfigFragment` |
| `InventoryMaskPanelController` | `MaskPanel` |
| `UhfNativeBridge` | `NativeBridge` |
| `ProtocolEncoding` | `ProtocolEncoder` |
| `ChipModelFormatter` | `ChipFormatter` |
| `AndroidMainThreadDispatcher` | `MainThreadDispatcher` |

## API 变更

- 应用初始化和会话入口从 `ReaderSessionManager` 改为 `Session`。
- 观察者接口从 `ReaderObserver` 改为 `Observer`。
- RFID 数据模型从 `rfid.api.model` 迁移至 `rfid.model`，并同步采用精简类名。
- Linkage 适配入口从 `sdk.linkage.UhfNativeBridge` 改为 `bridge.NativeBridge`。
- 业务 Demo 从 `business` 迁移至 `demo`。
- 空的 `BusinessPageActivity` 和 `RfidPageActivity` 已删除；页面直接继承现有页面基类。

## 迁移步骤

1. 更新 imports 和 package 声明，按上表完成包及类名替换。
2. 将 Manifest 中的连接服务更新为
   `com.leo.uhf.rfid.service.ConnectionService`。
3. 将资源 `tools:context` 更新为 `com.leo.uhf.rfid.ui` 下的新页面类名。
4. 按 `docs/SDK_USAGE.md` 使用 `Session`、`Observer`、`State` 和 `Config`。
5. 重新运行 JVM 单元测试；BLE、Wi-Fi 和串口仍需在目标硬件上回归。
