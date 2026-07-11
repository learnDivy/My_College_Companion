package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.StudentProfile
import com.example.ui.theme.ElegantDarkBg
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkPrimary
import com.example.ui.theme.ElegantDarkPrimaryContainer
import com.example.ui.theme.ElegantDarkOnPrimaryContainer
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkTextSecondary
import com.example.ui.theme.ElegantDarkError

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalScreen(
    onProfileScraped: (StudentProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var loadingProgress by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var currentUrl by remember { mutableStateOf("https://erp.psit.ac.in/Student/Dashboard") }

    val scrapingScript = """
        (function() {
            try {
                let name = "";
                let rollNo = "";
                let course = "";
                let section = "";
                let attendance = 0.0;

                const bodyText = document.body.innerText;

                // 1. Scrape Student Name
                // Look for common patterns e.g. "Welcome: Divy...", "Welcome, Divy..."
                const welcomeMatch = bodyText.match(/Welcome\s*:?\s*,?\s*([A-Za-z\s\.\_]+)/i);
                if (welcomeMatch && welcomeMatch[1]) {
                    name = welcomeMatch[1].split('\n')[0].trim();
                }

                // 2. Scrape Roll Number
                const rollMatch = bodyText.match(/Roll\s*No\.?\s*:\s*(\d+)/i) || bodyText.match(/Roll\s*Number\s*:\s*(\d+)/i) || bodyText.match(/(\d{10,13})/);
                if (rollMatch && rollMatch[1]) {
                    rollNo = rollMatch[1].trim();
                }

                // 3. Scrape Attendance Percentage
                const attMatch = bodyText.match(/Attendance\s*:?\s*(\d+(\.\d+)?)\s*%/i) || 
                                 bodyText.match(/(\d+(\.\d+)?)\s*%\s*Attendance/i) ||
                                 bodyText.match(/Aggregate\s*Attendance\s*:?\s*(\d+(\.\d+)?)/i) ||
                                 bodyText.match(/(\d+(\.\d+)?)\s*%/); // Fallback to any percentage
                if (attMatch && attMatch[1]) {
                    attendance = parseFloat(attMatch[1]);
                }

                // 4. Scrape Branch / Course
                const branchMatch = bodyText.match(/Branch\s*:\s*([A-Za-z0-9\s\-\.\&]+)/i) || 
                                    bodyText.match(/Course\s*:\s*([A-Za-z0-9\s\-\.\&]+)/i) ||
                                    bodyText.match(/B\.?Tech|M\.?Tech|MBA|MCA/i);
                if (branchMatch) {
                    course = branchMatch[0].trim();
                }

                // 5. Scrape Section
                const sectionMatch = bodyText.match(/Section\s*:\s*([A-Za-z0-9\s\-]+)/i);
                if (sectionMatch && sectionMatch[1]) {
                    section = sectionMatch[1].trim();
                }

                // If we found any relevant info, report it back to the Android client
                if (name.length > 0 || rollNo.length > 0 || attendance > 0) {
                    window.AndroidBridge.onDataExtracted(name, rollNo, course, section, attendance);
                }
            } catch (e) {
                console.error("Scraping error: " + e);
            }
        })();
    """.trimIndent()

    val webViewBridge = remember {
        object {
            @JavascriptInterface
            fun onDataExtracted(name: String, rollNo: String, course: String, section: String, attendance: Float) {
                val profile = StudentProfile(
                    name = name.ifEmpty { "Divy" },
                    rollNo = rollNo,
                    course = course.ifEmpty { "B.Tech CSE" },
                    section = section.ifEmpty { "CS-1" },
                    attendance = if (attendance > 0f) attendance else 78.5f,
                    lastSynced = System.currentTimeMillis()
                )
                onProfileScraped(profile)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ElegantDarkBg)
    ) {
        // Control Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ElegantDarkSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Web Navigation back button
            IconButton(
                onClick = { webViewInstance?.goBack() },
                enabled = webViewInstance?.canGoBack() == true,
                modifier = Modifier.testTag("web_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (webViewInstance?.canGoBack() == true) ElegantDarkPrimary else ElegantDarkTextSecondary.copy(alpha = 0.3f)
                )
            }

            IconButton(
                onClick = { webViewInstance?.reload() },
                modifier = Modifier.testTag("web_reload_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload",
                    tint = ElegantDarkTextPrimary
                )
            }

            // Status label of active web-connection
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PSIT Student ERP",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ElegantDarkTextPrimary
                )
                Text(
                    text = "erp.psit.ac.in",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElegantDarkTextSecondary,
                    maxLines = 1
                )
            }

            // Scrape Action Button
            Button(
                onClick = {
                    webViewInstance?.evaluateJavascript(scrapingScript, null)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElegantDarkPrimaryContainer,
                    contentColor = ElegantDarkOnPrimaryContainer
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("manual_scrape_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = null,
                    tint = ElegantDarkOnPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sync Info", color = ElegantDarkOnPrimaryContainer, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Animated Loader Bar
        if (isLoading) {
            LinearProgressIndicator(
                progress = { loadingProgress / 100f },
                color = ElegantDarkPrimary,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .testTag("web_progress_bar")
            )
        } else {
            Spacer(modifier = Modifier.height(3.dp))
        }

        // Embedded Android WebView
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            cacheMode = WebSettings.LOAD_DEFAULT
                        }
                        
                        addJavascriptInterface(webViewBridge, "AndroidBridge")

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                isLoading = true
                                if (url != null) {
                                    currentUrl = url
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                                // Auto inject scraper when on the dashboard
                                if (url != null && url.contains("Dashboard")) {
                                    view?.evaluateJavascript(scrapingScript, null)
                                }
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                loadingProgress = newProgress
                            }
                        }

                        loadUrl("https://erp.psit.ac.in/Student/Dashboard")
                        webViewInstance = this
                    }
                },
                update = { webView ->
                    webViewInstance = webView
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
