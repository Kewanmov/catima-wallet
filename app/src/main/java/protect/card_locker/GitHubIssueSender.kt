package protect.card_locker

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.acra.ReportField
import org.acra.config.CoreConfiguration
import org.acra.data.CrashReportData
import org.acra.sender.ReportSender
import org.acra.sender.ReportSenderException
import org.acra.sender.ReportSenderFactory

class GitHubIssueSender : ReportSender {

    override fun send(context: Context, errorContent: CrashReportData) {
        val intent = Intent(Intent.ACTION_VIEW, issueUri(context, errorContent))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            throw ReportSenderException("No app can open the issue page", e)
        }
    }

    override fun requiresForeground(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    companion object {
        private const val MAX_STACK_TRACE = 3000
        private const val MAX_COMMENT = 1000

        @JvmStatic
        fun issueUri(context: Context, report: CrashReportData): Uri {
            val stackTrace = report.getString(ReportField.STACK_TRACE).orEmpty().trim()
            val firstLine = stackTrace.lineSequence().firstOrNull().orEmpty().take(80)
            val comment = report.getString(ReportField.USER_COMMENT).orEmpty().trim().take(MAX_COMMENT)
            val body = buildString {
                append("**What happened**\n")
                append(comment.ifEmpty { "_No description_" })
                append("\n\n**Device**\n")
                append("- App: ${report.getString(ReportField.APP_VERSION_NAME)} (${report.getString(ReportField.APP_VERSION_CODE)})\n")
                append("- Android: ${report.getString(ReportField.ANDROID_VERSION)}\n")
                append("- Model: ${report.getString(ReportField.BRAND)} ${report.getString(ReportField.PHONE_MODEL)}\n")
                append("\n**Stack trace**\n```\n")
                append(if (stackTrace.length > MAX_STACK_TRACE) stackTrace.take(MAX_STACK_TRACE) + "\n…" else stackTrace)
                append("\n```\n")
            }
            return Uri.parse(context.getString(R.string.fork_repository_url)).buildUpon()
                .appendEncodedPath("issues/new")
                .appendQueryParameter("title", "Crash: " + firstLine.ifEmpty { "unknown" })
                .appendQueryParameter("body", body)
                .build()
        }
    }
}

class GitHubIssueSenderFactory : ReportSenderFactory {
    override fun create(context: Context, config: CoreConfiguration): ReportSender = GitHubIssueSender()
}
