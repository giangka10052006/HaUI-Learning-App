package com.example.hauilearningapp.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.hauilearningapp.dao.ReminderDao;
import com.example.hauilearningapp.model.Reminder;

// Đặt lại toàn bộ lịch sau khi khởi động lại máy, cập nhật ứng dụng,
// đổi giờ / múi giờ hoặc vừa được cấp quyền báo thức chính xác
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        for (Reminder reminder : new ReminderDao(context).layTatCaMoiNguoi()) {
            ReminderScheduler.datLich(context, reminder);
        }
    }
}
