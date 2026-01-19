package ru.spb.itmo.pirsbd.asashina.jcstress;

import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.LL_Result;
import ru.spb.itmo.pirsbd.asashina.core.TreiberStack;

@JCStressTest
@State
@Outcome(id = "null, null", expect = Expect.ACCEPTABLE,
        desc = "Оба pop() выполнились до push()")
@Outcome(id = "1, null", expect = Expect.ACCEPTABLE,
        desc = "Первый pop() увидел push(1), второй - нет")
@Outcome(id = "null, 1", expect = Expect.ACCEPTABLE,
        desc = "Второй pop() увидел push(1), первый - нет")
@Outcome(id = "1, 1", expect = Expect.FORBIDDEN,
        desc = "Ошибка: одно значение извлечено дважды")
public class TreiberStackPushPopRaceTest {

    private final TreiberStack<Integer> stack = new TreiberStack<>();

    @Actor
    public void pusher() {
        stack.push(1);
    }

    @Actor
    public void popper1(LL_Result result) {
        result.r1 = stack.pop();
    }

    @Actor
    public void popper2(LL_Result result) {
        result.r2 = stack.pop();
    }
}
