# UhfRemote

UHF RFID 读写器 Android 示例：`com.leo.uhf.rfid` 提供可复用的连接和标签操作能力，`com.leo.uhf.demo` 提供可替换的 Mock 业务页面。应用入口与业务示例已经解耦，客户可以只保留 RFID 能力层。

## 这个项目包含什么

| 层 | 包 | 作用 | 客户如何处理 |
| --- | --- | --- | --- |
| RFID 能力 | `com.leo.uhf.rfid` | 读写器连接、设备配置、盘点和标签读写 | **整包复用** |
| 通用框架 | `com.leo.uhf.core` | 页面基类、适配器、通用弹窗和少量工具 | 按需取用 |
| 业务 Demo | `com.leo.uhf.demo` | 库存、订单、发货、反馈和我的页面；均为 Mock 数据 | 参考交互后删除 |
| 应用壳 | `com.leo.uhf.app` | 启动、RFID 导航和崩溃处理，不依赖 `demo` | 参考 |

## 项目结构

```text
app/src/main/java/com/leo/uhf/
├── app/            应用壳：启动、RFID 导航、崩溃处理
├── core/           精简通用层
│   ├── base/       BaseActivity、BaseFragment
│   ├── adapter/    RFID 导航适配器
│   └── widget/     通用弹窗和控件
├── demo/           独立业务示例：DemoMainActivity、auth/order/shipment/stock/feedback
└── rfid/           RFID 能力层
    ├── common/     RFID Activity/Fragment 基类
    ├── config/     连接、功率、协议、盘点区域和设备信息配置
    ├── connection/ BLE 设备与串口连接组件
    ├── inventory/  批量盘点页面
    ├── tag/        单标签读写页面
    ├── core/       会话、连接、配置、盘点、标签操作
    ├── bridge/     Native SDK 桥接
    ├── transport/  BLE、Wi-Fi、串口
    ├── model/      数据模型与枚举
    ├── storage/    连接与配置持久化
    ├── service/    前台连接服务
    └── util/       Hex 编解码、协议编码、芯片型号
```

## RFID 能力总览

- 连接方式：BLE、Wi-Fi、串口直连
- 支持模块：R2000、R2000Plus、RM610、RM8011 旗连/MagicRF
- 设备能力：读写器配置、连续盘点、单标签读写、锁定、灭活、标签掩码和 CSV 导出

## 快速开始

1. 使用 Android Studio 打开项目并同步 Gradle。
2. 连接 Android 设备后运行 `app`。
3. 在配置页选择 BLE、Wi-Fi 或串口连接读写器。
4. 连接成功后进入盘点或单标签页面操作标签。

## 集成到你的项目

复制 `com.leo.uhf.rfid`，并按项目需要带上它依赖的 `com.leo.uhf.core` 基类、适配器、弹窗和资源。`app` 不依赖 `demo`；业务示例入口是 `com.leo.uhf.demo.DemoMainActivity`，客户可以整体删除 `demo` 包。

`core` 中未使用的网络封装、自定义权限体系、刷新控件样式和冗余 AOP 已移除。需要网络请求时，请在业务工程中按实际 API 选择 Retrofit/OkHttp 等实现，不要把示例业务耦合回 RFID 能力层。

```java
import com.leo.uhf.rfid.core.Observer;
import com.leo.uhf.rfid.core.Session;
import com.leo.uhf.rfid.model.InventoryItem;
import com.leo.uhf.rfid.model.State;

import java.util.List;

Session.initialize(getApplication());

Session session = Session.getInstance(getApplication());
session.addObserver(new Observer() {
    @Override
    public void onReaderStateChanged(State state) {
        // 更新连接状态
    }

    @Override
    public void onInventoryChanged(List<InventoryItem> items, long totalReads) {
        // 使用盘点结果
    }
});

session.connectWifi("192.168.1.20");
session.startInventory();
```

BLE 和串口分别使用 `Session.connectBle(Device)` 与 `Session.connectSerial(SerialConfig)`。如果目标硬件需要控制串口上电，实现 `SerialPowerController` 并调用带该参数的 `connectSerial` 重载；连接协议仍由 Linkage SDK 负责。

如需单独打开业务示例，可通过隐式 Intent action `com.leo.uhf.action.OPEN_DEMO` 启动 `DemoMainActivity`。RFID 主入口仍由 `SplashActivity` 进入 `MainActivity`。

## 串口连接配置

1. 输入串口路径，例如 `/dev/ttyS1`。
2. 选择模块型号、波特率和上电延时。
3. 点击“连接”，应用会保存下次使用的配置。

串口设备节点权限由客户设备平台控制，可能需要系统签名、设备用户组或 root 配置。当前 SDK 的 `Linkage` 已提供串口打开/关闭 API，因此生产连接不额外复制未经验证的 JNI 库；如客户平台需要不同的上电方式，实现 `SerialPowerController` 即可接入，串口协议仍由 Linkage 负责。

## 开发环境

- Android Studio Hedgehog+
- JDK 21
- Gradle 9.6.1
- Android SDK 34

## 验证

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
  ./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Lint 使用 `app/lint-baseline.xml` 记录现有警告，并保持 `abortOnError` 开启。当前未使用模板资源暂时保留，新增警告不能进入基线。
