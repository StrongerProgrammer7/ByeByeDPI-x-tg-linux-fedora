package io.github.romanvht.byedpi

import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.romanvht.byedpi.activities.SettingsActivity
import io.github.romanvht.byedpi.activities.ShortcutToggleActivity
import io.github.romanvht.byedpi.activities.ToggleActivity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecurityManifestTest {
    @Suppress("DEPRECATION")
    @Test fun minimizePermissionsAndComponentExposure() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = ctx.packageManager
        val permissions = pm.getPackageInfo(ctx.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty()
        assertFalse("android.permission.MANAGE_EXTERNAL_STORAGE" in permissions)
        assertFalse(permissions.any { it in setOf(
            "android.permission.READ_SMS", "android.permission.SEND_SMS",
            "android.permission.RECEIVE_SMS", "android.permission.READ_CONTACTS"
        ) })
        assertFalse((ctx.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) != 0)
        assertFalse(pm.getActivityInfo(ComponentName(ctx, SettingsActivity::class.java), 0).exported)
        assertFalse(pm.getActivityInfo(ComponentName(ctx, ShortcutToggleActivity::class.java), 0).exported)
        // The public automation entry remains for compatibility and is gated by a local setting.
        assertTrue(pm.getActivityInfo(ComponentName(ctx, ToggleActivity::class.java), 0).exported)
    }
}
