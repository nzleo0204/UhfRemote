package com.leo.uhf.rfid.config;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;

import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.hjq.base.BaseDialog;
import com.leo.uhf.R;
import com.leo.uhf.core.util.ThrowableUtils;
import com.leo.uhf.core.widget.MessageDialog;
import com.leo.uhf.core.widget.WaitDialog;
import com.leo.uhf.rfid.connection.ConnectionDialog;
import com.leo.uhf.rfid.core.Session;
import com.leo.uhf.rfid.model.ConnectionPhase;
import com.leo.uhf.rfid.model.ReaderException;
import com.leo.uhf.rfid.model.State;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Coordinates connection progress and the common reader-setting confirmation flow.
 *
 * <p>Keeping these dialogs in one object lets the configuration sections remain focused on
 * rendering their own controls.</p>
 */
public final class ConfigCoordinator {
    private static final String CONNECTION_TAG = "reader_connection";

    private final Fragment fragment;
    private final Consumer<Runnable> uiDispatcher;
    private final Consumer<CharSequence> toast;
    private WaitDialog.Builder waitDialog;
    private WaitDialog.Builder parameterUpdateDialog;

    public ConfigCoordinator(Fragment fragment, Consumer<Runnable> uiDispatcher,
            Consumer<CharSequence> toast) {
        this.fragment = fragment;
        this.uiDispatcher = uiDispatcher;
        this.toast = toast;
    }

    public void renderConnection(State state, Session session) {
        if (isConnecting(state.getPhase())) {
            showOrUpdateConnection(state, session);
        } else if (state.isInitializing()
                && state.getPhase() == ConnectionPhase.UPDATING_PARAMETERS) {
            dismissConnection();
            showOrUpdateParameterUpdate(state);
        } else if (state.getPhase() == ConnectionPhase.FAILED
                && !session.isConnectionFailureAcknowledged(state)) {
            dismissParameterUpdate();
            showOrUpdateConnection(state, session);
        } else {
            dismissConnection();
            dismissParameterUpdate();
        }
    }

    public void confirmAndApply(@StringRes int settingName, CharSequence newValueLabel,
            Supplier<CompletableFuture<Integer>> action, @StringRes int failureMessage,
            Runnable rollback) {
        boolean power = settingName == R.string.config_transmit_power;
        String settingText = fragment.getString(settingName);
        String template = power
                ? fragment.getString(R.string.config_power_confirm_message, "%s")
                : fragment.getString(R.string.config_setting_confirm_message, settingText, "%s");
        SpannableString message = new SpannableString(template.replace("%s", newValueLabel));
        int start = message.toString().indexOf(newValueLabel.toString());
        if (start >= 0) {
            message.setSpan(new ForegroundColorSpan(ContextCompat.getColor(
                            fragment.requireContext(), R.color.rfid_danger)),
                    start, start + newValueLabel.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        new MessageDialog.Builder(fragment.requireActivity())
                .setTitle(power ? R.string.config_power_confirm_title : settingName)
                .setMessage(message)
                .setCancel(R.string.common_cancel)
                .setConfirm(R.string.common_confirm)
                .setListener(new MessageDialog.OnListener() {
                    @Override
                    public void onConfirm(BaseDialog dialog) {
                        showWait(power ? R.string.config_power_set_wait
                                : R.string.config_setting_wait);
                        action.get().whenComplete((status, error) -> uiDispatcher.accept(() -> {
                            dismiss();
                            if (error != null || status == null || status != 0) {
                                rollback.run();
                                int code = status == null ? -1 : status;
                                if (error != null
                                        && ThrowableUtils.rootCause(error) instanceof ReaderException reader) {
                                    code = reader.getErrorCode();
                                }
                                new MessageDialog.Builder(fragment.requireActivity())
                                        .setTitle(failureMessage)
                                        .setMessage(fragment.getString(R.string.config_error_code,
                                                fragment.getString(failureMessage), code))
                                        .setCancel((CharSequence) null)
                                        .setConfirm(R.string.common_confirm)
                                        .show();
                                return;
                            }
                            toast.accept(power
                                    ? fragment.getString(R.string.config_power_set_success,
                                            newValueLabel)
                                    : fragment.getString(R.string.config_setting_success,
                                            fragment.getString(settingName), newValueLabel));
                        }));
                    }

                    @Override
                    public void onCancel(BaseDialog dialog) {
                        rollback.run();
                    }
                })
                .show();
    }

    public void showWait(@StringRes int message) {
        dismiss();
        waitDialog = new WaitDialog.Builder(fragment.requireActivity()).setMessage(message);
        waitDialog.show();
    }

    public void dismiss() {
        if (waitDialog != null && waitDialog.isShowing()) {
            waitDialog.dismiss();
        }
        waitDialog = null;
    }

    public void dismissAll() {
        dismiss();
        dismissParameterUpdate();
        dismissConnection();
        dismissFragmentDialog("reader_device_info");
        dismissFragmentDialog("ble_devices");
    }

    private void showOrUpdateParameterUpdate(State state) {
        if (parameterUpdateDialog == null || !parameterUpdateDialog.isShowing()) {
            parameterUpdateDialog = new WaitDialog.Builder(fragment.requireActivity())
                    .setMessage(state.getMessage());
            parameterUpdateDialog.show();
        } else {
            parameterUpdateDialog.setMessage(state.getMessage());
        }
    }

    private void dismissParameterUpdate() {
        if (parameterUpdateDialog != null && parameterUpdateDialog.isShowing()) {
            parameterUpdateDialog.dismiss();
        }
        parameterUpdateDialog = null;
    }

    private void showOrUpdateConnection(State state, Session session) {
        ConnectionDialog dialog = (ConnectionDialog) fragment.getParentFragmentManager()
                .findFragmentByTag(CONNECTION_TAG);
        if (dialog == null) {
            dialog = new ConnectionDialog();
            dialog.show(fragment.getParentFragmentManager(), CONNECTION_TAG);
        }
        dialog.setOnFailureDismissed(() -> session.acknowledgeConnectionFailure(state));
        dialog.update(state.getPhase(), state.getMessage(), state.getConnectionFailure());
    }

    private void dismissConnection() {
        Fragment existing = fragment.getParentFragmentManager().findFragmentByTag(CONNECTION_TAG);
        if (existing instanceof ConnectionDialog dialog) {
            dialog.dismissAllowingStateLoss();
        }
    }

    private void dismissFragmentDialog(String tag) {
        Fragment existing = fragment.getParentFragmentManager().findFragmentByTag(tag);
        if (existing instanceof DialogFragment dialog) {
            dialog.dismissAllowingStateLoss();
        }
    }

    private static boolean isConnecting(ConnectionPhase phase) {
        return phase == ConnectionPhase.CONNECTING
                || phase == ConnectionPhase.DISCOVERING_SERVICES
                || phase == ConnectionPhase.ENABLING_NOTIFICATIONS
                || phase == ConnectionPhase.CONNECTING_DATA_CHANNEL
                || phase == ConnectionPhase.VERIFYING_MODULE;
    }
}
