package dev.omalauncher.recents

import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Bundle
import androidx.annotation.WorkerThread

/** Android's task, as the system's own recents screen lists it. */
data class RecentTask(
    val id: Int,
    val packageName: String,
    val className: String,
    val label: String?,
    /** Android's user id: 0 for the owner, another for a work profile or a clone. */
    val userId: Int,
    val home: Boolean,
    val baseIntent: Intent? = null,
) {
    val component get() = ComponentName(packageName, className)
}

enum class WindowMode { Split, Float }

sealed interface TasksAccess {
    /** Play's build has no Shizuku client. */
    data object Unsupported : TasksAccess

    data object NotInstalled : TasksAccess

    data object NotRunning : TasksAccess

    data object NeedsPermission : TasksAccess

    data object Ready : TasksAccess

    data class Failed(
        val reason: String,
    ) : TasksAccess
}

interface TaskSource {
    val access: TasksAccess

    fun refreshAccess()

    fun requestPermission()

    @WorkerThread
    fun tasks(limit: Int): List<RecentTask>

    @WorkerThread
    fun snapshot(taskId: Int): Bitmap?

    @WorkerThread
    fun open(
        taskId: Int,
        options: Bundle?,
    ): Boolean

    @WorkerThread
    fun remove(taskId: Int): Boolean

    @WorkerThread
    fun windowModes(): Set<WindowMode>

    @WorkerThread
    fun float(
        taskId: Int,
        bounds: Rect,
    ): Boolean

    @WorkerThread
    fun split(
        first: RecentTask,
        second: RecentTask,
    ): Boolean
}

fun shownTasks(
    tasks: List<RecentTask>,
    ownPackage: String,
    hidden: Set<String>,
): List<RecentTask> =
    tasks
        .filter { task -> !task.home && !(task.packageName == ownPackage && task.className in hidden) }
        .distinctBy { it.id }
