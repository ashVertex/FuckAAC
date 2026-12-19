package app.fuckaac

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothCodecConfig
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast

@SuppressLint("MissingPermission")
class SettingsActivity : Activity() {
    companion object {
        /** Dirección de unos auriculares que hay que vincular al abrir desde el aviso. */
        const val EXTRA_LINK = "link"
        private const val GITHUB_URL = "https://github.com/ashVertex"
    }

    private lateinit var devices: LinearLayout
    private var lastSupport: CodecSwitcher.Support? = null

    /** Lo que se muestra de cada auricular conectado. */
    private data class Row(val device: BluetoothDevice, val linked: Boolean, val codec: Int?)

    private val bluetoothChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)
        devices = findViewById(R.id.devices)
        findViewById<View>(R.id.back).setOnClickListener { finish() }
        findViewById<Button>(R.id.add).setOnClickListener { chooseHeadphones() }
        findViewById<Button>(R.id.battery_fix).setOnClickListener {
            askBatteryExemption(this, always = true)
        }
        buildCodecList(null)
        buildHaptics()
        findViewById<Button>(R.id.credits).setOnClickListener { showCredits() }
        handleLinkRequest(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLinkRequest(intent)
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(
            bluetoothChanges,
            IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED),
            RECEIVER_EXPORTED,
        )
    }

    override fun onResume() {
        super.onResume()
        refresh()
        val unrestricted = isBatteryUnrestricted(this)
        findViewById<TextView>(R.id.battery).setText(
            if (unrestricted) R.string.battery_ok else R.string.battery_restricted
        )
        findViewById<View>(R.id.battery_fix).visibility =
            if (unrestricted) View.GONE else View.VISIBLE
    }

    override fun onStop() {
        unregisterReceiver(bluetoothChanges)
        super.onStop()
    }

    /** Lista de códecs: los que no admiten el móvil o los auriculares salen en gris. */
    private fun buildCodecList(support: CodecSwitcher.Support?) {
        val group = findViewById<RadioGroup>(R.id.codecs)
        group.setOnCheckedChangeListener(null)
        group.removeAllViews()
        val current = Settings.codec(this)
        val extra = support?.phone.orEmpty() - Settings.KNOWN_CODECS.toSet() -
            BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC
        for (codec in Settings.KNOWN_CODECS + extra.sorted()) {
            val reason = when {
                support?.phone != null && codec !in support.phone -> getString(R.string.no_phone)
                support?.headphones != null && codec !in support.headphones ->
                    getString(R.string.no_headphones)
                else -> null
            }
            group.addView(
                option(codecName(codec), reason, enabled = reason == null && hasHeadphones(support)).apply {
                    tag = codec
                    isChecked = codec == current
                }
            )
        }
        group.setOnCheckedChangeListener { g, checkedId ->
            val codec = g.findViewById<View>(checkedId)?.tag as? Int
            if (codec == null || codec == Settings.codec(this)) return@setOnCheckedChangeListener
            Settings.setCodec(this, codec)
            showLdacSection(support)
            applyAndRefresh()
        }
        showLdacSection(support)
    }

    /** Opción de una lista: título y, debajo, una línea más pequeña. Desactivada, sale en gris. */
    /** Sin auriculares conectados y vinculados no se puede elegir nada: no habría a qué aplicarlo. */
    private fun hasHeadphones(support: CodecSwitcher.Support?) = support?.headphones != null

    private fun option(title: String, detail: String?, enabled: Boolean = true) =
        RadioButton(this).apply {
            id = View.generateViewId()
            text = SpannableStringBuilder(title).apply {
                if (detail != null) {
                    append("\n")
                    val start = length
                    append(detail)
                    setSpan(RelativeSizeSpan(0.8f), start, length, 0)
                    setSpan(
                        ForegroundColorSpan(getColor(R.color.text_muted)),
                        start, length, 0,
                    )
                }
            }
            textSize = 17f
            setTextColor(getColor(R.color.text))
            buttonTintList = getColorStateList(R.color.radio)
            minHeight = dp(56)
            setPadding(dp(8), dp(8), 0, dp(8))
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.4f
        }

    private fun showLdacSection(support: CodecSwitcher.Support?) {
        val ldac = Settings.codec(this) == BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC
        findViewById<View>(R.id.ldac_section).visibility = if (ldac) View.VISIBLE else View.GONE
        if (!ldac) return
        val presets = findViewById<RadioGroup>(R.id.ldac_presets)
        presets.setOnCheckedChangeListener(null)
        presets.removeAllViews()
        val chosen = Settings.ldacPreset(this)
        val entries = listOf(
            LdacPreset.AUTO to (R.string.ldac_auto to null),
            LdacPreset.FIDELITY to (R.string.ldac_fidelity to R.string.ldac_fidelity_desc),
            LdacPreset.HIRES to (R.string.ldac_hires to R.string.ldac_hires_desc),
            LdacPreset.CUSTOM to (R.string.ldac_custom to null),
        )
        for ((preset, texts) in entries) {
            presets.addView(
                option(
                    getString(texts.first),
                    texts.second?.let(::getString),
                    enabled = hasHeadphones(support),
                ).apply {
                    tag = preset
                    isChecked = preset == chosen
                }
            )
        }
        presets.setOnCheckedChangeListener { g, checkedId ->
            val preset = g.findViewById<View>(checkedId)?.tag as? LdacPreset
                ?: return@setOnCheckedChangeListener
            Settings.setLdacPreset(this, preset)
            showLdacCustom(support)
            applyAndRefresh()
        }
        showLdacCustom(support)
    }

    /** Filas de frecuencia, bits y calidad; solo con el preajuste «Personalizado». */
    private fun showLdacCustom(support: CodecSwitcher.Support?) {
        val container = findViewById<LinearLayout>(R.id.ldac_custom)
        val custom = Settings.ldacPreset(this) == LdacPreset.CUSTOM
        container.visibility = if (custom) View.VISIBLE else View.GONE
        if (!custom) return
        container.removeAllViews()
        val config = Settings.ldacCustom(this)
        val capability = support?.ldac
        // Solo los valores que admiten los auriculares conectados; sin auriculares, todos.
        val rates = Ldac.SAMPLE_RATES.filter { capability == null || it and capability.sampleRate != 0 }
        val bits = Ldac.BITS.filter { capability == null || it and capability.bitsPerSample != 0 }

        container.addView(
            pickerRow(R.string.ldac_rate, Ldac.rateName(config.sampleRate),
                listOf(0) + rates, Ldac::rateName) {
                Settings.setLdacCustom(this, config.copy(sampleRate = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
        container.addView(
            pickerRow(R.string.ldac_bits, Ldac.bitsName(config.bitsPerSample),
                listOf(0) + bits, Ldac::bitsName) {
                Settings.setLdacCustom(this, config.copy(bitsPerSample = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
        container.addView(
            pickerRow(R.string.ldac_quality, Ldac.qualityName(config.quality, config.sampleRate),
                listOf(0) + Ldac.QUALITIES.toList(), { Ldac.qualityName(it, config.sampleRate) }) {
                Settings.setLdacCustom(this, config.copy(quality = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
    }

    private fun pickerRow(
        title: Int,
        value: String,
        choices: List<Int>,
        name: (Int) -> String,
        enabled: Boolean = hasHeadphones(lastSupport),
        onPick: (Int) -> Unit,
    ): LinearLayout = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(60)
        isClickable = true
        isEnabled = enabled
        alpha = if (isEnabled) 1f else 0.4f
        isFocusable = true
        background = getDrawable(TypedValue().also {
            theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true)
        }.resourceId)
        addView(
            label(getString(title)),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
        )
        addView(label(value).apply {
            setTextColor(getColor(R.color.killed))
            setPadding(dp(16), 0, 0, 0)
        })
        setOnClickListener {
            AlertDialog.Builder(this@SettingsActivity)
                .setTitle(title)
                .setItems(choices.map(name).toTypedArray()) { _, i ->
                    onPick(choices[i])
                }
                .show()
        }
    }

    private fun applyAndRefresh() {
        if (Settings.isEnabled(this)) CodecSwitcher.applyToConnected(this) { refresh() }
    }

    /** Vibración en una sola fila: al tocarla se elige el nivel en un diálogo. */
    private fun buildHaptics() {
        val container = findViewById<LinearLayout>(R.id.haptics)
        container.removeAllViews()
        container.addView(
            pickerRow(
                R.string.haptics_title,
                getString(Haptics.name(Settings.haptics(this))),
                Haptics.LEVELS.toList(),
                { getString(Haptics.name(it)) },
                enabled = true,
            ) { level ->
                Settings.setHaptics(this, level)
                Haptics.play(this, turningOn = true, level = level) // para notar cómo queda
                buildHaptics()
            }
        )
    }

    private fun showCredits() {
        val view = layoutInflater.inflate(R.layout.dialog_credits, null)
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        view.findViewById<TextView>(R.id.credits_title).text =
            getString(R.string.credits_title, version)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        view.findViewById<Button>(R.id.github).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
            dialog.dismiss()
        }
        // El fondo redondeado lo pone la propia vista; sin el rectángulo del diálogo.
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun hasPermission() =
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    /** Muestra los auriculares conectados, su códec y qué códecs se pueden elegir. */
    private fun refresh() {
        if (!hasPermission()) return showMessage(getString(R.string.need_permission))
        if (!CodecSwitcher.isSupported) return showMessage(getString(R.string.unsupported))
        val app = applicationContext
        CodecSwitcher.worker.execute {
            val result = try {
                CodecSwitcher.withA2dp(app) { a2dp ->
                    val rows = a2dp.connectedDevices.map { device ->
                        val linked = CodecSwitcher.isLinked(app, device)
                        val codec = if (linked) CodecSwitcher.currentCodec(a2dp, device) else null
                        Row(device, linked, codec)
                    }
                    rows to CodecSwitcher.support(app, a2dp)
                }
            } catch (e: RuntimeException) {
                Log.e(TAG, "Error al consultar Bluetooth", e)
                null
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                lastSupport = result?.second
                buildCodecList(lastSupport)
                showDevices(result?.first.orEmpty())
            }
        }
    }

    private fun showMessage(text: String) {
        devices.removeAllViews()
        devices.addView(label(text, muted = true).apply { setPadding(0, dp(14), 0, dp(14)) })
    }

    private fun showDevices(rows: List<Row>) {
        if (rows.isEmpty()) return showMessage(getString(R.string.none_connected))
        devices.removeAllViews()
        for (row in rows) {
            val name = row.device.name ?: row.device.address
            val line = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(60)
            }
            line.addView(
                label(name),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
            )
            if (row.linked) {
                val codec = row.codec?.let(::codecName) ?: getString(R.string.codec_unknown)
                line.addView(
                    label(codec).apply {
                        setTypeface(typeface, Typeface.BOLD)
                        setTextColor(getColor(R.color.killed))
                    }
                )
            } else {
                line.addView(
                    Button(this, null, 0, android.R.style.Widget_DeviceDefault_Button_Borderless)
                        .apply {
                            text = getString(R.string.link)
                            isAllCaps = false
                            setTextColor(getColor(R.color.killed))
                            setTypeface(typeface, Typeface.BOLD)
                            contentDescription = "${getString(R.string.link)} $name"
                            setOnClickListener { link(row.device) }
                        }
                )
            }
            devices.addView(line)
        }
    }

    private fun label(value: String, muted: Boolean = false) = TextView(this).apply {
        text = value
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        setTextColor(getColor(if (muted) R.color.text_muted else R.color.text))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun handleLinkRequest(intent: Intent) {
        val address = intent.getStringExtra(EXTRA_LINK) ?: return
        intent.removeExtra(EXTRA_LINK)
        if (!hasPermission()) return
        val device = getSystemService(BluetoothManager::class.java).adapter
            ?.getRemoteDevice(address) ?: return
        if (!CodecSwitcher.isLinked(this, device)) link(device)
    }

    private fun chooseHeadphones() {
        if (!hasPermission()) return showMessage(getString(R.string.need_permission))
        val candidates = getSystemService(BluetoothManager::class.java).adapter
            ?.bondedDevices.orEmpty()
            .filter {
                it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.AUDIO_VIDEO &&
                    !CodecSwitcher.isLinked(this, it)
            }
            .sortedBy { it.name }
        if (candidates.isEmpty()) return toast(getString(R.string.nothing_to_add))
        AlertDialog.Builder(this)
            .setTitle(R.string.add)
            .setItems(candidates.map { it.name ?: it.address }.toTypedArray()) { _, i ->
                link(candidates[i])
            }
            .show()
    }

    /** Pide a Android que vincule [device] con la app, lo que autoriza a cambiar su códec. */
    private fun link(device: BluetoothDevice) {
        val request = AssociationRequest.Builder()
            .addDeviceFilter(BluetoothDeviceFilter.Builder().setAddress(device.address).build())
            .setSingleDevice(true)
            .build()
        getSystemService(CompanionDeviceManager::class.java).associate(
            request,
            mainExecutor,
            object : CompanionDeviceManager.Callback() {
                override fun onAssociationPending(intentSender: IntentSender) {
                    startIntentSenderForResult(intentSender, 0, null, 0, 0, 0)
                }

                override fun onAssociationCreated(associationInfo: AssociationInfo) {
                    Log.i(TAG, "Vinculados: ${device.name}")
                    Notifier.cancel(applicationContext, device)
                    if (Settings.isEnabled(this@SettingsActivity)) {
                        CodecSwitcher.applyToConnected(this@SettingsActivity) { refresh() }
                    } else {
                        refresh()
                    }
                }

                override fun onFailure(error: CharSequence?) {
                    Log.w(TAG, "Vinculación fallida: $error")
                    toast(getString(R.string.link_failed, error ?: "?"))
                }
            },
        )
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}
