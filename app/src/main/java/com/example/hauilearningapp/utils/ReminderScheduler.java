package com.example.hauilearningapp.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.hauilearningapp.model.Reminder;

import java.util.Calendar;

// Đặt và hủy báo thức hệ thống (AlarmManager) cho nhắc nhở
public class ReminderScheduler {

    // Thời điểm sẽ nhắc tiếp theo. CSDL giữ nguyên giờ gốc,
    // với nhắc hằng ngày thì cộng từng ngày cho đến khi ở tương lai
    public static long thoiGianKeTiep(Reminder reminder) {

        long thoiGian = reminder.getThoiGian();

        if (!"Hằng ngày".equals(reminder.getKieuLap())) {
            return thoiGian;
        }

        Calendar lich = Calendar.getInstance();
        lich.setTimeInMillis(thoiGian);

        while (lich.getTimeInMillis() <= System.currentTimeMillis()) {
            lich.add(Calendar.DAY_OF_MONTH, 1);
        }

        return lich.getTimeInMillis();
    }

    // Đặt lịch thông báo. Nhắc nhở đã hoàn thành thì hủy lịch
    public static void datLich(Context context, Reminder reminder) {

        if (reminder.getTrangThai() == 1) {
            huyLich(context, reminder.getMaNhacNho());
            return;
        }

        Intent intent = new Intent(context, ReminderReceiver.class);

        intent.putExtra("maNhacNho", reminder.getMaNhacNho());

        // Dùng mã nhắc nhở làm requestCode nên mỗi nhắc nhở có một lịch riêng
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                reminder.getMaNhacNho(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) {
            return;
        }

        long thoiGian = thoiGianKeTiep(reminder);

        // Nhắc một lần đã quá giờ thì không đặt lịch
        if (thoiGian <= System.currentTimeMillis()) {
            return;
        }

        // Từ Android 12, báo thức chính xác cần được người dùng cho phép
        boolean chinhXac = Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                || alarmManager.canScheduleExactAlarms();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (chinhXac) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, thoiGian, pendingIntent);
            } else {
                // Chưa có quyền: vẫn nhắc nhưng có thể trễ
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, thoiGian, pendingIntent);
            }
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, thoiGian, pendingIntent);
        }
    }

    // Hủy lịch: tạo lại PendingIntent cùng requestCode và Intent rồi cancel
    public static void huyLich(Context context, int maNhacNho) {

        Intent intent = new Intent(context, ReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                maNhacNho,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }

        pendingIntent.cancel();
    }
}