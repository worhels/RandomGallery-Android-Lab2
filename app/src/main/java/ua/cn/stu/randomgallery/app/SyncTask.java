package ua.cn.stu.randomgallery.app;

import android.util.Log;

import androidx.annotation.NonNull;

import ua.cn.stu.randomgallery.RandomGalleryClient;

public final class SyncTask implements ProgressTask<Boolean> {
    private static final String TAG = "GalleryTasks";
    private final RandomGalleryClient client;

    public SyncTask(@NonNull RandomGalleryClient client) {
        this.client = client;
    }

    @Override
    public Boolean run(java.util.function.IntConsumer progress) throws Exception {
        Log.d(TAG, "SyncTask started on " + Thread.currentThread().getName());
        return client.syncGallery(value -> {
            Log.d(TAG, "SyncTask progress=" + value + "% on " + Thread.currentThread().getName());
            progress.accept(value);
        });
    }
}
