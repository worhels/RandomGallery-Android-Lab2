package ua.cn.stu.randomgallery.app;

import androidx.annotation.Nullable;

public final class Result<T> {
    public final Status status;
    @Nullable public final T value;
    @Nullable public final Throwable error;
    public final int progress;

    private Result(Status status, @Nullable T value, @Nullable Throwable error, int progress) {
        this.status = status;
        this.value = value;
        this.error = error;
        this.progress = Math.max(0, Math.min(100, progress));
    }

    static <T> Result<T> running(int progress) {
        return new Result<>(Status.RUNNING, null, null, progress);
    }

    static <T> Result<T> success(T value) {
        return new Result<>(Status.SUCCESS, value, null, 100);
    }

    static <T> Result<T> error(Throwable error) {
        return new Result<>(Status.ERROR, null, error, 0);
    }

    static <T> Result<T> cancelled() {
        return new Result<>(Status.CANCELLED, null, null, 0);
    }
}
