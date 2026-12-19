package app.fuckaac

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageButton
import android.widget.TextView

/** Pantalla principal: solo el botón de encendido y el códec que se fuerza. */
class MainActivity : Activity() {
    private lateinit var power: ImageButton
    private lateinit var glow: View
    private lateinit var wave: View
    private lateinit var headline: TextView
    private lateinit var subtitle: TextView
    private var breathing: ObjectAnimator? = null
    private var accent: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        accent = Accent.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        power = findViewById(R.id.power)
        glow = findViewById(R.id.glow)
        wave = findViewById(R.id.wave)
        headline = findViewById(R.id.headline)
        subtitle = findViewById(R.id.subtitle)

        power.setOnClickListener { toggle() }
        findViewById<ImageButton>(R.id.settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        if (savedInstanceState == null) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.POST_NOTIFICATIONS,
                ),
                0,
            )
        }
    }

    // Al volver de los ajustes puede haber cambiado el códec elegido.
    override fun onResume() {
        super.onResume()
        // Si se ha cambiado el color de acento en los ajustes, se vuelve a pintar todo.
        if (accent != Accent.current(this).key) return recreate()
        showState(Settings.isEnabled(this))
        glow.alpha = if (Settings.isEnabled(this)) 1f else 0f
        updateBreathing()
    }

    override fun onPause() {
        breathing?.cancel()
        breathing = null
        super.onPause()
    }

    private fun toggle() {
        val enabled = !Settings.isEnabled(this)
        Settings.setEnabled(this, enabled)
        Haptics.play(this, turningOn = enabled)
        animateToggle(enabled)
        if (enabled) {
            askBatteryExemption(this)
            CodecSwitcher.applyToConnected(this)
        }
    }

    /** Hundir y rebotar el botón, lanzar una onda al encender y cambiar el texto con un fundido. */
    private fun animateToggle(enabled: Boolean) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            showState(enabled)
            glow.alpha = if (enabled) 1f else 0f
            return
        }
        power.animate().cancel()
        power.animate()
            .scaleX(0.86f).scaleY(0.86f)
            .setDuration(90)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                showButton(enabled)
                power.animate()
                    .scaleX(1f).scaleY(1f)
                    .setDuration(420)
                    .setInterpolator(OvershootInterpolator(3f))
                    .start()
            }
            .start()

        if (enabled) {
            wave.apply {
                animate().cancel()
                scaleX = 1f; scaleY = 1f; alpha = 0.9f
                animate().scaleX(1.55f).scaleY(1.55f).alpha(0f)
                    .setDuration(700).setInterpolator(DecelerateInterpolator(1.6f)).start()
            }
        }
        glow.animate().alpha(if (enabled) 1f else 0f).setDuration(320).start()

        val shift = 10 * resources.displayMetrics.density
        headline.animate().cancel()
        headline.animate().alpha(0f).translationY(-shift).setDuration(120)
            .withEndAction {
                showText(enabled)
                headline.translationY = shift
                headline.animate().alpha(1f).translationY(0f).setDuration(260)
                    .setInterpolator(DecelerateInterpolator()).start()
            }
            .start()
        updateBreathing()
    }

    /** Mientras está encendido, el halo «respira» despacio. */
    private fun updateBreathing() {
        breathing?.cancel()
        breathing = null
        glow.scaleX = 1f
        glow.scaleY = 1f
        if (!Settings.isEnabled(this) || !ValueAnimator.areAnimatorsEnabled()) return
        breathing = ObjectAnimator.ofPropertyValuesHolder(
            glow,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.07f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.07f),
        ).apply {
            duration = 1800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
    }

    private fun showState(enabled: Boolean) {
        showButton(enabled)
        showText(enabled)
    }

    private fun showButton(enabled: Boolean) {
        power.setBackgroundResource(if (enabled) R.drawable.power_on else R.drawable.power_off)
        power.imageTintList = if (enabled) null else getColorStateList(R.color.text_muted)
        power.contentDescription = getString(if (enabled) R.string.power_on else R.string.power_off)
    }

    private fun showText(enabled: Boolean) {
        headline.setText(if (enabled) R.string.killed else R.string.alive)
        headline.setTextColor(if (enabled) Accent.color(this) else getColor(R.color.text_muted))
        subtitle.text = getString(R.string.forcing, codecName(Settings.codec(this)))
        // Oculto pero ocupando su sitio, para que el botón no salte al encender y apagar.
        subtitle.visibility = if (enabled) View.VISIBLE else View.INVISIBLE
    }
}

/** Pide que Android no duerma la app, para que reciba siempre el aviso de conexión. */
fun askBatteryExemption(activity: Activity, always: Boolean = false) {
    if (isBatteryUnrestricted(activity)) return
    if (!always && !Settings.firstBatteryAsk(activity)) return
    @SuppressLint("BatteryLife")
    val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
        .setData(Uri.parse("package:${activity.packageName}"))
    activity.startActivity(intent)
}

fun isBatteryUnrestricted(activity: Activity): Boolean =
    activity.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(activity.packageName)
