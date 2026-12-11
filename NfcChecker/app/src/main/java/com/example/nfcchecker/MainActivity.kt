package com.example.nfcchecker

import android.annotation.SuppressLint
import android.animation.ArgbEvaluator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.annotation.ColorInt
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.nfcchecker.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var nfcAdapter: NfcAdapter? = null
    private var lastCheckResult: String = ""
    private var currentStatusColor: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply saved font scale before super.onCreate to avoid deprecated updateConfiguration
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedScale = prefs.getFloat("font_scale", 1.0f)
        if (savedScale != 1.0f) {
            val config = Configuration(resources.configuration)
            config.fontScale = savedScale
            applyOverrideConfiguration(config)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize NFC adapter
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        // Fill device info (static, doesn't change)
        fillDeviceInfo()

        // Setup entry animations
        setupEntryAnimations()

        // Check Now Button - MAIN ACTION
        binding.btnCheckNfc.setOnClickListener {
            checkNfcStatus()
        }

        // Refresh Button
        binding.btnRefresh.setOnClickListener {
            checkNfcStatus()
        }

        // Open NFC Settings Button
        binding.btnOpenNfcSettings.setOnClickListener {
            openNfcSettings()
        }

        // Copy Report Button
        binding.btnCopyReport.setOnClickListener {
            copyReportToClipboard()
        }

    }

    private fun setupEntryAnimations() {
        // Initially hide views for animation
        binding.flStatusIndicator.alpha = 0f
        binding.flStatusIndicator.translationY = -50f
        binding.cardNfcStatus.alpha = 0f
        binding.cardNfcStatus.translationY = 50f

        // Animate status indicator first
        binding.flStatusIndicator.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator(1.2f))
            .setStartDelay(100)
            .start()

        // Animate card with slight delay
        binding.cardNfcStatus.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(700)
            .setInterpolator(OvershootInterpolator(1.1f))
            .setStartDelay(300)
            .start()
    }

    private fun fillDeviceInfo() {
        binding.tvDeviceModel.text = getString(R.string.device_model, Build.MODEL)
        binding.tvDeviceManufacturer.text = getString(R.string.device_manufacturer, Build.MANUFACTURER)
        binding.tvAndroidVersion.text = getString(R.string.android_version, Build.VERSION.RELEASE, Build.VERSION.SDK_INT)
        binding.tvApiLevel.text = getString(R.string.api_level, Build.VERSION.SDK_INT)
    }

    @SuppressLint("SetTextI18n")
    private fun checkNfcStatus() {
        // Animate button press - smooth scale down
        animateButtonPress(binding.btnCheckNfc)
        binding.btnCheckNfc.isEnabled = false
        binding.btnCheckNfc.text = getString(R.string.checking)

        // Hide result container and message during check with smooth transition
        binding.llResultContainer.animate().alpha(0f).setDuration(200).start()
        binding.tvResultMessage.animate().alpha(0f).setDuration(200).start()
        binding.tvNfcHardware.animate().alpha(1f).setDuration(200).start()

        binding.llResultContainer.visibility = View.GONE
        binding.tvResultMessage.visibility = View.GONE
        binding.tvNfcHardware.visibility = View.VISIBLE

        // Show checking state with animation - use help circle icon for unknown state
        binding.ivStatusIcon.setImageResource(R.drawable.ic_nfc_check_white)
        binding.tvNfcHardware.text = getString(R.string.checking_nfc)
        binding.tvNfcEnabled.text = ""

        // Reset card stroke and indicator to default (unknown state uses help circle)
        resetCardStroke()
        animateStatusIndicatorColor(R.color.status_unknown)

        // Small delay for visual feedback with smooth animation
        binding.btnCheckNfc.postDelayed({
            val hasHardware = nfcAdapter != null
            val isEnabled = nfcAdapter?.isEnabled == true

            // Update UI based on results
            if (hasHardware) {
                // Update status indicator color with animation
                val indicatorColor = if (isEnabled) R.color.status_enabled else R.color.status_disabled
                animateStatusIndicatorColor(indicatorColor)

                // Update card stroke color based on status (subtle indicator)
                updateCardStroke(hasHardware = true, isEnabled = isEnabled)

                // Set result icon - use new status icons
                val resultIconRes = if (isEnabled) R.drawable.ic_check_circle else R.drawable.ic_warning_circle
                binding.ivResultIcon.setImageResource(resultIconRes)

                // Show result title and message with smooth animation
                binding.tvResultTitle.text = getString(R.string.result_title_supported)
                binding.tvResultTitle.setTextColor(ContextCompat.getColor(this, R.color.primary))
                binding.llResultContainer.visibility = View.VISIBLE
                binding.llResultContainer.alpha = 0f
                binding.llResultContainer.animate().alpha(1f).setDuration(400).setStartDelay(100).start()

                binding.tvResultMessage.text = if (isEnabled) {
                    getString(R.string.result_msg_supported)
                } else {
                    getString(R.string.result_msg_enabled_but_disabled)
                }
                binding.tvResultMessage.visibility = View.VISIBLE
                binding.tvResultMessage.alpha = 0f
                binding.tvResultMessage.animate().alpha(1f).setDuration(400).setStartDelay(200).start()

                binding.tvNfcHardware.animate().alpha(0f).setDuration(200).withEndAction {
                    binding.tvNfcHardware.visibility = View.GONE
                }.start()

                binding.tvNfcEnabled.text = if (isEnabled) getString(R.string.nfc_enabled) else getString(R.string.nfc_disabled)
                binding.tvNfcEnabled.setTextColor(
                    if (isEnabled) ContextCompat.getColor(this, R.color.primary) else ContextCompat.getColor(this, R.color.warning)
                )

                // Show settings button if disabled
                binding.btnOpenNfcSettings.isEnabled = !isEnabled
            } else {
                // Update status indicator color with animation
                animateStatusIndicatorColor(R.color.status_not_supported)

                // Update card stroke for error state
                updateCardStroke(hasHardware = false, isEnabled = false)

                // Set error icon - use new status icons
                binding.ivResultIcon.setImageResource(R.drawable.ic_error_circle)

                // Show result title and message
                binding.tvResultTitle.text = getString(R.string.result_title_not_supported)
                binding.tvResultTitle.setTextColor(ContextCompat.getColor(this, R.color.error))
                binding.llResultContainer.visibility = View.VISIBLE
                binding.llResultContainer.alpha = 0f
                binding.llResultContainer.animate().alpha(1f).setDuration(400).setStartDelay(100).start()

                binding.tvResultMessage.text = getString(R.string.result_msg_not_supported)
                binding.tvResultMessage.visibility = View.VISIBLE
                binding.tvResultMessage.alpha = 0f
                binding.tvResultMessage.animate().alpha(1f).setDuration(400).setStartDelay(200).start()

                binding.tvNfcHardware.animate().alpha(0f).setDuration(200).withEndAction {
                    binding.tvNfcHardware.visibility = View.GONE
                }.start()

                binding.tvNfcEnabled.text = getString(R.string.nfc_hardware_missing)
                binding.tvNfcEnabled.setTextColor(ContextCompat.getColor(this, R.color.error))

                binding.btnOpenNfcSettings.isEnabled = false
            }

            // Pulse animation on indicator
            pulseStatusIndicator()

            // Build report for copying
            buildReport(hasHardware, isEnabled)

            // Reset button with smooth animation
            binding.btnCheckNfc.postDelayed({
                animateButtonRelease(binding.btnCheckNfc)
                binding.btnCheckNfc.isEnabled = true
                binding.btnCheckNfc.text = getString(R.string.check_now)
                binding.btnCheckNfc.setIconResource(R.drawable.ic_nfc_check)

                // Show improved "check refreshed" message using Snackbar (Material 3)
                showRefreshSnackbar()
            }, 300)
        }, CHECK_DELAY_MS)
    }

    private fun animateStatusIndicatorColor(@ColorInt colorRes: Int) {
        val targetColor = ContextCompat.getColor(this, colorRes)
        currentStatusColor = targetColor

        val indicatorView = binding.vStatusIndicator

        // Create color animation using ObjectAnimator on background color
        android.animation.ValueAnimator.ofObject(
            ArgbEvaluator(),
            getCurrentIndicatorColor(),
            targetColor
        ).apply {
            duration = 300
            addUpdateListener { animation ->
                val color = animation.animatedValue as Int
                (indicatorView.background as? GradientDrawable)?.setColor(color)
            }
            start()
        }
    }

    private fun getCurrentIndicatorColor(): Int {
        val background = binding.vStatusIndicator.background as? GradientDrawable
        return background?.color?.defaultColor ?: ContextCompat.getColor(this, R.color.status_unknown)
    }

    private fun updateCardStroke(hasHardware: Boolean, isEnabled: Boolean) {
        val strokeColor = when {
            hasHardware && isEnabled -> ContextCompat.getColor(this, R.color.primary)
            hasHardware && !isEnabled -> ContextCompat.getColor(this, R.color.warning)
            else -> ContextCompat.getColor(this, R.color.error)
        }

        val gradientDrawable = ContextCompat.getDrawable(this, R.drawable.bg_card_gradient)?.mutate() as? GradientDrawable
        gradientDrawable?.setStroke(4, strokeColor)
        binding.cardNfcStatus.background = gradientDrawable
    }

    private fun resetCardStroke() {
        val gradientDrawable = ContextCompat.getDrawable(this, R.drawable.bg_card_gradient)?.mutate() as? GradientDrawable
        gradientDrawable?.setStroke(2, ContextCompat.getColor(this, R.color.outlineVariant))
        binding.cardNfcStatus.background = gradientDrawable

        // Reset indicator to default
        val indicatorDrawable = ContextCompat.getDrawable(this, R.drawable.bg_status_indicator_default)?.mutate() as? GradientDrawable
        indicatorDrawable?.setColor(ContextCompat.getColor(this, R.color.status_unknown))
        binding.vStatusIndicator.background = indicatorDrawable
    }

    private fun animateButtonPress(button: com.google.android.material.button.MaterialButton) {
        button.animate()
            .scaleX(0.98f)
            .scaleY(0.98f)
            .setDuration(100)
            .start()
    }

    private fun animateButtonRelease(button: com.google.android.material.button.MaterialButton) {
        button.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(200)
            .setInterpolator(OvershootInterpolator(1.2f))
            .start()
    }

    private fun pulseStatusIndicator() {
        val pulseRing = binding.vStatusPulse
        pulseRing.visibility = View.VISIBLE
        pulseRing.alpha = 0.4f
        pulseRing.scaleX = 0.8f
        pulseRing.scaleY = 0.8f

        pulseRing.animate()
            .scaleX(1.5f)
            .scaleY(1.5f)
            .alpha(0f)
            .setDuration(800)
            .withEndAction {
                pulseRing.visibility = View.GONE
                pulseRing.scaleX = 0.8f
                pulseRing.scaleY = 0.8f
                pulseRing.alpha = 0.4f
            }
            .start()
    }

    private fun showRefreshSnackbar() {
        // Use Snackbar instead of Toast for modern Material 3 styling
        val snackbar = Snackbar.make(
            binding.root,
            getString(R.string.toast_refreshed_short),
            Snackbar.LENGTH_SHORT
        ).apply {
            setBackgroundTint(ContextCompat.getColor(this@MainActivity, R.color.success))
            setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.white))
            setActionTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.white))
            view.setPadding(32, 20, 32, 20)
            view.setMinimumWidth(0) // Allow wrapping
        }
        snackbar.show()
    }

    private fun openNfcSettings() {
        try {
            val intent = Intent(Settings.ACTION_NFC_SETTINGS)
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
                Toast.makeText(this, getString(R.string.toast_nfc_settings_opened), Toast.LENGTH_SHORT).show()
            } else {
                // Fallback to wireless settings
                val fallbackIntent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
                if (fallbackIntent.resolveActivity(packageManager) != null) {
                    startActivity(fallbackIntent)
                } else {
                    Toast.makeText(this, getString(R.string.toast_no_nfc_settings), Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.toast_no_nfc_settings), Toast.LENGTH_SHORT).show()
        }
    }

    private fun buildReport(hasHardware: Boolean, isEnabled: Boolean) {
        val sb = StringBuilder()
        sb.appendLine("══════════════════════")
        sb.appendLine("   تَقْرِير فَهْص NFC")
        sb.appendLine("══════════════════════")
        sb.appendLine()
        sb.appendLine("📱 معلومات الجهاز:")
        sb.appendLine("   الموديل: ${Build.MODEL}")
        sb.appendLine("   الشركة: ${Build.MANUFACTURER}")
        sb.appendLine("   أندرويد: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        sb.appendLine()
        sb.appendLine("📡 حالة NFC:")
        sb.appendLine("   العتاد: ${if (hasHardware) "مدعوم ✅" else "غير مدعوم ❌"}")
        sb.appendLine("   الحالة: ${if (hasHardware) if (isEnabled) "مفعل ✅" else "معطل ⚠️" else "غير متاح ❌"}")
        sb.appendLine()
        sb.appendLine("🇮🇶 مبادرة وطن - كاشف NFC v1.0.0")
        sb.appendLine("══════════════════════")

        lastCheckResult = sb.toString()
    }

    private fun copyReportToClipboard() {
        if (lastCheckResult.isBlank()) {
            checkNfcStatus()
            // Wait a bit then copy
            binding.btnCopyReport.postDelayed({
                copyToClipboard()
            }, CHECK_DELAY_MS + 100)
        } else {
            copyToClipboard()
        }
    }

    private fun copyToClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("NFC Report", lastCheckResult)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(
            this,
            if (clipboard.hasPrimaryClip()) R.string.report_copied else R.string.report_copy_failed,
            Toast.LENGTH_SHORT
        ).show()
    }

    companion object {
        const val CHECK_DELAY_MS = 600L
    }
}