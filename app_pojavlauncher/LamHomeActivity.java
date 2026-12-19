package net.kdt.pojavlaunch;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.lifecycle.ContextExecutor;

public class LamHomeActivity extends BaseActivity {

    private TextView mStatus;
    private TextView mTasks;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private final Runnable mPoll = new Runnable() {
        @Override
        public void run() {
            mTasks.setText(ProgressLayout.hasProcesses()
                    ? "Идёт загрузка или установка..."
                    : "Фоновых задач нет");
            mHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(Color.parseColor("#0E1116"));

        TextView title = new TextView(this);
        title.setText("LamLauncher");
        title.setTextSize(28);
        title.setTextColor(Color.parseColor("#62D26F"));
        title.setGravity(Gravity.CENTER);

        mStatus = new TextView(this);
        mStatus.setText("Готов к тесту запуска");
        mStatus.setTextColor(Color.parseColor("#F5F7FA"));
        mStatus.setGravity(Gravity.CENTER);
        mStatus.setPadding(0, pad, 0, 0);

        mTasks = new TextView(this);
        mTasks.setTextColor(Color.parseColor("#9AA6B2"));
        mTasks.setGravity(Gravity.CENTER);
        mTasks.setPadding(0, pad / 2, 0, pad);

        Button play = new Button(this);
        play.setText("Играть");
        play.setOnClickListener(v -> {
            String error = LamBridge.launchSelected(this);
            mStatus.setText(error == null ? "Запуск начат..." : error);
        });

        Button open = new Button(this);
        open.setText("Открыть Amethyst (аккаунты и профили)");
        open.setOnClickListener(v ->
                startActivity(new Intent(this, LauncherActivity.class)));

        root.addView(title);
        root.addView(mStatus);
        root.addView(mTasks);
        root.addView(play);
        root.addView(open);
        setContentView(root);

        LamBridge.init();
    }

    @Override
    protected void onResume() {
        super.onResume();
        ContextExecutor.setActivity(this);
        mHandler.post(mPoll);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ContextExecutor.clearActivity();
        mHandler.removeCallbacks(mPoll);
    }
}
