package protect.card_locker

import android.os.Bundle
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import protect.card_locker.compose.CatimaAboutGroup
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import protect.card_locker.compose.CatimaAboutSection
import protect.card_locker.compose.CatimaTopAppBar
import protect.card_locker.compose.theme.CatimaTheme

class AboutActivity : CatimaComponentActivity() {
    private lateinit var content: AboutContent

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fixedEdgeToEdge()

        content = AboutContent(this)
        title = content.pageTitle

        setContent {
            CatimaTheme {
                AboutScreenContent(
                    content = content,
                    showDonate = BuildConfig.showDonate,
                    showRateOnGooglePlay = BuildConfig.showRateOnGooglePlay,
                    onBackPressedDispatcher = onBackPressedDispatcher
                )
            }
        }
    }
}

@Composable
fun AboutScreenContent(
    content: AboutContent,
    showDonate: Boolean = true,
    showRateOnGooglePlay: Boolean = false,
    onBackPressedDispatcher: OnBackPressedDispatcher? = null,
) {
    Scaffold(
        topBar = { CatimaTopAppBar(stringResource(R.string.about), onBackPressedDispatcher) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = content.versionHistory,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CatimaAboutGroup {
                CatimaAboutSection(
                    stringResource(R.string.version_history),
                    content.versionHistory,
                    modifier = Modifier.testTag("card_version_history"),
                    icon = Icons.Filled.DateRange,
                    onClickUrl = stringResource(R.string.fork_repository_url) + "/releases"
                )
                CatimaAboutSection(
                    stringResource(R.string.credits),
                    content.copyrightShort,
                    modifier = Modifier.testTag("card_credits"),
                    icon = Icons.Filled.Person,
                    onClickDialogText = AnnotatedString.fromHtml(
                        htmlString = content.contributorInfoHtml,
                        linkStyles = TextLinkStyles(
                            style = SpanStyle(
                                textDecoration = TextDecoration.Underline,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    )
                )
                CatimaAboutSection(
                    stringResource(R.string.license),
                    stringResource(R.string.app_license),
                    modifier = Modifier.testTag("card_license"),
                    icon = Icons.Filled.Lock,
                    onClickUrl = "https://github.com/CatimaLoyalty/Android/blob/main/LICENSE",
                    onClickDialogText = AnnotatedString.fromHtml(
                        htmlString = content.licenseHtml,
                        linkStyles = TextLinkStyles(
                            style = SpanStyle(
                                textDecoration = TextDecoration.Underline,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    )
                )
            }
            CatimaAboutGroup {
                CatimaAboutSection(
                    stringResource(R.string.help_translate_this_app),
                    stringResource(R.string.translate_platform),
                    modifier = Modifier.testTag("card_translate"),
                    icon = Icons.Filled.Create,
                    onClickUrl = "https://hosted.weblate.org/engage/catima/"
                )
                CatimaAboutSection(
                    stringResource(R.string.source_repository),
                    stringResource(R.string.on_github),
                    modifier = Modifier.testTag("card_source_github"),
                    icon = Icons.Filled.Build,
                    onClickUrl = stringResource(R.string.fork_repository_url)
                )
                CatimaAboutSection(
                    stringResource(R.string.privacy_policy),
                    stringResource(R.string.and_data_usage),
                    modifier = Modifier.testTag("card_privacy_policy"),
                    icon = Icons.Filled.Info,
                    onClickUrl = "https://catima.app/privacy-policy/",
                    onClickDialogText = AnnotatedString.fromHtml(
                        htmlString = content.privacyHtml,
                        linkStyles = TextLinkStyles(
                            style = SpanStyle(
                                textDecoration = TextDecoration.Underline,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    )
                )
            }
            CatimaAboutGroup {
                if (showDonate) {
                    CatimaAboutSection(
                        stringResource(R.string.donate),
                        "",
                        modifier = Modifier.testTag("card_donate"),
                    icon = Icons.Filled.Favorite,
                        onClickUrl = "https://catima.app/donate"
                    )
                }
                if (showRateOnGooglePlay) {
                    CatimaAboutSection(
                        stringResource(R.string.rate_this_app),
                        stringResource(R.string.on_google_play),
                        modifier = Modifier.testTag("card_rate_google"),
                    icon = Icons.Filled.Star,
                        onClickUrl = "https://play.google.com/store/apps/details?id=me.hackerchick.catima"
                    )
                }
                CatimaAboutSection(
                    stringResource(R.string.report_error),
                    stringResource(R.string.on_github),
                    modifier = Modifier.testTag("card_report_error"),
                    icon = Icons.Filled.Warning,
                    onClickUrl = stringResource(R.string.fork_repository_url) + "/issues"
                )
            }
        }
    }
}

@Preview
@Composable
private fun AboutActivityPreview() {
    AboutScreenContent(AboutContent(LocalContext.current))
}
