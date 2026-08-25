# RFID 架构说明

## 目标

RFID 代码既服务于当前库存应用，也作为独立示例能力供客户二次开发。公共入口、
Android 页面、连接实现和 Linkage SDK 细节按职责分离。

## 包结构

```text
com.leo.uhf.rfid
├── ui/                  # RFID 页面、弹窗和适配器
├── core/                # 会话、连接、配置、盘点和标签逻辑
├── bridge/              # SDK 能力接口与 Linkage 适配
├── transport/           # 蓝牙、串口和 Wi-Fi 物理连接
├── model/               # RFID 数据模型
├── storage/             # MMKV 和配置存储
├── service/             # Android Service 和主线程调度
└── util/                # 编解码、协议和芯片型号格式化
```

订单、库存、出货和认证等业务代码位于 `com.leo.uhf.demo`，不与 RFID 核心混合。

## 运行链路

```text
业务或 RFID UI 页面
        ↓
Session
        ↓
SessionCoordinator
        ↓
ConnectionManager / CommandExecutor
        ↓
TransportBridge 等能力接口
        ↓
NativeBridge
        ↓
com.uhf.linkage.Linkage
```

`Session` 是进程级生产入口，负责创建默认依赖。`SessionCoordinator` 协调会话、
配置、盘点和标签操作；`ConnectionManager` 负责连接代次、握手、心跳和旧任务清理。
SDK 命令通过单线程执行器串行运行，观察者通知切回主线程。

## 串口边界

```text
connectSerial
  → SerialPowerController.powerOn()
  → 等待模块就绪
  → NativeBridge.openSerial(path)
  → Linkage.open_serial(path)
  → 复用统一握手和参数初始化
```

Linkage 已经负责串口读取线程、协议封装和解析，因此工程不再维护另一套并行串口
传输实现或串口 JNI。由于 `open_serial` 不接收波特率，公开串口配置固定为
`115200`。

直连串口模块会先按用户选择设置 Linkage 的射频解析类型；其中
`ModuleSubtype.RM8011` 映射为 `setRFModuleType(1)`。蓝牙和 Wi-Fi 使用板卡透传模式
`setRFModuleType(2)`，随后通过 `getBoardModuleType` 读取真实模块类型，两者不能混用。

## 生命周期和竞态

每次连接尝试拥有递增代次。握手、进度、失败和断开回调只有在代次仍为当前值时才能
更新状态；旧任务只关闭自己捕获的传输资源，不能覆盖新连接。页面观察者应在 View
销毁时移除，异步回调不得持有已销毁的 View。

`State` 的含义如下：

- `isConnected()`：已完成设备验证和参数初始化，可以执行 RFID 操作。
- `hasTransportLink()`：物理传输通道已经建立。
- `isInitializing()`：正在读取模块信息或更新设备参数。

## 测试边界

JVM 单元测试覆盖模型、掩码解析、读取格式化、连接代次和连接失败状态。真实 BLE、
Wi-Fi、串口设备仍需在目标硬件上验证，尤其是厂商上电控制和系统设备节点权限；
不以 JVM Fake 代替真机回归。
