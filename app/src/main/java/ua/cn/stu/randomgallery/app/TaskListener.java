package ua.cn.stu.randomgallery.app;

public interface TaskListener<T> {
    void onTaskResult(Result<T> result);
}
