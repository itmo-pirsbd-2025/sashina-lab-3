package ru.spb.itmo.pirsbd.asashina.jcstress;

import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.I_Result;
import ru.spb.itmo.pirsbd.asashina.core.TreiberStack;

import java.util.concurrent.atomic.AtomicInteger;

@JCStressTest
@State
@Outcome(id = "1", expect = Expect.ACCEPTABLE, desc = "Нормальное завершение")
@Outcome(id = "0", expect = Expect.ACCEPTABLE, desc = "Значение не было установлено")
@Outcome(id = "-1", expect = Expect.FORBIDDEN, desc = "Обнаружена ABA проблема")
public class TreiberStackABATest {

    private final TreiberStack<Integer> stack = new TreiberStack<>();
    private final AtomicInteger resultFlag = new AtomicInteger(0);

    @Actor
    public void thread1() {
        stack.push(1);
        stack.push(2);

        Integer val = stack.pop();
        if (val != null && val == 2) {
            // Имитируем задержку, чтобы thread2 успел изменить стек
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {

            }

            // Пытаемся сделать CAS, но стек мог вернуться в исходное состояние
            stack.push(3);
            resultFlag.compareAndSet(0, 1);
        }
    }

    @Actor
    public void thread2() {
        // Второй поток изменяет стек и возвращает в исходное состояние
        stack.pop();
        stack.push(4);
        stack.push(5);
        stack.pop();
        stack.pop();
        stack.push(1);
    }

    @Arbiter
    public void arbiter(I_Result result) {
        result.r1 = resultFlag.get();
    }
}
