package dev.omalauncher.recents

import org.junit.Assert.assertEquals
import org.junit.Test

class RecentTasksTest {
    private fun task(
        id: Int,
        pkg: String,
        cls: String = "$pkg.Main",
        home: Boolean = false,
    ) = RecentTask(id, pkg, cls, null, 0, home)

    @Test fun homeAppsAndTheRecentsScreenAreLeftOut() {
        val tasks =
            listOf(
                task(1, "org.mail"),
                task(2, "com.miui.home", home = true),
                task(3, "dev.omalauncher", "dev.omalauncher.recents.RecentsActivity"),
                task(4, "dev.omalauncher", "dev.omalauncher.LinuxWindowActivity"),
                task(5, "org.maps"),
            )
        val shown = shownTasks(tasks, "dev.omalauncher", setOf("dev.omalauncher.recents.RecentsActivity", "dev.omalauncher.MainActivity"))
        assertEquals(listOf(1, 4, 5), shown.map { it.id })
    }

    @Test fun eachTaskShowsOnce() {
        val shown = shownTasks(listOf(task(1, "org.mail"), task(1, "org.mail"), task(2, "org.mail")), "dev.omalauncher", emptySet())
        assertEquals(listOf(1, 2), shown.map { it.id })
    }
}
