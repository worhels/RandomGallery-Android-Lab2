package ua.cn.stu.randomgallery.app;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import ua.cn.stu.randomgallery.RandomGalleryClient;

public final class MainActivity extends AppCompatActivity implements GalleryNavigation {
    private static final String TAG = "GalleryTasks";

    private TaskManagerFragment taskManager;
    private TaskResultsFragment taskResults;
    private TaskListener<Boolean> checkListener;
    private TaskListener<Boolean> syncListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        View root = findViewById(R.id.main_root);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets safe = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        FragmentManager fragmentManager = getSupportFragmentManager();
        if (savedInstanceState == null) {
            taskManager = new TaskManagerFragment();
            taskResults = new TaskResultsFragment();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, new GalleryFragment())
                    .add(taskManager, TaskManagerFragment.TAG)
                    .add(taskResults, TaskResultsFragment.TAG)
                    .commitNow();
            startUpdateCheck();
        } else {
            taskManager = (TaskManagerFragment) fragmentManager
                    .findFragmentByTag(TaskManagerFragment.TAG);
            taskResults = (TaskResultsFragment) fragmentManager
                    .findFragmentByTag(TaskResultsFragment.TAG);
            if (taskManager == null || taskResults == null) {
                throw new IllegalStateException("Retained task fragments were not restored");
            }
        }
        if (taskResults.checkUpdatesSubject == null) startUpdateCheck();
    }

    @Override
    protected void onStart() {
        super.onStart();
        subscribeToTasks();
    }

    @Override
    protected void onStop() {
        unsubscribeFromTasks();
        super.onStop();
    }

    @Override
    public void openDetails(View source, String localPhotoId) {
        DetailsFragment details = DetailsFragment.newInstance(localPhotoId);
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, details)
                .addToBackStack("photo-details")
                .commit();
    }

    @Override
    public void back() {
        if (!getSupportFragmentManager().popBackStackImmediate()) finish();
    }

    @Override
    public void startSync() {
        if (taskResults.syncSubject != null
                && taskResults.syncSubject.getCurrent().status == Status.RUNNING) return;
        RandomGalleryClient client = ((GalleryApplication) getApplication()).getGalleryClient();
        taskResults.syncSubject = taskManager.submitWithProgress(
                new RandomGalleryTasks(client).createSyncTask());
        Log.d(TAG, "Sync task submitted from user action");
        syncListener = this::onSyncTaskResult;
        taskResults.syncSubject.addListener(syncListener);
    }

    @Override
    public void cancelSync() {
        if (taskResults.syncSubject == null
                || taskResults.syncSubject.getCurrent().status != Status.RUNNING) return;
        taskManager.cancel(taskResults.syncSubject);
        ((GalleryApplication) getApplication()).getSyncState().setCancelled();
    }

    private void startUpdateCheck() {
        if (taskResults.checkUpdatesSubject != null
                && taskResults.checkUpdatesSubject.getCurrent().status == Status.RUNNING) return;
        RandomGalleryClient client = ((GalleryApplication) getApplication()).getGalleryClient();
        taskResults.checkUpdatesSubject = taskManager.submit(
                new RandomGalleryTasks(client).createCheckUpdatesTask());
        Log.d(TAG, "Update check submitted when app opened");
    }

    private void subscribeToTasks() {
        if (taskResults.checkUpdatesSubject != null) {
            Result<Boolean> current = taskResults.checkUpdatesSubject.getCurrent();
            if (current.status == Status.RUNNING) {
                checkListener = this::onCheckTaskResult;
                taskResults.checkUpdatesSubject.addListener(checkListener);
                Log.d(TAG, "Update check listener restored after Activity start");
            } else if (!taskResults.checkResultApplied) {
                onCheckTaskResult(current);
            }
        }
        if (taskResults.syncSubject != null) {
            syncListener = this::onSyncTaskResult;
            taskResults.syncSubject.addListener(syncListener);
            Log.d(TAG, "Sync listener restored after Activity start");
        }
    }

    private void unsubscribeFromTasks() {
        if (taskResults == null) return;
        if (taskResults.checkUpdatesSubject != null && checkListener != null) {
            taskResults.checkUpdatesSubject.removeListener(checkListener);
        }
        if (taskResults.syncSubject != null && syncListener != null) {
            taskResults.syncSubject.removeListener(syncListener);
        }
        checkListener = null;
        syncListener = null;
    }

    private void onCheckTaskResult(Result<Boolean> result) {
        if (result.status != Status.RUNNING && taskResults.checkResultApplied) return;
        SyncState state = ((GalleryApplication) getApplication()).getSyncState();
        if (result.status == Status.RUNNING) state.setChecking();
        else if (result.status == Status.SUCCESS) {
            taskResults.checkResultApplied = true;
            state.setUpdateAvailable(Boolean.TRUE.equals(result.value));
        } else if (result.status == Status.ERROR) {
            taskResults.checkResultApplied = true;
            state.setError();
        } else if (result.status == Status.CANCELLED) {
            taskResults.checkResultApplied = true;
            state.setCancelled();
        }
    }

    private void onSyncTaskResult(Result<Boolean> result) {
        SyncState state = ((GalleryApplication) getApplication()).getSyncState();
        if (result.status == Status.RUNNING) {
            state.setProgress(result.progress);
        } else if (result.status == Status.SUCCESS) {
            state.setSuccess();
        } else if (result.status == Status.ERROR) {
            state.setError();
        } else if (result.status == Status.CANCELLED) {
            state.setCancelled();
        }
    }
}
