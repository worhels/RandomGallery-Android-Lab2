package ua.cn.stu.randomgallery.app;

import androidx.annotation.NonNull;

import ua.cn.stu.randomgallery.RandomGalleryClient;

public final class RandomGalleryTasks {
    private final RandomGalleryClient client;

    public RandomGalleryTasks(@NonNull RandomGalleryClient client) {
        this.client = client;
    }

    public CheckUpdatesTask createCheckUpdatesTask() {
        return new CheckUpdatesTask(client);
    }

    public SyncTask createSyncTask() {
        return new SyncTask(client);
    }
}
