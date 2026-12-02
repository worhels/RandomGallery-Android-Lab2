package ua.cn.stu.randomgallery.app;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.concurrent.Callable;

import ua.cn.stu.randomgallery.RandomGalleryClient;

public final class CheckUpdatesTask implements Callable<Boolean> {
    private static final String TAG = "GalleryTasks";
    private final RandomGalleryClient client;

    public CheckUpdatesTask(@NonNull RandomGalleryClient client) {
        this.client = client;
    }

    @Override
    public Boolean call() throws Exception {
        Log.d(TAG, "CheckUpdatesTask started on " + Thread.currentThread().getName());
        boolean available = client.hasUpdates();
        Log.d(TAG, "CheckUpdatesTask completed; updatesAvailable=" + available);
        return available;
    }
}
