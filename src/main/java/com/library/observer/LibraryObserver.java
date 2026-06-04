package com.library.observer;

/**
 * BEHAVIORAL PATTERN: Observer
 * Interface untuk semua observer/listener perubahan data library
 */
public interface LibraryObserver {
    void onDataChanged(String eventType, String message);
}
