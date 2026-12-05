package com.allst.dm.observer;

public interface EventListener<T> {
    void onEvent(T event);
}
