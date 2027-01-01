package com.example.mytvhome

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class HomeActivity : Activity() {
    private lateinit var appGrid: GridView
    private val prefs by lazy { getSharedPreferences("launcher", MODE_PRIVATE) }
    private val selectedKey = "selected_package"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedPackage = prefs.getString(selectedKey, null)
        if (savedPackage != null) {
            if (launchPackage(savedPackage)) {
                finish()
                return
            }
            prefs.edit().remove(selectedKey).apply()
        }
        showFirstRunPicker()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_UP &&
            (event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
             event.keyCode == KeyEvent.KEYCODE_ENTER ||
             event.keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) &&
            ::appGrid.isInitialized && appGrid.hasFocus()
        ) {
            val position = appGrid.selectedItemPosition
            if (position >= 0 && position < appGrid.count) {
                appGrid.performItemClick(
                    appGrid.getChildAt(position),
                    position,
                    appGrid.adapter.getItemId(position)
                )
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun launchPackage(packageName: String): Boolean {
        return try {
            val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return false
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
            true
        } catch (_: Exception) {
            false
        }
    }

    private data class AppEntry(
        val label: String,
        val packageName: String,
        val icon: android.graphics.drawable.Drawable
    )

    private fun showFirstRunPicker() {
        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .mapNotNull { info ->
                if (info.packageName == packageName) return@mapNotNull null
                if (packageManager.getLaunchIntentForPackage(info.packageName) == null) return@mapNotNull null
                AppEntry(
                    packageManager.getApplicationLabel(info).toString(),
                    info.packageName,
                    packageManager.getApplicationIcon(info)
                )
            }
            .sortedBy { it.label.lowercase() }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 28, 36, 28)
            setBackgroundColor(Color.rgb(18, 22, 30))
        }
        val title = TextView(this).apply {
            text = "Choose your HOME app"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        }
        val subtitle = TextView(this).apply {
            text = "Select an application. It will open every time you press HOME."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        }
        appGrid = GridView(this).apply {
            numColumns = 4
            horizontalSpacing = 18
            verticalSpacing = 18
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            adapter = AppAdapter(apps)
            isFocusable = true
            isFocusableInTouchMode = true
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            onItemClickListener = android.widget.AdapterView.OnItemClickListener { _, _, position, _ ->
                selectApp(apps[position])
            }
        }
        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(appGrid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(layout)
    }

    private fun selectApp(chosen: AppEntry) {
        // Persist only after a successful launch so a failed choice cannot trap the HOME launcher.
        if (launchPackage(chosen.packageName)) {
            prefs.edit().putString(selectedKey, chosen.packageName).apply()
            finish()
        } else {
            Toast.makeText(this, "Could not open ${chosen.label}", Toast.LENGTH_LONG).show()
        }
    }

    private inner class AppAdapter(private val items: List<AppEntry>) : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(position: Int) = items[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val item = items[position]
            val cell = (convertView as? LinearLayout) ?: LinearLayout(this@HomeActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(10, 12, 10, 12)
                isFocusable = false
                isFocusableInTouchMode = false
                isClickable = false
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(Color.rgb(38, 45, 58))
                    cornerRadius = 14f
                }
            }
            cell.removeAllViews()
            val icon = ImageView(this@HomeActivity).apply {
                isFocusable = false
                isClickable = false
                setImageDrawable(item.icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            cell.addView(icon, LinearLayout.LayoutParams(76, 76))
            val label = TextView(this@HomeActivity).apply {
                isFocusable = false
                isClickable = false
                text = item.label
                textSize = 14f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(0, 8, 0, 0)
            }
            cell.addView(label, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
            return cell
        }
    }
}
