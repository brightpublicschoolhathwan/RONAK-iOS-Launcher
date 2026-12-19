package com.ronak.ioslauncher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.pm.ResolveInfo

class MainActivity : Activity() {
    private lateinit var grid: GridLayout
    private lateinit var search: EditText
    private var apps: List<ResolveInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(30, 43, 75)
        window.navigationBarColor = Color.rgb(22, 28, 48)
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(12))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(36, 68, 120), Color.rgb(102, 91, 160), Color.rgb(226, 153, 177))).apply { cornerRadius = 0f }
        }
        val top = TextView(this).apply {
            text = "${greeting()}  •  ${java.text.SimpleDateFormat("EEE, d MMM", java.util.Locale.getDefault()).format(java.util.Date())}"
            textSize = 14f; setTextColor(Color.WHITE); alpha = .95f
        }
        root.addView(top)
        root.addView(TextView(this).apply {
            text = "RONAK"; textSize = 34f; setTextColor(Color.WHITE); typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(12))
        })
        search = EditText(this).apply {
            hint = "Search apps"; textSize = 15f; singleLine = true; setTextColor(Color.WHITE); setHintTextColor(0xCCFFFFFF.toInt())
            setPadding(dp(16), 0, dp(16), 0)
            background = GradientDrawable().apply { setColor(0x33FFFFFF); cornerRadius = dp(24).toFloat(); setStroke(dp(1), 0x66FFFFFF) }
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(TextView(this).apply {
            text = "YOUR APPS"; textSize = 12f; letterSpacing = .15f; setTextColor(0xDDFFFFFF.toInt()); typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(4), dp(18), 0, dp(8))
        })
        grid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = false }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(TextView(this).apply {
            text = "Designed by RONAK  •  iOS-inspired Android launcher"; gravity = Gravity.CENTER; textSize = 11f; setTextColor(0xDDFFFFFF.toInt())
            setPadding(0, dp(10), 0, dp(8))
        })
        setContentView(root)
        loadApps()
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { renderApps(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, 0).sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        renderApps("")
    }

    private fun renderApps(filter: String) {
        grid.removeAllViews()
        val shown = apps.filter { it.loadLabel(packageManager).toString().contains(filter, true) }
        shown.forEach { info ->
            val item = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(dp(3), dp(8), dp(3), dp(8)) }
            val icon = ImageView(this).apply { setImageDrawable(info.loadIcon(packageManager)); scaleType = ImageView.ScaleType.FIT_CENTER }
            item.addView(icon, LinearLayout.LayoutParams(dp(52), dp(52)))
            item.addView(TextView(this).apply {
                text = info.loadLabel(packageManager); textSize = 11f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
                setShadowLayer(3f, 1f, 1f, Color.DKGRAY)
            }, LinearLayout.LayoutParams(-1, dp(24)))
            item.setOnClickListener {
                val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                if (launch != null) startActivity(launch) else Toast.makeText(this, "App launch nahi ho paya", Toast.LENGTH_SHORT).show()
            }
            item.contentDescription = info.loadLabel(packageManager).toString()
            grid.addView(item, GridLayout.LayoutParams().apply { width = 0; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f) })
        }
        if (shown.isEmpty()) grid.addView(TextView(this).apply { text = "No apps found"; setTextColor(Color.WHITE) })
    }

    private fun greeting(): String = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; in 17..20 -> "Good evening"; else -> "Hello"
    }
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
