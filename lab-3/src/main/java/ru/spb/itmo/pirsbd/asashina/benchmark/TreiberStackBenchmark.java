package ru.spb.itmo.pirsbd.asashina.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import ru.spb.itmo.pirsbd.asashina.core.TreiberStack;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(value = 2, warmups = 1)
public class TreiberStackBenchmark {

    private TreiberStack<Integer> treiberStack;
    private ConcurrentLinkedQueue<Integer> jdkStack;

    @Param({"1", "1000", "10000", "50000"})
    private int dataAmount;

    @Setup(Level.Iteration)
    public void setup() {
        treiberStack = new TreiberStack<>();
        jdkStack = new ConcurrentLinkedQueue<>();

        for (var i = 0; i < 50_000; i++) {
            treiberStack.push(i);
            jdkStack.add(i);
        }
    }

    @Benchmark
    @GroupThreads(value = 2)
    public void treiberPush(Blackhole blackhole) {
        for (var i = 0; i < dataAmount; i++) {
            treiberStack.push(i);
        }
    }

    @Benchmark
    @GroupThreads(value = 2)
    public void jdkPush(Blackhole blackhole) {
        for (var i = 0; i < dataAmount; i++) {
            jdkStack.add(i);
        }
    }

    @Benchmark
    @GroupThreads(value = 2)
    public void treiberPop(Blackhole blackhole) {
        for (var i = 0; i < dataAmount; i++) {
            treiberStack.pop();
        }
    }

    @Benchmark
    @GroupThreads(value = 2)
    public void jdkPop(Blackhole blackhole) {
        for (var i = 0; i < dataAmount; i++) {
            jdkStack.poll();
        }
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(TreiberStackBenchmark.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }

}
