/**
 * Copyright (c) TheBreakery by MrBreakNFix
 *
 * @file EventManager.java
 */
package com.mrbreaknfix.ui_utils.event;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import com.mrbreaknfix.ui_utils.UiUtils;

public class EventManager {
    private record Handler(Object instance, Method method) {}

    private final Map<Class<?>, List<Handler>> handlersByEvent = new ConcurrentHashMap<>();

    public void addListener(Object listener) {
        removeListener(listener);

        if (listener instanceof Class<?> listenerClass) {
            try {
                listener = listenerClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                UiUtils.LOGGER.error("Failed to instantiate listener {}", listenerClass, e);
                return;
            }
        }

        for (Method method : listener.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Subscribe.class)
                    || method.getParameterCount() != 1
                    || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                continue;
            }
            method.setAccessible(true);
            handlersByEvent
                    .computeIfAbsent(
                            method.getParameterTypes()[0], k -> new CopyOnWriteArrayList<>())
                    .add(new Handler(listener, method));
        }
    }

    public void removeListener(Object listener) {
        for (List<Handler> handlers : handlersByEvent.values()) {
            if (listener instanceof Class<?> listenerClass) {
                handlers.removeIf(handler -> handler.instance().getClass() == listenerClass);
            } else {
                handlers.removeIf(handler -> handler.instance() == listener);
            }
        }
    }

    public <T extends Event> void trigger(T event) {
        List<Handler> handlers = handlersByEvent.get(event.getClass());
        if (handlers == null) return;

        for (Handler handler : handlers) {
            try {
                handler.method().invoke(handler.instance(), event);
            } catch (InvocationTargetException e) {
                UiUtils.LOGGER.error(
                        "Listener {} failed handling {}",
                        handler.method(),
                        event.getClass().getSimpleName(),
                        e.getCause());
            } catch (IllegalAccessException e) {
                UiUtils.LOGGER.error("Cannot access listener {}", handler.method(), e);
            }
        }
    }
}
