package ua.cn.stu.randomgallery.app;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** Retains result subjects across Activity configuration changes. */
public final class TaskResultsFragment extends Fragment {
    public static final String TAG = "gallery-task-results";

    TaskSubject<Boolean> checkUpdatesSubject;
    TaskSubject<Boolean> syncSubject;
    boolean checkResultApplied;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);
    }
}
