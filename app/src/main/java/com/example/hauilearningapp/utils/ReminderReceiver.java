package com.example.hauilearningapp.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.hauilearningapp.NhacNhoActivity;
import com.example.hauilearningapp.dao.ReminderDao;
import com.example.hauilearningapp.model.Reminder;

// Được hệ thống gọi khi đến giờ nhắc: hiện thông báo và đặt lịch lần sau
public class ReminderReceiver extends BroadcastReceiver {

    // Mã kênh thông báo (bắt buộc từ Android 8)
    private static final String CHANNEL_ID = "reminder_channel";

    // Xử lý khi báo thức kích hoạt
    @Override
    public void onReceive(Context context, Intent intent) {

        // Đọc dữ liệu mới nhất từ CSDL theo mã được gửi kèm
        int maNhacNho = intent.getIntExtra("maNhacNho", -1);

        Reminder reminder = new ReminderDao(context).layTheoMa(maNhacNho);

        // Đã bị xóa hoặc đã hoàn thành thì không nhắc
        if (reminder == null || reminder.getTrangThai() == 1) {
            return;
        }

        String tieuDe = reminder.getTieuDe();
        String noiDung = reminder.getNoiDung();

        if (noiDung == null || noiDung.isEmpty()) {
            noiDung = "Đã đến thời gian nhắc nhở của bạn.";
        }

        taoKenhThongBao(context);

        // Chạm vào thông báo sẽ mở màn hình chính
        PendingIntent moUngDung = PendingIntent.getActivity(
                context,
                maNhacNho,
                new Intent(context, NhacNhoActivity.class)
                        .putExtra("maNguoiDung", reminder.getMaNguoiDung())
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Tạo nội dung thông báo
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(tieuDe)
                        .setContentText(noiDung)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(moUngDung)
                        .setAutoCancel(true);

        NotificationManagerCompat notificationManager =
                NotificationManagerCompat.from(context);

        // Mã nhắc nhở cũng là mã thông báo
        try {
            notificationManager.notify(maNhacNho, builder.build());
        } catch (SecurityException e) {
            // Thiết bị chưa cấp quyền thông báo.
        }

        // Lặp hằng ngày: đặt lịch cho lần kế tiếp
        if ("Hằng ngày".equals(reminder.getKieuLap())) {
            ReminderScheduler.datLich(context, reminder);
        }
    }

    // Tạo kênh thông báo; gọi nhiều lần cũng không sao
    private void taoKenhThongBao(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Nhắc nhở học tập",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Thông báo lịch học và công việc");

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}