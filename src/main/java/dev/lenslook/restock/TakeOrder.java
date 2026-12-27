package dev.lenslook.restock;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** Which slots to empty when not everything fits: the block needed first, then the other useful ones. */
final class TakeOrder {

    private TakeOrder() {}

    static <T> List<Integer> of(List<T> contents, Set<T> useful, T first, int room) {
        IntStream needed = IntStream.range(0, contents.size()).filter(i -> first.equals(contents.get(i)));
        IntStream others = IntStream.range(0, contents.size()).filter(i -> contents.get(i) != null
                && !first.equals(contents.get(i)) && useful.contains(contents.get(i)));
        return IntStream.concat(needed, others).limit(Math.max(0, room)).boxed().toList();
    }
}
