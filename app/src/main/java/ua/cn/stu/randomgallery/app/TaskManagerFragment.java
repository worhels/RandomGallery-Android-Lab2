package ua.cn.stu.randomgallery.app;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

/** Retained owner for the single worker queue and all in-flight gallery tasks. */
public final class TaskManagerFragment extends Fragment {
    public static final String TAG = "gallery-task-manager";
    private static final String LOG_TAG = "GalleryTasks";
    private static final AtomicInteger THREAD_NUMBER = new AtomicInteger();

    private final Map<TaskSubject<?>, Future<?>> futures =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private ExecutorService executor;
    private boolean closed;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);
        executor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override public Thread newThread(@NonNull Runnable runnable) {
                Thread thread = new Thread(runnable,
                        "random-gallery-task-" + THREAD_NUMBER.incrementAndGet());
                Log.d(LOG_TAG, "ExecutorService created; worker=" + thread.getName());
                return thread;
            }
        });
    }

    public <T> TaskSubject<T> submit(@NonNull Callable<T> task) {
        return submitInternal(progress -> task.call(), false);
    }

    public <T> TaskSubject<T> submitWithProgress(@NonNull ProgressTask<T> task) {
        return submitInternal(task, true);
    }

    public <T> void postProgress(@NonNull TaskSubject<T> subject, int progress) {
        subject.updateProgress(progress);
    }

    public void cancel(@NonNull TaskSubject<?> subject) {
        Future<?> future = futures.remove(subject);
        if (future != null) {
            Log.d(LOG_TAG, "Cancelling task Future");
            future.cancel(true);
        }
        finishCancelled(subject);
    }

    @Override
    public void onDestroy() {
        closed = true;
        synchronized (futures) {
            for (Map.Entry<TaskSubject<?>, Future<?>> entry : futures.entrySet()) {
                entry.getValue().cancel(true);
                finishCancelled(entry.getKey());
            }
            futures.clear();
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
            Log.d(LOG_TAG, "ExecutorService shut down with final owner destruction");
        }
        super.onDestroy();
    }

    private <T> TaskSubject<T> submitInternal(ProgressTask<T> task, boolean reportsProgress) {
        if (closed || executor == null) throw new IllegalStateException("Task manager is closed");
        TaskSubject<T> subject = new TaskSubject<>();
        FutureTask<Void> future = new FutureTask<>(() -> {
            Log.d(LOG_TAG, "Task started on " + Thread.currentThread().getName());
            try {
                T value = task.run(progress -> {
                    if (reportsProgress) postProgress(subject, progress);
                });
                Log.d(LOG_TAG, "Task completed successfully on " + Thread.currentThread().getName());
                subject.finish(Result.success(value));
            } catch (InterruptedException | CancellationException exception) {
                Thread.currentThread().interrupt();
                finishCancelled(subject);
            } catch (Exception exception) {
                Log.e(LOG_TAG, "Task failed on " + Thread.currentThread().getName(), exception);
                subject.finish(Result.error(exception));
            } finally {
                futures.remove(subject);
            }
            return null;
        });
        futures.put(subject, future);
        executor.execute(future);
        return subject;
    }

    private static void finishCancelled(TaskSubject<?> subject) {
        subject.finish(Result.cancelled());
    }
}
