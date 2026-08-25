package com.leo.uhf.rfid.config;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.text.TextUtils;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.graphics.Insets;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.hjq.permissions.XXPermissions;
import com.hjq.permissions.permission.PermissionLists;
import com.leo.uhf.R;
import com.leo.uhf.rfid.common.RfidActivity;
import com.leo.uhf.rfid.model.DisconnectReason;
import com.leo.uhf.rfid.model.InventoryArea;
import com.leo.uhf.rfid.model.Rm610PowerLevels;
import com.leo.uhf.rfid.model.ModuleSubtype;
import com.leo.uhf.rfid.model.Config;
import com.leo.uhf.rfid.model.ConnectionStatus;
import com.leo.uhf.rfid.model.ReaderException;
import com.leo.uhf.rfid.core.Observer;
import com.leo.uhf.rfid.core.Session;
import com.leo.uhf.rfid.model.State;
import com.leo.uhf.rfid.model.TagProtocol;
import com.leo.uhf.rfid.model.ConnectionType;
import com.leo.uhf.rfid.transport.SerialConfig;
import com.leo.uhf.rfid.connection.BleDeviceSheet;
import com.leo.uhf.rfid.config.DeviceInfoSheet;
import com.leo.uhf.core.widget.MessageDialog;
import com.leo.uhf.core.widget.SelectDialog;
import com.leo.uhf.rfid.config.InventoryRangeDialog;
import com.leo.uhf.rfid.connection.SerialConfigDialog;
import com.leo.uhf.rfid.common.RfidFragment;
import com.leo.uhf.rfid.config.IpAddressInputView;
import com.leo.uhf.core.util.ThrowableUtils;
import com.leo.uhf.core.util.ViewUtils;
import com.hjq.base.BaseDialog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** RFID 读写器连接与参数配置页面。 */
@SuppressLint({"LogNotTimber", "ClickableViewAccessibility"})
public final class ConfigFragment extends RfidFragment implements Observer {
    private static final String TAG = "UhfReader/Config";
    private static final String DEVICE_INFO_DIALOG_TAG = "reader_device_info";

    private Session session;
    private TextView statusView;
    private TextView disconnectReasonView;
    private TextView powerValueView;
    private TextView protocolView;
    private TextView workModeView;
    private TextView sessionView;
    private TextView blfView;
    private TextView inventoryAreaView;
    private TextView bleDeviceView;
    private View deviceInfoButton;
    private IpAddressInputView wifiAddressView;
    private SeekBar powerSeekBar;
    private View powerRangeView;
    private TextView powerMaxView;
    private View hardwareSection;
    private View protocolSection;
    private View rateSection;
    private View bleActions;
    private View wifiActions;
    private View serialActions;
    private View disconnectRow;
    private TextView connectedTargetView;
    private View workModeRow;
    private View blfRow;
    private View configRoot;
    private ScrollView configScroll;
    private View inputGuardTop;
    private View inputGuardBottom;
    private SwitchMaterial bleSwitch;
    private SwitchMaterial wifiSwitch;
    private SwitchMaterial serialSwitch;
    private Config configuration;
    private State readerState = State.disconnected();
    private boolean bindingUi;
    private ConfigCoordinator coordinator;
    private int powerProgressBeforeDrag;
    private int imeInsetBottom;
    private int configScrollBaseBottomPadding;

    public static ConfigFragment newInstance() { return new ConfigFragment(); }

    @Override
    protected int getLayoutId() { return R.layout.reader_config_fragment; }

    @Override
    protected void initView() {
        coordinator = new ConfigCoordinator(this, this::runOnViewThread,
                message -> toast(message));
        statusView = findViewById(R.id.tv_config_status);
        disconnectReasonView = findViewById(R.id.tv_config_disconnect_reason);
        powerValueView = findViewById(R.id.tv_config_power_value);
        protocolView = findViewById(R.id.tv_config_protocol);
        workModeView = findViewById(R.id.tv_config_work_mode);
        sessionView = findViewById(R.id.tv_config_session);
        blfView = findViewById(R.id.tv_config_blf);
        inventoryAreaView = findViewById(R.id.tv_config_inventory_area);
        bleDeviceView = findViewById(R.id.tv_config_ble_device);
        deviceInfoButton = findViewById(R.id.ibtn_config_device_info);
        wifiAddressView = findViewById(R.id.et_config_wifi_ip);
        powerSeekBar = findViewById(R.id.sb_config_power);
        powerRangeView = findViewById(R.id.row_config_power_range);
        powerMaxView = findViewById(R.id.tv_config_power_max);
        hardwareSection = findViewById(R.id.ll_config_hardware);
        protocolSection = findViewById(R.id.ll_config_protocol);
        rateSection = findViewById(R.id.ll_config_rate);
        bleActions = findViewById(R.id.ll_config_ble_actions);
        wifiActions = findViewById(R.id.ll_config_wifi_actions);
        serialActions = findViewById(R.id.ll_config_serial_actions);
        disconnectRow = findViewById(R.id.ll_config_disconnect);
        connectedTargetView = findViewById(R.id.tv_config_connected_target);
        workModeRow = findViewById(R.id.row_config_work_mode);
        blfRow = findViewById(R.id.row_config_blf);
        configRoot = findViewById(R.id.fl_config_root);
        configScroll = findViewById(R.id.sv_config_root);
        inputGuardTop = findViewById(R.id.v_config_input_guard_top);
        inputGuardBottom = findViewById(R.id.v_config_input_guard_bottom);
        bleSwitch = findViewById(R.id.sw_config_ble);
        wifiSwitch = findViewById(R.id.sw_config_wifi);
        serialSwitch = findViewById(R.id.sw_config_serial);

        bindingUi = true;
        bleSwitch.setChecked(true);
        wifiSwitch.setChecked(false);
        serialSwitch.setChecked(false);
        bindingUi = false;
        bindTransportRows(ConnectionType.BLE, false);
        setHardwareEnabled(false);

        bleSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (bindingUi) { return; }
            if (!isChecked && !wifiSwitch.isChecked() && !serialSwitch.isChecked()) {
                buttonView.setChecked(true);
                return;
            }
            if (!isChecked) { return; }
            bindingUi = true;
            wifiSwitch.setChecked(false);
            serialSwitch.setChecked(false);
            bindingUi = false;
            dismissWifiKeyboard();
            bindTransportRows(ConnectionType.BLE, readerState.hasTransportLink());
        });
        wifiSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (bindingUi) { return; }
            if (!isChecked && !bleSwitch.isChecked() && !serialSwitch.isChecked()) {
                buttonView.setChecked(true);
                return;
            }
            if (!isChecked) { return; }
            bindingUi = true;
            bleSwitch.setChecked(false);
            serialSwitch.setChecked(false);
            bindingUi = false;
            bindTransportRows(ConnectionType.WIFI, readerState.hasTransportLink());
        });
        serialSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (bindingUi) { return; }
            if (!isChecked && !bleSwitch.isChecked() && !wifiSwitch.isChecked()) {
                buttonView.setChecked(true);
                return;
            }
            if (!isChecked) { return; }
            bindingUi = true;
            bleSwitch.setChecked(false);
            wifiSwitch.setChecked(false);
            bindingUi = false;
            dismissWifiKeyboard();
            bindTransportRows(ConnectionType.SERIAL, readerState.hasTransportLink());
        });
        deviceInfoButton.setOnClickListener(view -> showDeviceInfo());
        findViewById(R.id.btn_config_ble_scan).setOnClickListener(view -> showBleDevices());
        findViewById(R.id.btn_config_wifi_connect).setOnClickListener(view -> connectWifi());
        findViewById(R.id.btn_config_serial_connect).setOnClickListener(view -> showSerialConfig());
        findViewById(R.id.btn_config_disconnect).setOnClickListener(view -> disconnectDevice());
        wifiAddressView.setOnDoneAction(this::connectWifi);
        wifiAddressView.setOnEditingChangedListener(editing -> {
            if (editing) {
                showWifiInputGuard();
            } else {
                hideWifiInputGuard();
            }
        });
        inputGuardTop.setOnClickListener(view -> dismissWifiKeyboard());
        inputGuardBottom.setOnClickListener(view -> dismissWifiKeyboard());
        configScrollBaseBottomPadding = configScroll.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(configRoot, (view, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            imeInsetBottom = imeInsets.bottom;
            configScroll.setPadding(configScroll.getPaddingLeft(), configScroll.getPaddingTop(),
                    configScroll.getPaddingRight(), configScrollBaseBottomPadding + imeInsetBottom);
            if (wifiAddressView.hasInputFocus()) {
                configScroll.post(this::keepWifiInputAboveKeyboard);
            }
            return insets;
        });
        ViewCompat.requestApplyInsets(configRoot);
        configRoot.addOnLayoutChangeListener((view, left, top, right, bottom,
                                               oldLeft, oldTop, oldRight, oldBottom) -> {
            if (wifiAddressView.hasInputFocus()) {
                updateWifiInputGuardBounds();
            }
        });
        findViewById(R.id.row_config_protocol).setOnClickListener(view -> showProtocolDialog());
        findViewById(R.id.row_config_inventory_area)
                .setOnClickListener(view -> showInventoryAreaDialog());
        workModeRow.setOnClickListener(view -> showWorkModeDialog());
        findViewById(R.id.row_config_session).setOnClickListener(view -> showSessionDialog());
        blfRow.setOnClickListener(view -> showBlfDialog());
        findViewById(R.id.btn_config_refresh).setOnClickListener(view -> refreshParameters());
        powerValueView.setOnClickListener(view -> {
            if (readerState.getModuleSubtype() == ModuleSubtype.RM610
                    && !Rm610PowerLevels.isCmtVersion(readerState.getModuleSerial())) {
                showRm610PowerDialog();
            }
        });
        // 功率行整行可点击
        View powerRow = findViewById(R.id.row_config_power);
        if (powerRow != null) {
            powerRow.setOnClickListener(view -> {
                if (readerState.getModuleSubtype() == ModuleSubtype.RM610
                        && !Rm610PowerLevels.isCmtVersion(readerState.getModuleSerial())) {
                    showRm610PowerDialog();
                }
            });
        }

        powerSeekBar.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                view.getParent().requestDisallowInterceptTouchEvent(true);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                view.getParent().requestDisallowInterceptTouchEvent(false);
            }
            return false;
        });
        powerSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(@NonNull SeekBar seekBar, int progress, boolean fromUser) {
                powerValueView.setText(getString(R.string.rfid_power_value, progress));
            }

            @Override
            public void onStartTrackingTouch(@NonNull SeekBar seekBar) {
                powerProgressBeforeDrag = seekBar.getProgress();
            }

            @Override
            public void onStopTrackingTouch(@NonNull SeekBar seekBar) {
                int progress = seekBar.getProgress();
                if (progress == powerProgressBeforeDrag) { return; }
                if (!requireReaderOnline()) {
                    restorePowerProgress(powerProgressBeforeDrag);
                    return;
                }
                confirmAndApply(R.string.config_transmit_power,
                        getString(R.string.rfid_power_value, progress),
                        () -> session.setPower(progress * 10),
                        R.string.config_power_set_failed,
                        () -> restorePowerProgress(powerProgressBeforeDrag));
            }
        });
    }

    @Override
    protected void initData() {
        session = Session.getInstance(requireActivity().getApplication());
        session.addObserver(this);
        installSectionFragments();
    }

    @Override
    public void onDestroyView() {
        coordinator.dismissAll();
        if (session != null) { session.removeObserver(this); }
        super.onDestroyView();
    }

    @Override
    public void onReaderStateChanged(State state) {
        readerState = state;
        if (!isViewReady()) { return; }
        boolean connected = state.isConnected();
        ConnectionStatus connectionStatus = state.getConnectionStatus();
        statusView.setText(RfidActivity.readerStatusText(connectionStatus));
        statusView.setBackgroundResource(RfidActivity.readerStatusBackground(connectionStatus));
        statusView.setTextColor(ContextCompat.getColor(requireContext(),
                connectionStatus == ConnectionStatus.CONNECTED
                        || connectionStatus == ConnectionStatus.DISCONNECTED
                        || connectionStatus == ConnectionStatus.FAILED
                        ? R.color.white : R.color.rfid_text));
        deviceInfoButton.setVisibility(connected ? View.VISIBLE : View.GONE);
        if (!connected && state.getDisconnectReason().isUnexpected()) {
            disconnectReasonView.setText(
                    RfidActivity.disconnectReasonText(state.getDisconnectReason()));
            disconnectReasonView.setVisibility(View.VISIBLE);
        } else {
            disconnectReasonView.setVisibility(View.GONE);
        }
        if (state.getTransport() == ConnectionType.BLE) {
            bindingUi = true;
            bleSwitch.setChecked(true);
            wifiSwitch.setChecked(false);
            bindingUi = false;
        } else if (state.getTransport() == ConnectionType.WIFI) {
            bindingUi = true;
            bleSwitch.setChecked(false);
            wifiSwitch.setChecked(true);
            bindingUi = false;
        } else if (state.getTransport() == ConnectionType.SERIAL) {
            bindingUi = true;
            bleSwitch.setChecked(false);
            wifiSwitch.setChecked(false);
            serialSwitch.setChecked(true);
            bindingUi = false;
        }
        ConnectionType selected = state.getTransport() == ConnectionType.NONE
                ? (bleSwitch.isChecked() ? ConnectionType.BLE
                : wifiSwitch.isChecked() ? ConnectionType.WIFI : ConnectionType.SERIAL)
                : state.getTransport();
        bindTransportRows(selected, state.hasTransportLink());
        setHardwareEnabled(connected);
        if (state.getTransport() == ConnectionType.BLE && !state.getAddress().isEmpty()) {
            bleDeviceView.setText(bleDisplayName(state.getDeviceName()));
        }

        coordinator.renderConnection(state, session);
        applyModuleUi(state.getModuleSubtype());
        // 连接弹窗结束后，再启动参数初始化弹窗。
    }

    @Override
    public void onReaderConfigurationChanged(Config value) {
        configuration = value;
        if (!isViewReady()) { return; }
        bindingUi = true;
        ModuleSubtype subtype = readerState.getModuleSubtype();
        boolean rm610Cmt = subtype == ModuleSubtype.RM610
                && Rm610PowerLevels.isCmtVersion(readerState.getModuleSerial());
        if (subtype == ModuleSubtype.RM610 && !rm610Cmt) {
            powerSeekBar.setVisibility(View.GONE);
            powerRangeView.setVisibility(View.GONE);
            powerValueView.setText(Rm610PowerLevels.formatNonCmt(value.powerTenthsDbm));
        } else {
            powerSeekBar.setVisibility(View.VISIBLE);
            powerRangeView.setVisibility(View.VISIBLE);
            powerSeekBar.setProgress(Math.max(0, Math.min(powerSeekBar.getMax(),
                    value.powerTenthsDbm / 10)));
            powerValueView.setText(formatPower(value.powerTenthsDbm));
        }
        blfView.setText(blfLabel(value.blfProfile));
        sessionView.setText(getString(R.string.config_session_value, value.session));
        updateInventoryAreaView(value);
        workModeView.setText(readerState.getModuleSubtype().supportsInventoryModeSwitch()
                ? workModeLabel(value.inventoryMode) : workModeLabel(1));
        bindingUi = false;
    }

    private void bindTransportRows(ConnectionType transport, boolean connected) {
        bleActions.setVisibility(!connected && transport == ConnectionType.BLE ? View.VISIBLE : View.GONE);
        wifiActions.setVisibility(!connected && transport == ConnectionType.WIFI ? View.VISIBLE : View.GONE);
        serialActions.setVisibility(!connected && transport == ConnectionType.SERIAL ? View.VISIBLE : View.GONE);
        disconnectRow.setVisibility(connected ? View.VISIBLE : View.GONE);
        bleSwitch.setEnabled(!connected);
        wifiSwitch.setEnabled(!connected);
        serialSwitch.setEnabled(!connected);
        if (connected) {
            String target = readerState.getTransport() == ConnectionType.BLE
                    ? bleDisplayName(readerState.getDeviceName()) : readerState.getAddress();
            connectedTargetView.setText(target);
        }
    }

    private void disconnectDevice() {
        if (session != null) {
            session.disconnect(DisconnectReason.USER);
        }
    }

    private void showBleDevices() {
        BleDeviceSheet sheet = new BleDeviceSheet();
        sheet.setListener(device -> {
            bleDeviceView.setText(bleDisplayName(device.getName()));
            requestNotificationPermission(() -> session.connectBle(device));
        });
        sheet.show(getParentFragmentManager(), "ble_devices");
    }

    private void showDeviceInfo() {
        if (!readerState.isConnected()) { return; }
        if (getParentFragmentManager().findFragmentByTag(DEVICE_INFO_DIALOG_TAG) == null) {
            new DeviceInfoSheet().show(getParentFragmentManager(), DEVICE_INFO_DIALOG_TAG);
        }
    }

    private String bleDisplayName(String name) {
        return TextUtils.isEmpty(name) ? getString(R.string.config_unnamed_device) : name;
    }

    private void connectWifi() {
        String address = wifiAddressView.getAddress();
        if (!Session.isValidIpv4(address)) {
            wifiAddressView.setError(getString(R.string.config_reader_ip_invalid));
            return;
        }
        wifiAddressView.clearError();
        dismissWifiKeyboard();
        requestNotificationPermission(() -> session.connectWifi(address));
    }

    private void showSerialConfig() {
        new SerialConfigDialog.Builder(requireContext())
                .setListener(new SerialConfigDialog.Builder.OnListener() {
                    @Override
                    public void onConfirm(@NonNull BaseDialog dialog, @NonNull SerialConfig config) {
                        session.connectSerial(config);
                    }

                    @Override
                    public void onInvalid(@NonNull BaseDialog dialog, String message) {
                        toast(message == null ? getString(R.string.error_serial_open_failed) : message);
                    }
                }).show();
    }

    private void requestNotificationPermission(Runnable connectAction) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            connectAction.run();
            return;
        }
        XXPermissions.with(this).permission(PermissionLists.getPostNotificationsPermission())
                .request((grantedList, deniedList) -> {
                    if (!isViewReady()) { return; }
                    if (!deniedList.isEmpty()) {
                        Log.w(TAG, "POST_NOTIFICATIONS denied; foreground notification may be hidden");
                        toast(R.string.reader_notification_permission_denied);
                    }
                    connectAction.run();
                });
    }

    private void dismissWifiKeyboard() {
        View focusedInput = wifiAddressView.getFocusedInput();
        hideKeyboard(focusedInput == null ? wifiAddressView : focusedInput);
        wifiAddressView.clearInputFocus();
        hideWifiInputGuard();
    }

    private void showWifiInputGuard() {
        wifiAddressView.postDelayed(() -> runOnViewThread(() -> {
            Rect inputBounds = new Rect();
            wifiAddressView.getDrawingRect(inputBounds);
            wifiAddressView.requestRectangleOnScreen(inputBounds, false);
            keepWifiInputAboveKeyboard();
        }), 120);
    }

    private void keepWifiInputAboveKeyboard() {
        if (!wifiAddressView.hasInputFocus()) {
            return;
        }
        int[] rootLocation = new int[2];
        int[] rowLocation = new int[2];
        configRoot.getLocationOnScreen(rootLocation);
        wifiActions.getLocationOnScreen(rowLocation);
        int spacing = getResources().getDimensionPixelSize(R.dimen.dp_16);
        int visibleBottom = rootLocation[1] + configRoot.getHeight() - imeInsetBottom - spacing;
        int rowBottom = rowLocation[1] + wifiActions.getHeight();
        if (rowBottom > visibleBottom) {
            configScroll.smoothScrollBy(0, rowBottom - visibleBottom);
            configScroll.post(this::updateWifiInputGuardBounds);
        } else {
            updateWifiInputGuardBounds();
        }
    }

    private void updateWifiInputGuardBounds() {
        int[] rootLocation = new int[2];
        int[] rowLocation = new int[2];
        configRoot.getLocationOnScreen(rootLocation);
        wifiActions.getLocationOnScreen(rowLocation);
        int rowTop = Math.min(configRoot.getHeight(),
                Math.max(0, rowLocation[1] - rootLocation[1]));
        int rowBottom = Math.min(configRoot.getHeight(), rowTop + wifiActions.getHeight());

        FrameLayout.LayoutParams topParams = (FrameLayout.LayoutParams) inputGuardTop.getLayoutParams();
        topParams.height = rowTop;
        inputGuardTop.setLayoutParams(topParams);

        FrameLayout.LayoutParams bottomParams =
                (FrameLayout.LayoutParams) inputGuardBottom.getLayoutParams();
        bottomParams.topMargin = rowBottom;
        bottomParams.height = Math.max(0, configRoot.getHeight() - rowBottom);
        inputGuardBottom.setLayoutParams(bottomParams);
        inputGuardTop.setVisibility(View.VISIBLE);
        inputGuardBottom.setVisibility(View.VISIBLE);
    }

    private void hideWifiInputGuard() {
        inputGuardTop.setVisibility(View.GONE);
        inputGuardBottom.setVisibility(View.GONE);
    }

    private void showProtocolDialog() {
        if (!requireReaderOnline()) { return; }
        List<TagProtocol> protocols = new ArrayList<>(readerState.getModuleSubtype().supportedProtocols());
        String[] labels = protocols.stream().map(TagProtocol::getDisplayName).toArray(String[]::new);
        int selected = Math.max(0, protocols.indexOf(readerState.getProtocol()));
        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_protocol)
                .setList(Arrays.asList(labels))
                .setSelect(selected)
                .setListener((dialog, which, value) -> {
                    if (which == selected) { return; }
                    confirmAndApply(R.string.config_protocol, value,
                            () -> session.setProtocol(protocols.get(which)),
                            R.string.config_protocol_set_failed, () -> {});
                }).show();
    }

    private void refreshParameters() {
        if (!requireReaderOnline()) { return; }
        coordinator.showWait(R.string.config_refreshing);
        session.refreshConfiguration().whenComplete((status, error) ->
                runOnViewThread(() -> {
                    coordinator.dismiss();
                    if (error != null) {
                        Throwable cause = ThrowableUtils.rootCause(error);
                        toast(cause.getMessage() == null
                                ? getString(R.string.config_refresh_params) : cause.getMessage());
                    } else if (status != null && status != 0) {
                        toast(getString(R.string.config_error_code,
                                getString(R.string.config_refresh_params), status));
                    } else {
                        toast(R.string.config_refresh_success);
                    }
                }));
    }

    private void showInventoryAreaDialog() {
        if (!requireReaderOnline()) { return; }
        List<InventoryArea> areas = InventoryArea.forProtocol(readerState.getProtocol());
        // 去掉"盘点"两个字，只保留区域名称
        String[] labels = areas.stream()
                .map(area -> area.getDisplayName().replace("盘点", ""))
                .toArray(String[]::new);
        int currentValue = configuration == null ? 0 : configuration.inventoryArea;
        int selected = Math.max(0, areas.indexOf(InventoryArea.of(readerState.getProtocol(),
                currentValue)));
        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_inventory_area)
                .setList(Arrays.asList(labels))
                .setSelect(selected)
                .setListener((dialog, which, value) -> showInventoryRangeDialog(areas.get(which)))
                .show();
    }

    private void showInventoryRangeDialog(InventoryArea target) {
        int defaultAddress = defaultAddress(target);
        int defaultWordLen = defaultWordLen(target);
        // 去掉 "EPC/" 前缀，只保留后面的部分
        String columnHeader = target.getColumnHeader();
        if (columnHeader.startsWith("EPC/")) {
            columnHeader = columnHeader.substring(4); // 去掉 "EPC/"
        }
        String title = columnHeader + " 设置";

        // 如果是仅EPC，显示简单的确认弹窗
        if (target.isBaseOnly()) {
            new MessageDialog.Builder(requireActivity())
                    .setTitle(title)
                    .setMessage("确认设置盘点区域为 " + columnHeader + "？")
                    .setCancel(R.string.common_cancel)
                    .setConfirm(R.string.common_confirm)
                    .setListener(new MessageDialog.OnListener() {
                        @Override
                        public void onConfirm(@NonNull BaseDialog dialog) {
                            applyInventoryArea(target, 0, 0);
                        }
                    })
                    .show();
            return;
        }

        // 非仅EPC，显示地址和长度输入弹窗
        new InventoryRangeDialog.Builder(requireContext())
                .setTitle(title)
                .setAddress(defaultAddress)
                .setLength(defaultWordLen)
                .setListener(new InventoryRangeDialog.Builder.OnListener() {
                    @Override
                    public void onConfirm(@NonNull BaseDialog dialog, int address, int length) {
                        applyInventoryArea(target, address, length);
                    }

                    @Override
                    public void onInvalid(@NonNull BaseDialog dialog) {
                        toast(getString(R.string.config_inventory_range_invalid,
                                Config.MAX_INVENTORY_WORD_LEN));
                    }
                })
                .show();
    }

    private void applyInventoryArea(InventoryArea target, int address, int length) {
        coordinator.showWait(R.string.config_setting_wait);
        session.setInventoryArea(target.getValue(), address, length)
                .thenApply(status -> {
                    if (status == 0) { session.clearInventory(); }
                    return status;
                })
                .whenComplete((status, error) -> {
                    runOnViewThread(() -> {
                        coordinator.dismiss();
                        if (error != null || status == null || status != 0) {
                            int errorCode = status == null ? -1 : status;
                            Throwable cause = error == null ? null : ThrowableUtils.rootCause(error);
                            if (cause instanceof ReaderException) {
                                errorCode = ((ReaderException) cause).getErrorCode();
                            }
                            new MessageDialog.Builder(requireActivity())
                                    .setTitle(R.string.config_inventory_area_set_failed)
                                    .setMessage(getString(R.string.config_error_code,
                                            getString(R.string.config_inventory_area_set_failed),
                                            errorCode))
                                    .setCancel((CharSequence) null)
                                    .setConfirm(R.string.common_confirm)
                                    .show();
                            return;
                        }
                        toast(getString(R.string.config_setting_success,
                                getString(R.string.config_inventory_area),
                                target.getDisplayName()));
                    });
                });
    }

    private void updateInventoryAreaView(Config value) {
        InventoryArea area = InventoryArea.of(readerState.getProtocol(), value.inventoryArea);
        inventoryAreaView.setText(area.getDisplayName());
    }

    private static int defaultAddress(InventoryArea area) {
        return 0;
    }

    private static int defaultWordLen(InventoryArea area) {
        return area == InventoryArea.C_EPC_RESERVED
                ? 4 : Config.DEFAULT_INVENTORY_WORD_LEN;
    }

    private void installSectionFragments() {
        if (!getChildFragmentManager().isStateSaved()) {
            if (getChildFragmentManager().findFragmentByTag("config_connection") == null) {
                getChildFragmentManager().beginTransaction()
                        .add(ConnectionFragment.newInstance(), "config_connection")
                        .add(PowerConfigFragment.newInstance(), "config_power")
                        .add(ProtocolConfigFragment.newInstance(), "config_protocol")
                        .add(InventoryAreaConfigFragment.newInstance(), "config_inventory_area")
                        .commitNow();
            }
        }
    }

    private void showWorkModeDialog() {
        if (!requireReaderOnline()) { return; }
        // RM610 同属于 R2000 系列，支持切换
        ModuleSubtype subtype = readerState.getModuleSubtype();
        if (!subtype.supportsInventoryModeSwitch()) {
            toast(R.string.config_work_mode_unsupported);
            return;
        }
        String[] labels = getResources().getStringArray(R.array.config_work_mode_labels);
        int selected = configuration == null ? 1 : configuration.inventoryMode;
        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_work_mode)
                .setList(Arrays.asList(labels))
                .setSelect(selected)
                .setListener((dialog, which, value) -> {
                    if (which == selected) { return; }
                    confirmAndApply(R.string.config_work_mode, value, () -> {
                        session.setInventoryMode(which);
                        return CompletableFuture.completedFuture(0);
                    }, R.string.config_query_set_failed, () -> {});
                }).show();
    }

    private void showSessionDialog() {
        if (!requireReaderOnline()) { return; }
        if (!supportsSession(readerState.getProtocol())) {
            toast(R.string.config_session_unsupported);
            return;
        }
        String[] labels = getResources().getStringArray(R.array.config_session_labels);
        int selected = configuration == null ? 0 : configuration.session;
        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_session)
                .setList(Arrays.asList(labels))
                .setSelect(selected)
                .setListener((dialog, which, value) -> {
                    if (which == selected) { return; }
                    confirmAndApply(R.string.config_session, value,
                            () -> session.setSession(which),
                            R.string.config_query_set_failed, () -> {});
                }).show();
    }

    private static boolean supportsSession(TagProtocol protocol) {
        return protocol == TagProtocol.ISO_18000_6C || protocol == TagProtocol.GB_T_29768;
    }

    private void showBlfDialog() {
        if (!requireReaderOnline()) { return; }
        String[] labels = getResources().getStringArray(R.array.config_blf_labels);
        int selected = configuration == null ? 1 : configuration.blfProfile;
        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_blf_rate)
                .setList(Arrays.asList(labels))
                .setSelect(selected)
                .setListener((dialog, which, value) -> {
                    if (which == selected) { return; }
                    confirmAndApply(R.string.config_blf_rate, value,
                            () -> session.setBlf(which), R.string.config_blf_set_failed, () -> {});
                }).show();
    }


    private void showRm610PowerDialog() {
        if (!requireReaderOnline()) { return; }
        String[] values = Rm610PowerLevels.nonCmtLabels();
        int selected = configuration == null ? -1 : configuration.powerTenthsDbm;

        new SelectDialog.Builder(requireContext())
                .setTitle(R.string.config_transmit_power)
                .setList(Arrays.asList(values))
                .setSelect(selected)
                .setListener((dialog, which, value) -> {
                    if (which == selected) { return; }
                    confirmAndApply(R.string.config_transmit_power, value,
                            () -> session.setPower(which), R.string.config_power_set_failed,
                            () -> {});
                }).show();
    }


    // ========== Module-aware UI ==========

    /** Keeps module-specific controls consistent after connection and subtype changes. */
    private void applyModuleUi(ModuleSubtype subtype) {
        boolean isRm8011 = subtype.isQilian();
        boolean isRm610Discrete = subtype == ModuleSubtype.RM610
                && !Rm610PowerLevels.isCmtVersion(readerState.getModuleSerial());
        boolean connected = readerState.isConnected();
        int maxDbm = subtype.isQilian() || subtype == ModuleSubtype.RM610 ? 20 : 30;
        powerSeekBar.setMax(maxDbm);
        powerSeekBar.setVisibility(isRm610Discrete ? View.GONE : View.VISIBLE);
        powerRangeView.setVisibility(isRm610Discrete ? View.GONE : View.VISIBLE);
        powerMaxView.setText(maxDbm == 20
                ? R.string.config_power_max_rm610 : R.string.config_power_max);
        powerValueView.setClickable(isRm610Discrete && connected);
        blfRow.setVisibility(isRm8011 ? View.GONE : View.VISIBLE);
        // RM610 同属于 R2000 系列，支持工作模式切换
        boolean supportsModeSwitch = subtype.supportsInventoryModeSwitch()
                || subtype == ModuleSubtype.RM610;
        workModeRow.setEnabled(supportsModeSwitch && connected);
        if (!supportsModeSwitch) {
            workModeView.setText(workModeLabel(1));
        }
        protocolView.setText(readerState.getProtocol().getDisplayName());
        boolean sessionEnabled = supportsSession(readerState.getProtocol()) && connected;
        View sessionRow = findViewById(R.id.row_config_session);
        sessionRow.setEnabled(sessionEnabled);
        sessionRow.setAlpha(sessionEnabled ? 1f : 0.45f);
        Log.d(TAG, "applyModuleUi subtype=" + subtype + " isRm8011=" + isRm8011
                + " connected=" + connected);
    }

    private void setHardwareEnabled(boolean enabled) {
        ViewUtils.setEnabledRecursively(hardwareSection, enabled);
        protocolSection.setEnabled(enabled);
        ViewUtils.setEnabledRecursively(findViewById(R.id.row_config_protocol), enabled);
        ViewUtils.setEnabledRecursively(findViewById(R.id.row_config_session), enabled);
        ViewUtils.setEnabledRecursively(rateSection, enabled);
        float alpha = enabled ? 1f : 0.45f;
        hardwareSection.setAlpha(alpha);
        protocolSection.setAlpha(alpha);
        rateSection.setAlpha(alpha);
    }

    private void restorePowerProgress(int progress) {
        int restored = Math.max(0, Math.min(powerSeekBar.getMax(), progress));
        bindingUi = true;
        powerSeekBar.setProgress(restored);
        powerValueView.setText(getString(R.string.rfid_power_value, restored));
        bindingUi = false;
    }

    // ========== Setting confirmation flow ==========

    private void confirmAndApply(@StringRes int settingName, CharSequence newValueLabel,
            Supplier<CompletableFuture<Integer>> action, @StringRes int failureMessage,
            Runnable rollback) {
        coordinator.confirmAndApply(settingName, newValueLabel, action, failureMessage,
                rollback);
    }

    private String blfLabel(int profile) {
        return switch (profile) {
            case 0 -> getString(R.string.config_blf_fm0_40);
            case 1 -> getString(R.string.config_blf_m2_250);
            case 2 -> getString(R.string.config_blf_m2_300);
            case 3 -> getString(R.string.config_blf_fm0_400);
            default -> getString(R.string.config_unknown_value, profile);
        };
    }

    private String workModeLabel(int mode) {
        return switch (mode) {
            case 0 -> getString(R.string.config_work_mode_single);
            case 1 -> getString(R.string.config_work_mode_module);
            case 2 -> getString(R.string.config_work_mode_user);
            default -> getString(R.string.config_unknown_value, mode);
        };
    }

    private String formatPower(int tenthsDbm) {
        return tenthsDbm % 10 == 0 ? getString(R.string.rfid_power_value, tenthsDbm / 10)
                : getString(R.string.config_power_decimal, tenthsDbm / 10,
                Math.abs(tenthsDbm % 10));
    }
}
