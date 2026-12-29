package com.niceappfactory.buildloginspector.ui

import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicLong

/**
 * MOBILE-EXCEL v5 stability pattern:
 * Guards inline editors against stale delayed showSoftInput, focus-loss,
 * and IME-dismiss callbacks after rapid taps or predictive Back gestures.
 */
class EditSessionGuard {
    private val counter = AtomicLong(0L)
    @Volatile
    private var activeToken: Long = -1L

    fun beginSession(): Long {
        val next = counter.incrementAndGet()
        activeToken = next
        return next
    }

    fun isCurrent(token: Long): Boolean = activeToken > 0L && activeToken == token

    fun invalidate() {
        activeToken = -1L
    }
}

/**
 * Bounded Undo/Redo snapshot stack (default max 20 snapshots, modeled on MOBILE-EXCEL Phase 6).
 */
class UndoRedoHistory<T>(private val maxSnapshots: Int = 20) {
    private val undoStack = ArrayDeque<T>()
    private val redoStack = ArrayDeque<T>()

    fun push(snapshot: T) {
        if (maxSnapshots <= 0) return
        while (undoStack.size >= maxSnapshots) {
            undoStack.removeFirst()
        }
        undoStack.addLast(snapshot)
        redoStack.clear()
    }

    fun undo(current: T): T? {
        if (undoStack.isEmpty()) return null
        val prev = undoStack.removeLast()
        while (redoStack.size >= maxSnapshots) {
            redoStack.removeFirst()
        }
        redoStack.addLast(current)
        return prev
    }

    fun redo(current: T): T? {
        if (redoStack.isEmpty()) return null
        val next = redoStack.removeLast()
        while (undoStack.size >= maxSnapshots) {
            undoStack.removeFirst()
        }
        undoStack.addLast(current)
        return next
    }

    fun undoCount(): Int = undoStack.size
    fun redoCount(): Int = redoStack.size
    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
