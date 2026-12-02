package ua.cn.stu.randomgallery.app;

public final class CancelledException extends Exception {
    private static final long serialVersionUID = 1L;

    public CancelledException() {
        super("Task cancelled");
    }
}
