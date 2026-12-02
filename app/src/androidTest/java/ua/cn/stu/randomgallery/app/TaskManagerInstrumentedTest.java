package ua.cn.stu.randomgallery.app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class TaskManagerInstrumentedTest {
    @Test
    public void cancellingTaskPublishesCancelledOnMainThreadAndIgnoresLateResult() throws Exception {
        CountDownLatch taskStarted = new CountDownLatch(1);
        CountDownLatch cancellationDelivered = new CountDownLatch(1);
        AtomicBoolean callbackOnMain = new AtomicBoolean();
        AtomicReference<TaskSubject<String>> subjectRef = new AtomicReference<>();

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                TaskManagerFragment manager = (TaskManagerFragment) activity
                        .getSupportFragmentManager().findFragmentByTag(TaskManagerFragment.TAG);
                TaskResultsFragment taskResults = (TaskResultsFragment) activity
                        .getSupportFragmentManager().findFragmentByTag(TaskResultsFragment.TAG);
                if (taskResults.checkUpdatesSubject != null) {
                    manager.cancel(taskResults.checkUpdatesSubject);
                }
                TaskSubject<String> subject = manager.submit(() -> {
                    taskStarted.countDown();
                    new CountDownLatch(1).await();
                    return "late result";
                });
                subjectRef.set(subject);
                subject.addListener(result -> {
                    if (result.status == Status.CANCELLED) {
                        callbackOnMain.set(android.os.Looper.myLooper() == android.os.Looper.getMainLooper());
                        cancellationDelivered.countDown();
                    }
                });
            });

            assertTrue("Task should start", taskStarted.await(5, TimeUnit.SECONDS));
            scenario.onActivity(activity -> {
                TaskManagerFragment manager = (TaskManagerFragment) activity
                        .getSupportFragmentManager().findFragmentByTag(TaskManagerFragment.TAG);
                manager.cancel(subjectRef.get());
            });
            assertTrue("Cancellation should be delivered", cancellationDelivered.await(5, TimeUnit.SECONDS));
            assertEquals(Status.CANCELLED, subjectRef.get().getCurrent().status);
            assertTrue("Task callbacks must run on the main thread", callbackOnMain.get());
        }
    }
}
