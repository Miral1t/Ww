package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.LayoutInflater
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.widget.TargetPreset
import com.example.widget.TrackThemePreset
import com.example.widget.WidgetSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Jager 2027", appName)
    }

    @Test
    fun `widget layout inflates expected views`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val root = LayoutInflater.from(context).inflate(R.layout.widget_new_year_jager, null)
        assertNotNull(root.findViewById<TextView>(R.id.tvProgress))
        assertNotNull(root.findViewById<TextView>(R.id.tvTimer))
        assertNotNull(root.findViewById<TextView>(R.id.tvRunner))
        assertNotNull(root.findViewById<TextView>(R.id.tvGoal))
        assertNotNull(root.findViewById<android.widget.ProgressBar>(R.id.progressTrack))
    }

    @Test
    fun `widget settings repository persists presets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = WidgetSettingsRepository(context)
        repo.saveTargetPreset(TargetPreset.MIDNIGHT_2027)
        repo.saveTrackTheme(TrackThemePreset.REINDEER_JAGER)

        val loaded = repo.load()
        assertEquals(TargetPreset.MIDNIGHT_2027, loaded.targetPreset)
        assertEquals(TrackThemePreset.REINDEER_JAGER, loaded.trackTheme)
    }

    @Test
    fun `widget update runs without exception`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AppWidgetManager.getInstance(context)
        val widgetId = org.robolectric.Shadows.shadowOf(manager).createWidget(
            NewYearJagerWidget::class.java,
            R.layout.widget_new_year_jager,
        )
        NewYearJagerWidget.updateWidget(context, manager, widgetId)
        assertTrue(manager.getAppWidgetIds(android.content.ComponentName(context, NewYearJagerWidget::class.java)).contains(widgetId))
    }
}
