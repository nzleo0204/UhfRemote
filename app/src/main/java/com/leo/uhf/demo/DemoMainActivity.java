package com.leo.uhf.demo;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import com.gyf.immersionbar.ImmersionBar;
import com.hjq.base.BasePagerAdapter;
import com.hjq.core.tools.DoubleClickHelper;
import com.leo.uhf.R;
import com.leo.uhf.core.adapter.NavigationAdapter;
import com.leo.uhf.core.base.BaseFragment;
import com.leo.uhf.core.base.BaseActivity;
import com.leo.uhf.demo.auth.MineFragment;
import com.leo.uhf.demo.stock.StockListFragment;

/** 业务示例入口。客户集成 RFID 能力时可直接删除整个 demo 包。 */
public final class DemoMainActivity extends BaseActivity
        implements NavigationAdapter.OnNavigationListener {
    private static final String INDEX_KEY = "demoFragmentIndex";

    private ViewPager viewPager;
    private RecyclerView navigationView;
    private NavigationAdapter navigationAdapter;
    private BasePagerAdapter<BaseFragment<?>> pagerAdapter;

    public static void start(@NonNull Context context) {
        Intent intent = new Intent(context, DemoMainActivity.class);
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.main_activity;
    }

    @Override
    protected void initView() {
        viewPager = findViewById(R.id.vp_home_pager);
        navigationView = findViewById(R.id.rv_home_navigation);
        navigationAdapter = new NavigationAdapter(this);
        navigationAdapter.addItem(new NavigationAdapter.NavigationItem(
                getString(R.string.home_nav_stock),
                ContextCompat.getDrawable(this, R.drawable.rfid_nav_shipment_ic)));
        navigationAdapter.addItem(new NavigationAdapter.NavigationItem(
                getString(R.string.home_nav_mine),
                ContextCompat.getDrawable(this, R.drawable.rfid_nav_mine_ic)));
        navigationAdapter.setOnNavigationListener(this);
        navigationView.setAdapter(navigationAdapter);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!DoubleClickHelper.isOnDoubleClick()) {
                    toast(R.string.home_exit_hint);
                    return;
                }
                moveTaskToBack(false);
            }
        });
    }

    @Override
    protected void initData() {
        pagerAdapter = new BasePagerAdapter<>(this);
        pagerAdapter.addFragment(StockListFragment.newInstance());
        pagerAdapter.addFragment(MineFragment.newInstance());
        viewPager.setAdapter(pagerAdapter);
        viewPager.setCurrentItem(getIntent().getIntExtra(INDEX_KEY, 0));
    }

    @Nullable
    @Override
    public View getImmersionTopView() {
        return findViewById(R.id.fl_home_root);
    }

    @Nullable
    @Override
    public View getImmersionBottomView() {
        return getResources().getBoolean(R.bool.home_navigation_rail) ? null : navigationView;
    }

    @Override
    protected boolean isStatusBarDarkFont() {
        return isRfidLightTheme();
    }

    @Override
    public boolean onNavigationItemSelected(int position) {
        if (position < 0 || position >= pagerAdapter.getCount()) {
            return false;
        }
        viewPager.setCurrentItem(position);
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        viewPager.setAdapter(null);
        navigationView.setAdapter(null);
        navigationAdapter.setOnNavigationListener(null);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(INDEX_KEY, viewPager.getCurrentItem());
        super.onSaveInstanceState(outState);
    }

}
