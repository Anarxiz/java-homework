package org.example;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// RUNTIME сохраняет аннотацию и делает её доступной через Reflection.
// При CLASS она останется в .class-файле, но Reflection её не увидит.
// При SOURCE она будет только в исходном коде и не попадёт в .class-файл.
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TestId {
    String value();
    int order();
}
