package ua.cn.stu.randomgallery.app;

import java.util.function.IntConsumer;

interface ProgressTask<T> {
    T run(IntConsumer progress) throws Exception;
}
