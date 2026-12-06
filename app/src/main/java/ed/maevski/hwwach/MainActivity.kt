package ed.maevski.hwwach

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ed.maevski.hwwach.common.AppLanguage
import ed.maevski.hwwach.common.deeplink.PendingInvite
import ed.maevski.hwwach.ui.App
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import ed.maevski.hwwach.common.deeplink.PendingOrgNumber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var app: App

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.localize(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            PendingInvite.handle(intent?.data)
            PendingOrgNumber.handle(intent?.data)
        }
        setContent {
            app.Render()
        }
    }

    // ссылка-приглашение, когда приложение уже открыто
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        PendingInvite.handle(intent.data)
        PendingOrgNumber.handle(intent.data)
    }
}