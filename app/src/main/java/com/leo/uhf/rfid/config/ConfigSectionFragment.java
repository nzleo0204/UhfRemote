package com.leo.uhf.rfid.config;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.os.Bundle;
import android.view.View;

import com.leo.uhf.rfid.common.RfidFragment;

/**
 * Lifecycle boundary for one configuration concern.
 *
 * <p>The existing XML remains the compatibility surface for now. These child fragments make
 * the concerns independently replaceable without changing the reader session contract.</p>
 */
abstract class ConfigSectionFragment extends RfidFragment {
    @Override
    protected int getLayoutId() {
        return 0;
    }

    @Override
    protected void initView() {
        // The host owns the existing configuration layout during the migration.
    }

    @Override
    protected void initData() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
            @Nullable android.view.ViewGroup container, @Nullable Bundle savedInstanceState) {
        return null;
    }
}
