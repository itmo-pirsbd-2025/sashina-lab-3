package ru.spb.itmo.pirsbd.asashina.jcstress;

import org.openjdk.jcstress.annotations.*;
import org.openjdk.jcstress.infra.results.II_Result;
import ru.spb.itmo.pirsbd.asashina.core.TreiberStack;

@JCStressTest
@State
@Outcome(id = "1, 1", expect = Expect.ACCEPTABLE, desc = "Оба потока увидели свои значения")
@Outcome(id = "1, 2", expect = Expect.ACCEPTABLE, desc = "Сначала push(1), затем push(2)")
@Outcome(id = "2, 1", expect = Expect.ACCEPTABLE, desc = "Сначала push(2), затем push(1)")
public class TreiberStackPushTest {

    private final TreiberStack<Integer> stack = new TreiberStack<>();

    @Actor
    public void actor1() {
        stack.push(1);
    }

    @Actor
    public void actor2() {
        stack.push(2);
    }

    @Arbiter
    public void arbiter(II_Result result) {
        Integer val1 = stack.pop();
        Integer val2 = stack.pop();
        result.r1 = (val1 != null) ? val1 : 0;
        result.r2 = (val2 != null) ? val2 : 0;
    }
}
