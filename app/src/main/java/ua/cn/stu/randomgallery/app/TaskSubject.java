package ua.cn.stu.randomgallery.app;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/** Keeps a task's latest state so a recreated Activity can reattach without restarting it. */
public final class TaskSubject<T> {
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<TaskListener<T>> listeners = new ArrayList<>();
    private Result<T> current = Result.running(0);
    private boolean terminal;

    public void addListener(@NonNull TaskListener<T> listener) {
        runOnMain(() -> {
            listeners.remove(listener);
            listeners.add(listener);
            listener.onTaskResult(current);
        });
    }

    public void removeListener(@NonNull TaskListener<T> listener) {
        runOnMain(() -> listeners.remove(listener));
    }

    public Result<T> getCurrent() {
        return current;
    }

    void updateProgress(int progress) {
        runOnMain(() -> {
            if (terminal) return;
            current = Result.running(progress);
            notifyListeners();
        });
    }

    void finish(Result<T> result) {
        runOnMain(() -> {
            if (terminal) return;
            terminal = true;
            current = result;
            notifyListeners();
        });
    }

    private void notifyListeners() {
        for (TaskListener<T> listener : new ArrayList<>(listeners)) {
            listener.onTaskResult(current);
        }
    }

    private void runOnMain(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) action.run();
        else mainHandler.post(action);
    }
}
