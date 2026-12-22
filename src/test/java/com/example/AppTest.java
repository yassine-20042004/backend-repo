package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppTest {

    @Test void addition() { assertEquals(5, App.add(2, 3)); }

    @Test void soustraction() { assertEquals(6, App.subtract(10, 4)); }

    @Test void multiplication() { assertEquals(42, App.multiply(6, 7)); }

    @Test void division() { assertEquals(4.0, App.divide(20, 5)); }

    @Test void divisionParZero() {
        assertThrows(IllegalArgumentException.class, () -> App.divide(1, 0));
    }
}