package dev.lenslook.restock;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TakeOrderTest {
    private static final List<String> BOX = Arrays.asList("white", null, "black", "obsidian", "black", "white");
    private static final Set<String> USEFUL = Set.of("white", "black");

    @Test
    void takesTheNeededBlockFirstAndLeavesGear() {
        assertEquals(List.of(2, 4, 0, 5), TakeOrder.of(BOX, USEFUL, "black", 27));
    }

    @Test
    void neverTakesMoreThanFits() {
        assertEquals(List.of(2, 4, 0), TakeOrder.of(BOX, USEFUL, "black", 3));
        assertEquals(List.of(), TakeOrder.of(BOX, USEFUL, "black", 0));
        assertEquals(List.of(), TakeOrder.of(BOX, USEFUL, "black", -1));
    }
}
