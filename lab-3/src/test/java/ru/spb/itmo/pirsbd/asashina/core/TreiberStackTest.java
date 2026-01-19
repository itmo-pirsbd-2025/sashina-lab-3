package ru.spb.itmo.pirsbd.asashina.core;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

class TreiberStackTest {

    @Test
    void oneThreadTest() {
        var stack = new TreiberStack<>();

        assertThat(stack.pop()).isNull();
        assertThat(stack.isEmpty()).isTrue();

        stack.push(1);
        assertThat(stack.isEmpty()).isFalse();
        assertThat(stack.peek()).isEqualTo(1);

        stack.push(2);
        stack.push(3);
        assertThat(stack.pop()).isEqualTo(3);
        assertThat(stack.pop()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo(1);
        assertThat(stack.pop()).isNull();
        assertThat(stack.isEmpty()).isTrue();
    }

    @Test
    void concurrentPushTest() throws InterruptedException {
        var threadCount = 10;
        var itemsPerThread = 1000;
        var stack = new TreiberStack<>();
        try (var executor = Executors.newFixedThreadPool(threadCount)) {
            var latch = new CountDownLatch(threadCount);
            var pushCounter = new AtomicInteger(0);

            for (var i = 0; i < threadCount; i++) {
                var threadId = i;
                executor.submit(() -> {
                    try {
                        for (int j = 0; j < itemsPerThread; j++) {
                            int value = threadId * itemsPerThread + j;
                            stack.push(value);
                            pushCounter.incrementAndGet();
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(5, TimeUnit.SECONDS);

            assertThat(pushCounter.get()).isEqualTo(threadCount * itemsPerThread);
            assertThat(stack.isEmpty()).isFalse();
        }
    }

    @Test
    void concurrentPopTest() throws InterruptedException {
        var totalItems = 10000;
        var stack = new TreiberStack<Integer>();
        for (var i = 0; i < totalItems; i++) {
            stack.push(i);
        }
        var threadCount = 10;
        try (var executor = Executors.newFixedThreadPool(threadCount)) {
            var latch = new CountDownLatch(threadCount);
            var popCounter = new AtomicInteger(0);
            ConcurrentLinkedQueue<Integer> poppedValues = new ConcurrentLinkedQueue<>();

            for (var i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        while (popCounter.get() < totalItems) {
                            var value = stack.pop();
                            if (value != null) {
                                poppedValues.add(value);
                                popCounter.incrementAndGet();
                            }
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(5, TimeUnit.SECONDS);
            assertThat(popCounter.get()).isEqualTo(totalItems);
            assertThat(poppedValues).hasSize(totalItems);
            assertThat(stack.isEmpty()).isTrue();
        }
    }

    @Test
    void abaProblemTest() throws InterruptedException {
        var stack = new TreiberStack<Integer>();
        stack.push(1);
        stack.push(2);

        var t1 = new Thread(() -> {
            stack.pop();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            stack.push(3);
        });

        var t2 = new Thread(() -> {
            stack.pop();
            stack.push(4);
            stack.push(5);
            stack.pop();
            stack.pop();
            stack.push(1);
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertThat(stack.isEmpty()).isFalse();
        assertThat(stack.pop()).isIn(3, 1);
        assertThat(stack.pop()).isIn(3, 1);
    }

}