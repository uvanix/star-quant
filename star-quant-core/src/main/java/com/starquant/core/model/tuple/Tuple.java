package com.starquant.core.model.tuple;

public record Tuple<T1, T2>(T1 t1, T2 t2) {

    public static <T1, T2> Tuple<T1, T2> of(T1 t1, T2 t2) {
        return new Tuple<>(t1, t2);
    }
}
