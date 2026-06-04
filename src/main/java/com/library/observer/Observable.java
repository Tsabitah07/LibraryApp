package com.library.observer;

/**
 * BEHAVIORAL PATTERN: Observer - Subject/Observable side
 * Objek yang bisa diamati perubahan datanya
 */
public interface Observable {
    void addObserver(LibraryObserver observer);
    void removeObserver(LibraryObserver observer);
    void notifyObservers(String eventType, String message);
}
