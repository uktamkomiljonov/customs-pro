// app/src/main/kotlin/com/vireon/customs/navigation/DeepLinkHandler.kt
package com.vireon.customs.navigation

import android.content.Intent
import android.net.Uri
import androidx.navigation.NavController
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkHandler @Inject constructor() {

    fun handleDeepLink(intent: Intent?, navController: NavController): Boolean {
        val data: Uri = intent?.data ?: return false

        Timber.d("Handling deep link: $data")

        return when {
            // https://customs.uz/app/declaration/123
            data.path?.startsWith("/app/declaration/") == true -> {
                val declarationId = data.lastPathSegment
                navController.navigate("${NavigationDestinations.DECLARATION_DETAIL}/$declarationId")
                true
            }

            // https://customs.uz/app/calculator?hs=61091000
            data.path?.startsWith("/app/calculator") == true -> {
                val hsCode = data.getQueryParameter("hs")
                if (hsCode != null) {
                    // Pass HS code to calculator
                    navController.navigate(NavigationDestinations.CALCULATOR)
                }
                true
            }

            // https://customs.uz/app/payment/invoice/456
            data.path?.startsWith("/app/payment/") == true -> {
                val invoiceId = data.lastPathSegment
                navController.navigate("${NavigationDestinations.PAYMENT_DETAIL}/$invoiceId")
                true
            }

            // OAuth redirect: com.vireon.customs://oauth2redirect
            data.scheme == "com.vireon.customs" && data.host == "oauth2redirect" -> {
                // Handle OAuth callback
                Timber.d("OAuth callback received")
                true
            }

            else -> {
                Timber.w("Unknown deep link: $data")
                false
            }
        }
    }
}

// Update MainActivity
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var deepLinkHandler: DeepLinkHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CustomsProTheme {
                val navController = rememberNavController()

                LaunchedEffect(Unit) {
                    deepLinkHandler.handleDeepLink(intent, navController)
                }

                CustomsNavGraph(navController = navController)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle deep link in running app
    }
}