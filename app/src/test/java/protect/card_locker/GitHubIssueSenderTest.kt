package protect.card_locker

import androidx.test.core.app.ApplicationProvider
import org.acra.ReportField
import org.acra.data.CrashReportData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GitHubIssueSenderTest {

    private fun report(stackTrace: String, comment: String = "") = CrashReportData().apply {
        put(ReportField.STACK_TRACE, stackTrace)
        put(ReportField.USER_COMMENT, comment)
        put(ReportField.APP_VERSION_NAME, "2.0")
        put(ReportField.APP_VERSION_CODE, "1009")
        put(ReportField.ANDROID_VERSION, "16")
        put(ReportField.BRAND, "OnePlus")
        put(ReportField.PHONE_MODEL, "PHP110")
    }

    @Test
    fun opensNewIssueInForkRepository() {
        val uri = GitHubIssueSender.issueUri(
            ApplicationProvider.getApplicationContext(),
            report("java.lang.IllegalStateException: boom\n\tat a.b(C.kt:1)", "Tapped save")
        )

        assertEquals("github.com", uri.host)
        assertEquals("/Kewanmov/catima-wallet/issues/new", uri.path)
        assertEquals("Crash: java.lang.IllegalStateException: boom", uri.getQueryParameter("title"))
        val body = uri.getQueryParameter("body")!!
        assertTrue(body.contains("Tapped save"))
        assertTrue(body.contains("- App: 2.0 (1009)"))
        assertTrue(body.contains("- Model: OnePlus PHP110"))
        assertTrue(body.contains("at a.b(C.kt:1)"))
    }

    @Test
    fun keepsLongReportsShortEnoughForUrl() {
        val longTrace = "java.lang.RuntimeException: x\n" + "\tat some.Class.method(File.kt:1)\n".repeat(1000)
        val uri = GitHubIssueSender.issueUri(ApplicationProvider.getApplicationContext(), report(longTrace))

        assertTrue(uri.toString().length < 8000)
        assertTrue(uri.getQueryParameter("body")!!.contains("_No description_"))
    }
}
