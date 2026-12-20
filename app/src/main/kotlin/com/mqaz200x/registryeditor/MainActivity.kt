package com.mqaz200x.registryeditor

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.ArrayList

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(8, 17, 31)
    private val panelColor = Color.rgb(17, 29, 47)
    private val mutedColor = Color.rgb(151, 167, 190)
    private val accentColor = Color.rgb(66, 165, 245)
    private lateinit var permissionStatus: TextView
    private lateinit var keyInput: EditText
    private lateinit var valueInput: EditText
    private lateinit var recentContainer: LinearLayout
    private val recentKeys = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        buildScreen()
        loadRecentKeys()
        renderRecentKeys()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatus()
    }

    private fun buildScreen() {
        val scrollView = ScrollView(this)
        scrollView.setBackgroundColor(backgroundColor)
        scrollView.isFillViewport = true
        scrollView.setOnApplyWindowInsetsListener(object : View.OnApplyWindowInsetsListener {
            override fun onApplyWindowInsets(view: View, insets: WindowInsets): WindowInsets {
                scrollView.setPadding(
                    dp(22) + insets.systemWindowInsetLeft,
                    dp(28) + insets.systemWindowInsetTop,
                    dp(22) + insets.systemWindowInsetRight,
                    dp(30) + insets.systemWindowInsetBottom
                )
                return insets
            }
        })

        val page = LinearLayout(this)
        page.orientation = LinearLayout.VERTICAL
        scrollView.addView(
            page,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val brand = TextView(this)
        brand.text = "CÔNG CỤ HỆ THỐNG   /   ANDROID"
        brand.setTextColor(accentColor)
        brand.textSize = 12f
        brand.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        page.addView(brand)

        val title = TextView(this)
        title.text = "Registry Editor"
        title.setTextColor(Color.WHITE)
        title.textSize = 30f
        title.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        val titleParams = marginParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            0,
            7,
            0,
            2
        )
        page.addView(title, titleParams)

        val edition = TextView(this)
        edition.text = "MAX VIP  ·  CÀI ĐẶT HỆ THỐNG"
        edition.setTextColor(mutedColor)
        edition.textSize = 13f
        page.addView(edition, marginParams(-1, -2, 0, 0, 0, 20))

        val permissionPanel = LinearLayout(this)
        permissionPanel.orientation = LinearLayout.VERTICAL
        permissionPanel.setPadding(dp(16), dp(14), dp(16), dp(14))
        permissionPanel.background = roundedBackground(panelColor, 14)

        val permissionTitle = TextView(this)
        permissionTitle.text = "QUYỀN GHI"
        permissionTitle.setTextColor(mutedColor)
        permissionTitle.textSize = 11f
        permissionTitle.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        permissionPanel.addView(permissionTitle)

        permissionStatus = TextView(this)
        permissionStatus.textSize = 14f
        permissionPanel.addView(permissionStatus, marginParams(-1, -2, 0, 6, 0, 0))

        val permissionButton = makeButton("Cấp quyền chỉnh sửa cài đặt", false)
        permissionPanel.addView(permissionButton, marginParams(-1, -2, 0, 8, 0, 0))
        permissionButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                openWriteAccessSettings()
            }
        })
        page.addView(permissionPanel, marginParams(-1, -2, 0, 0, 0, 24))

        addSectionLabel(page, "KHÓA CÀI ĐẶT")
        keyInput = EditText(this)
        keyInput.setSingleLine(true)
        keyInput.textSize = 15f
        keyInput.setTextColor(Color.WHITE)
        keyInput.setHintTextColor(mutedColor)
        keyInput.hint = "Ví dụ: screen_brightness"
        keyInput.typeface = Typeface.MONOSPACE
        keyInput.setPadding(dp(14), dp(11), dp(14), dp(11))
        keyInput.background = roundedBackground(panelColor, 10)
        page.addView(keyInput, marginParams(-1, -2, 0, 8, 0, 18))

        addSectionLabel(page, "GIÁ TRỊ")
        valueInput = EditText(this)
        valueInput.textSize = 15f
        valueInput.setTextColor(Color.WHITE)
        valueInput.setHintTextColor(mutedColor)
        valueInput.hint = "Nhập giá trị muốn ghi"
        valueInput.gravity = Gravity.TOP or Gravity.START
        valueInput.minLines = 3
        valueInput.maxLines = 8
        valueInput.setPadding(dp(14), dp(12), dp(14), dp(12))
        valueInput.background = roundedBackground(panelColor, 10)
        page.addView(valueInput, marginParams(-1, -2, 0, 8, 0, 18))

        val readButton = makeButton("Đọc giá trị hiện tại", false)
        page.addView(readButton, marginParams(-1, -2, 0, 0, 0, 10))
        readButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                readSetting()
            }
        })

        val writeButton = makeButton("Ghi giá trị", true)
        page.addView(writeButton, marginParams(-1, -2, 0, 0, 0, 10))
        writeButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                confirmWrite()
            }
        })

        val deleteButton = makeButton("Xóa cài đặt", false)
        page.addView(deleteButton, marginParams(-1, -2, 0, 0, 0, 22))
        deleteButton.setTextColor(Color.rgb(255, 138, 128))
        deleteButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(view: View) {
                confirmDelete()
            }
        })

        val notice = TextView(this)
        notice.text =
            "Android không có registry như Windows. Ứng dụng chỉ chỉnh sửa Settings.System; thiết bị có thể bảo vệ một số khóa."
        notice.setTextColor(mutedColor)
        notice.textSize = 12f
        notice.setLineSpacing(dp(3).toFloat(), 1f)
        page.addView(notice, marginParams(-1, -2, 0, 0, 0, 22))

        val recentHeading = TextView(this)
        recentHeading.text = "KHÓA GẦN ĐÂY"
        recentHeading.setTextColor(mutedColor)
        recentHeading.textSize = 11f
        recentHeading.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        page.addView(recentHeading, marginParams(-1, -2, 0, 0, 0, 8))

        recentContainer = LinearLayout(this)
        recentContainer.orientation = LinearLayout.VERTICAL
        page.addView(recentContainer, ViewGroup.LayoutParams(-1, -2))

        setContentView(scrollView)
    }

    private fun addSectionLabel(parent: LinearLayout, text: String) {
        val label = TextView(this)
        label.text = text
        label.setTextColor(mutedColor)
        label.textSize = 11f
        label.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        parent.addView(label, marginParams(-1, -2, 0, 0, 0, 7))
    }

    private fun makeButton(text: String, primary: Boolean): Button {
        val button = Button(this)
        button.text = text
        button.textSize = 14f
        button.isAllCaps = false
        button.minHeight = dp(48)
        button.setPadding(dp(12), dp(8), dp(12), dp(8))
        button.setTextColor(if (primary) Color.WHITE else Color.rgb(210, 224, 242))
        button.background = roundedBackground(
            if (primary) Color.rgb(21, 101, 192) else Color.rgb(27, 43, 64),
            10
        )
        return button
    }

    private fun updatePermissionStatus() {
        if (!::permissionStatus.isInitialized) {
            return
        }
        if (Settings.System.canWrite(this)) {
            permissionStatus.text = "Đã cấp · có thể chỉnh sửa cài đặt hệ thống"
            permissionStatus.setTextColor(Color.rgb(129, 199, 132))
        } else {
            permissionStatus.text = "Chưa cấp · vẫn có thể đọc cài đặt"
            permissionStatus.setTextColor(Color.rgb(255, 213, 79))
        }
    }

    private fun openWriteAccessSettings() {
        if (Settings.System.canWrite(this)) {
            showMessage("Quyền ghi đã được cấp.")
            return
        }
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun readSetting() {
        val key = validatedKey() ?: return
        try {
            val value = Settings.System.getString(contentResolver, key)
            if (value == null) {
                valueInput.setText("")
                showMessage("Không tìm thấy giá trị cho \"$key\".")
            } else {
                valueInput.setText(value)
                showMessage("Đã đọc giá trị.")
            }
        } catch (exception: SecurityException) {
            showMessage("Android từ chối quyền đọc cài đặt này.")
        }
    }

    private fun confirmWrite() {
        val key = validatedKey() ?: return
        if (!Settings.System.canWrite(this)) {
            showMessage("Hãy cấp quyền chỉnh sửa cài đặt trước khi ghi.")
            openWriteAccessSettings()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Ghi cài đặt hệ thống?")
            .setMessage("Đổi \"$key\" thành giá trị đang hiển thị?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Ghi", object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    writeSetting(key, valueInput.text.toString())
                }
            })
            .show()
    }

    private fun writeSetting(key: String, value: String) {
        try {
            if (Settings.System.putString(contentResolver, key, value)) {
                rememberKey(key)
                showMessage("Đã lưu cài đặt.")
            } else {
                showMessage("Android không thể lưu cài đặt này.")
            }
        } catch (exception: SecurityException) {
            showMessage("Quyền ghi bị từ chối. Hãy kiểm tra quyền hệ thống.")
        }
    }

    private fun confirmDelete() {
        val key = validatedKey() ?: return
        if (!Settings.System.canWrite(this)) {
            showMessage("Hãy cấp quyền chỉnh sửa cài đặt trước khi xóa.")
            openWriteAccessSettings()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Xóa cài đặt hệ thống?")
            .setMessage("Xóa \"$key\" khỏi cài đặt Android? Thao tác này có thể ảnh hưởng đến thiết bị.")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa", object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface, which: Int) {
                    deleteSetting(key)
                }
            })
            .show()
    }

    private fun deleteSetting(key: String) {
        try {
            val removed = contentResolver.delete(Settings.System.getUriFor(key), null, null)
            if (removed > 0) {
                recentKeys.remove(key)
                saveRecentKeys()
                renderRecentKeys()
                showMessage("Đã xóa cài đặt.")
            } else {
                showMessage("Không xóa được. Khóa có thể không tồn tại hoặc đang được bảo vệ.")
            }
        } catch (exception: SecurityException) {
            showMessage("Quyền ghi bị từ chối. Hãy kiểm tra quyền hệ thống.")
        }
    }

    private fun validatedKey(): String? {
        val key = keyInput.text.toString().trim()
        if (key.isEmpty()) {
            showMessage("Hãy nhập khóa cài đặt.")
            return null
        }
        if (!key.matches(Regex("[A-Za-z0-9_.-]+"))) {
            showMessage("Khóa chỉ được chứa chữ cái, chữ số, dấu chấm, gạch dưới và gạch nối.")
            return null
        }
        return key
    }

    private fun rememberKey(key: String) {
        recentKeys.remove(key)
        recentKeys.add(0, key)
        while (recentKeys.size > 12) {
            recentKeys.removeAt(recentKeys.size - 1)
        }
        saveRecentKeys()
        renderRecentKeys()
    }

    private fun loadRecentKeys() {
        val storedKeys = getSharedPreferences("registry_editor", MODE_PRIVATE)
            .getString("recent_keys", "")
        if (!storedKeys.isNullOrEmpty()) {
            val keys = storedKeys.split('\n')
            for (key in keys) {
                if (key.isNotEmpty() && !recentKeys.contains(key)) {
                    recentKeys.add(key)
                }
            }
        }
    }

    private fun saveRecentKeys() {
        getSharedPreferences("registry_editor", MODE_PRIVATE)
            .edit()
            .putString("recent_keys", recentKeys.joinToString("\n"))
            .apply()
    }

    private fun renderRecentKeys() {
        if (!::recentContainer.isInitialized) {
            return
        }
        recentContainer.removeAllViews()
        if (recentKeys.isEmpty()) {
            val empty = TextView(this)
            empty.text = "Khóa sẽ xuất hiện ở đây sau khi ghi thành công."
            empty.setTextColor(mutedColor)
            empty.textSize = 13f
            recentContainer.addView(empty)
            return
        }
        for (key in recentKeys) {
            val item = TextView(this)
            item.text = key
            item.textSize = 14f
            item.setTextColor(Color.rgb(210, 224, 242))
            item.typeface = Typeface.MONOSPACE
            item.setPadding(dp(14), dp(12), dp(14), dp(12))
            item.background = roundedBackground(panelColor, 8)
            item.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    keyInput.setText(key)
                    readSetting()
                }
            })
            recentContainer.addView(item, marginParams(-1, -2, 0, 0, 0, 6))
        }
    }

    private fun roundedBackground(color: Int, radiusDp: Int): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.setColor(color)
        drawable.cornerRadius = dp(radiusDp).toFloat()
        return drawable
    }

    private fun marginParams(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): LinearLayout.LayoutParams {
        val params = LinearLayout.LayoutParams(width, height)
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom))
        return params
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
