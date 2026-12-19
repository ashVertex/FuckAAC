package app.fuckaac

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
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
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.text.Editable
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

@SuppressLint("MissingPermission")
class SettingsActivity : Activity() {
    companion object {
        /** Dirección de unos auriculares que hay que vincular al abrir desde el aviso. */
        const val EXTRA_LINK = "link"
        private const val GITHUB_URL = "https://github.com/ashVertex/FuckAAC"
        private const val AUTHOR = "ashVertex"
        private const val KEY_SCROLL = "scroll"

        /** Lo que usa la app y su licencia, por apartados. */
        private val THIRD_PARTY = listOf(
            R.string.tp_languages to listOf(
                "Kotlin" to "JetBrains · Apache 2.0",
                "XML" to "W3C",
            ),
            R.string.tp_fonts to listOf(
                "Space Grotesk" to "Florian Karsten · SIL Open Font License 1.1",
            ),
            R.string.tp_libraries to listOf(
                "Kotlin Standard Library" to "JetBrains · Apache 2.0",
                "Android SDK (AOSP)" to "Google · Apache 2.0",
                "Android Gradle Plugin" to "Google · Apache 2.0",
                "Gradle" to "Gradle Inc. · Apache 2.0",
            ),
        )
    }

    private lateinit var devices: LinearLayout
    private lateinit var scroll: ScrollView

    /** Desplazamiento que había antes de volver a crear la pantalla (al cambiar el color), o -1. */
    private var pendingScroll = -1
    private var lastSupport: CodecSwitcher.Support? = null

    /**
     * Una fila de «Auriculares»: los vinculados (conectados o no) y los conectados sin vincular.
     * [association] es el id de la vinculación con CompanionDeviceManager, o null si no hay.
     */
    private data class Row(
        val device: BluetoothDevice,
        val association: Int?,
        val connected: Boolean,
        val codec: Int?,
    ) {
        val linked get() = association != null
    }

    // Un cambio de códec llega a veces en varios avisos seguidos: se espera un poco y se refresca una vez.
    private val delayedRefresh = Runnable { refresh() }

    private val bluetoothChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            devices.removeCallbacks(delayedRefresh)
            devices.postDelayed(delayedRefresh, 300)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        DayNight.apply(this)
        Accent.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings)
        devices = findViewById(R.id.devices)
        scroll = findViewById(R.id.scroll)
        pendingScroll = savedInstanceState?.getInt(KEY_SCROLL, -1) ?: -1
        findViewById<View>(R.id.back).setOnClickListener { finish() }
        findViewById<Button>(R.id.add).setOnClickListener { chooseHeadphones() }
        findViewById<Button>(R.id.battery_fix).setOnClickListener {
            askBatteryExemption(this, always = true)
        }
        buildCodecList(null)
        buildAppSettings()
        findViewById<Button>(R.id.credits).setOnClickListener { showCredits() }
        handleLinkRequest(intent)
        restoreScroll()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SCROLL, scroll.scrollY)
    }

    /**
     * Vuelve a donde estaba. Se repite cuando llegan los datos de Bluetooth, que alargan la
     * pantalla: antes, el desplazamiento quedaría recortado.
     */
    private fun restoreScroll(done: Boolean = false) {
        val y = pendingScroll
        if (y < 0) return
        if (done) pendingScroll = -1
        scroll.post { scroll.scrollTo(0, y) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLinkRequest(intent)
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(
            bluetoothChanges,
            IntentFilter().apply {
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
                // También cuando el códec cambia por otro lado, como las opciones de desarrollador.
                addAction(ACTION_CODEC_CHANGED)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            },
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
        devices.removeCallbacks(delayedRefresh)
        unregisterReceiver(bluetoothChanges)
        super.onStop()
    }

    /** Lista de códecs: los que no admiten el móvil o los auriculares salen en gris. */
    private fun buildCodecList(support: CodecSwitcher.Support?) {
        val group = findViewById<RadioGroup>(R.id.codecs)
        group.setOnCheckedChangeListener(null)
        group.removeAllViews()
        val current = Settings.codec(this)
        val aac = BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC
        val extra = support?.phone.orEmpty() - Settings.KNOWN_CODECS.toSet() - aac
        buildHideSwitch(support)
        for (codec in Settings.KNOWN_CODECS + extra.sorted() + aac) {
            val reason = when {
                support?.phone != null && codec !in support.phone -> getString(R.string.no_phone)
                support?.headphones != null && codec !in support.headphones ->
                    getString(R.string.no_headphones)
                else -> null
            }
            // El elegido se queda aunque no se admita, para que se vea qué está marcado.
            if (reason != null && Settings.hideUnsupported(this) && codec != current) continue
            // AAC, separado del resto y con su pregunta debajo.
            if (codec == aac) group.addView(divider())
            val detail = reason ?: if (codec == aac) getString(R.string.aac_really) else null
            group.addView(
                option(codecName(codec), detail, enabled = reason == null && hasHeadphones(support)).apply {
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

    /** Interruptor «Ocultar los códecs que no admite el móvil», debajo de la lista. */
    private fun buildHideSwitch(support: CodecSwitcher.Support?) {
        val card = findViewById<LinearLayout>(R.id.hide_unsupported_card)
        card.removeAllViews()
        card.addView(
            accentSwitch(getString(R.string.hide_unsupported), Settings.hideUnsupported(this)) { checked ->
                Settings.setHideUnsupported(this, checked)
                buildCodecList(support)
            }
        )
    }

    /** Interruptor con el color de acento. */
    private fun accentSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) =
        Switch(this).apply {
            text = title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(getColor(R.color.text))
            minHeight = dp(60)
            isChecked = checked
            val accent = Accent.color(this@SettingsActivity)
            thumbTintList = Accent.checked(this@SettingsActivity, accent, getColor(R.color.text_muted))
            trackTintList = Accent.checked(
                this@SettingsActivity, accent and 0x00FFFFFF or 0x66000000, getColor(R.color.outline),
            )
            setOnCheckedChangeListener { _, value -> onChange(value) }
        }

    /** Opción de una lista: título y, debajo, una línea más pequeña. Desactivada, sale en gris. */
    /** Línea fina que separa AAC del resto de códecs. */
    private fun divider() = View(this).apply {
        layoutParams = RadioGroup.LayoutParams(RadioGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
            setMargins(0, dp(8), 0, dp(8))
        }
        setBackgroundColor(getColor(R.color.outline))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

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
            buttonTintList = Accent.checked(this@SettingsActivity, Accent.color(this@SettingsActivity), getColor(R.color.text_muted))
            minHeight = dp(56)
            setPadding(dp(8), dp(8), 0, dp(8))
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.4f
        }

    private fun showLdacSection(support: CodecSwitcher.Support?) {
        val ldac = Settings.codec(this) == BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC
        findViewById<View>(R.id.ldac_section).visibility = if (ldac) View.VISIBLE else View.GONE
        if (!ldac) return
        val container = findViewById<LinearLayout>(R.id.ldac_presets)
        container.removeAllViews()
        val choice = Settings.ldacChoice(this)
        val enabled = hasHeadphones(support)
        fun row(title: String, detail: String?, value: String) =
            option(title, detail, enabled).apply {
                isChecked = value == choice
                setOnClickListener { pickLdac(value) }
            }

        val builtIn = listOf(
            LdacPreset.AUTO to R.string.ldac_auto,
            LdacPreset.HIRES to R.string.ldac_hires,
            LdacPreset.FIDELITY to R.string.ldac_fidelity,
            LdacPreset.BALANCED to R.string.ldac_balanced,
            LdacPreset.STABLE to R.string.ldac_stable,
        )
        for ((preset, name) in builtIn) {
            val detail = if (preset == LdacPreset.AUTO) null
            else Ldac.describe(this, Ldac.config(preset, Settings.ldacCustom(this)))
            container.addView(row(getString(name), detail, Settings.choiceOf(preset)))
        }

        // Los del usuario: se reordenan arrastrando y se borran deslizando a la derecha.
        val saved = Settings.savedPresets(this)
        if (saved.isNotEmpty()) {
            val list = SwipeList(
                this,
                SwipeList.Labels(
                    getString(R.string.delete), getString(R.string.move_up), getString(R.string.move_down),
                ),
                onDelete = { index -> deleteSavedPreset(index) },
                onMove = { from, to -> moveSavedPreset(from, to) },
            )
            for (preset in saved) {
                list.addView(row(preset.name, Ldac.describe(this, preset.config), Settings.choiceOf(preset)))
            }
            container.addView(list)
        }
        container.addView(
            row(getString(R.string.ldac_custom), null, Settings.choiceOf(LdacPreset.CUSTOM))
        )
        showLdacCustom(support)
    }

    private fun pickLdac(value: String) {
        if (value != Settings.ldacChoice(this)) {
            Settings.setLdacChoice(this, value)
            applyAndRefresh()
        }
        showLdacSection(lastSupport)
    }

    private fun deleteSavedPreset(index: Int) {
        val saved = Settings.savedPresets(this).toMutableList()
        if (index !in saved.indices) return
        val removed = saved.removeAt(index)
        Settings.setSavedPresets(this, saved)
        if (Settings.ldacChoice(this) == Settings.choiceOf(removed)) {
            Settings.setLdacChoice(this, Settings.choiceOf(LdacPreset.AUTO))
            applyAndRefresh()
        }
        showLdacSection(lastSupport)
    }

    private fun moveSavedPreset(from: Int, to: Int) {
        val saved = Settings.savedPresets(this).toMutableList()
        if (from !in saved.indices || to !in saved.indices) return
        saved.add(to, saved.removeAt(from))
        Settings.setSavedPresets(this, saved)
        showLdacSection(lastSupport)
    }

    /** Filas de frecuencia, bits y calidad, y el botón para guardarlo como preajuste. */
    private fun showLdacCustom(support: CodecSwitcher.Support?) {
        val container = findViewById<LinearLayout>(R.id.ldac_custom)
        val custom = Settings.ldacChoice(this) == Settings.choiceOf(LdacPreset.CUSTOM)
        container.visibility = if (custom) View.VISIBLE else View.GONE
        if (!custom) return
        container.removeAllViews()
        val config = Settings.ldacCustom(this)
        val capability = support?.ldac
        // Solo los valores que admiten los auriculares conectados; sin auriculares, todos.
        val rates = Ldac.SAMPLE_RATES.filter { capability == null || it and capability.sampleRate != 0 }
        val bits = Ldac.BITS.filter { capability == null || it and capability.bitsPerSample != 0 }

        container.addView(
            pickerRow(R.string.ldac_rate, Ldac.rateName(this, config.sampleRate),
                listOf(0) + rates, { Ldac.rateName(this, it) }) {
                Settings.setLdacCustom(this, config.copy(sampleRate = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
        container.addView(
            pickerRow(R.string.ldac_bits, Ldac.bitsName(this, config.bitsPerSample),
                listOf(0) + bits, { Ldac.bitsName(this, it) }) {
                Settings.setLdacCustom(this, config.copy(bitsPerSample = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
        container.addView(
            pickerRow(R.string.ldac_quality, Ldac.qualityName(this, config.quality, config.sampleRate),
                listOf(0) + Ldac.QUALITIES.toList(), { Ldac.qualityName(this, it, config.sampleRate) }) {
                Settings.setLdacCustom(this, config.copy(quality = it))
                showLdacCustom(lastSupport)
                applyAndRefresh()
            }
        )
        container.addView(
            pillButton(getString(R.string.ldac_save), filled = false).apply {
                isEnabled = hasHeadphones(support)
                alpha = if (isEnabled) 1f else 0.4f
                setOnClickListener { askPresetName(config) }
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(12); bottomMargin = dp(8) },
        )
    }

    /** Hoja para poner nombre al preajuste; sin nombre, se usa el resumen de la configuración. */
    private fun askPresetName(config: LdacConfig) {
        val summary = Ldac.describe(this, config)
        val sheet = Sheet(this, getString(R.string.ldac_save))
        val input = textField(summary, getString(R.string.ldac_preset_name), 40)
        var saved = false
        fun save() {
            if (saved) return // Enter puede llegar dos veces (al pulsar y al soltar).
            saved = true
            val name = input.text.toString().trim().ifEmpty { summary }
            val preset = SavedPreset(System.currentTimeMillis(), name, config)
            Settings.setSavedPresets(this, Settings.savedPresets(this) + preset)
            Settings.setLdacChoice(this, Settings.choiceOf(preset))
            sheet.dismiss()
            showLdacSection(lastSupport)
            applyAndRefresh()
        }
        input.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) save()
            action == EditorInfo.IME_ACTION_DONE
        }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(12) },
        )
        content.addView(
            pillButton(getString(R.string.save), filled = true).apply { setOnClickListener { save() } },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(16) },
        )
        sheet.padded(content)
        sheet.show()
        sheet.showKeyboard(input)
    }

    /** Campo de texto de una línea con forma de píldora. */
    private fun textField(hint: String, description: String, max: Int) = EditText(this).apply {
        this.hint = hint
        setHintTextColor(getColor(R.color.text_muted))
        setTextColor(getColor(R.color.text))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
        background = getDrawable(R.drawable.pill)
        setPadding(dp(20), dp(14), dp(20), dp(14))
        isSingleLine = true
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        imeOptions = EditorInfo.IME_ACTION_DONE
        filters = arrayOf(InputFilter.LengthFilter(max))
        contentDescription = description
        Accent.field(this)
    }

    private fun pillButton(text: String, filled: Boolean) =
        Button(this, null, 0, R.style.PillButton).apply {
            this.text = text
            if (filled) fillPill(this, Accent.color(this@SettingsActivity))
        }

    /** Rellena un botón del color y le pone el texto que se lea encima. */
    private fun fillPill(button: Button, color: Int) {
        if (button.background !is android.graphics.drawable.RippleDrawable) {
            button.background = getDrawable(R.drawable.pill_filled)
        }
        Accent.fill(button, color)
        button.setTextColor(Accent.onColor(color))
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
            setTextColor(Accent.color(this@SettingsActivity))
            setPadding(dp(16), 0, 0, 0)
        })
        setOnClickListener {
            val sheet = Sheet(this@SettingsActivity, getString(title))
            for (choice in choices) {
                sheet.addItem(name(choice), selected = name(choice) == value) { onPick(choice) }
            }
            sheet.show()
        }
    }

    private fun applyAndRefresh() {
        if (Settings.isEnabled(this)) CodecSwitcher.applyToConnected(this) { refresh() }
    }

    /** Sección «Aplicación»: vibración, color de acento y aviso de dispositivos nuevos. */
    private fun buildAppSettings() {
        val container = findViewById<LinearLayout>(R.id.app_settings)
        container.removeAllViews()
        buildHaptics(container)
        val notify = accentSwitch(getString(R.string.notify_new), Settings.notifyNew(this)) { checked ->
            Settings.setNotifyNew(this, checked)
        }
        container.addView(
            pickerRow(
                R.string.theme_title,
                getString(if (Settings.lightTheme(this)) R.string.theme_light else R.string.theme_dark),
                listOf(0, 1),
                { getString(if (it == 1) R.string.theme_light else R.string.theme_dark) },
                enabled = true,
            ) { choice ->
                val light = choice == 1
                if (light != Settings.lightTheme(this)) DayNight.set(this, light)
            }
        )
        container.addView(accentRow(notify))
        container.addView(notify)
    }

    /**
     * «Color de acento», con su nombre y una bolita del color a la derecha. La bolita queda en la
     * misma columna que la del interruptor [below] encendido, que va justo debajo.
     */
    private fun accentRow(below: Switch): LinearLayout {
        val name = Accent.name(this)
        val size = dp(20) // Lo que se ve de la bolita del interruptor, sin su sombra.
        val dot = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Accent.color(this@SettingsActivity))
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            // Oculta hasta saber dónde va, para que no se la vea saltar.
            visibility = View.INVISIBLE
        }
        // Tras el primer dibujado el interruptor ya sabe dónde pinta su bolita: se copia esa columna.
        below.post {
            val thumb = below.thumbDrawable?.bounds ?: Rect()
            val track = below.trackDrawable?.bounds ?: Rect()
            if (!thumb.isEmpty) {
                // Apagado, la bolita está a la izquierda: su sitio encendido es el simétrico.
                val center = if (below.isChecked) thumb.centerX()
                else track.right - (thumb.centerX() - track.left)
                dot.layoutParams = (dot.layoutParams as LinearLayout.LayoutParams).apply {
                    marginEnd = (below.width - center - size / 2).coerceAtLeast(0)
                }
            }
            dot.visibility = View.VISIBLE
        }
        return LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(60)
            isClickable = true
            isFocusable = true
            contentDescription = "${getString(R.string.accent_title)}: $name"
            background = getDrawable(TypedValue().also {
                theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true)
            }.resourceId)
            addView(
                label(getString(R.string.accent_title)),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
            )
            addView(label(name).apply {
                setTextColor(Accent.color(this@SettingsActivity))
                setPadding(dp(16), 0, dp(12), 0)
            })
            addView(dot, LinearLayout.LayoutParams(size, size).apply { marginEnd = dp(12) })
            setOnClickListener { showAccentSheet() }
        }
    }

    /** Los colores predefinidos y, al final, el personalizado. */
    private fun showAccentSheet() {
        val sheet = Sheet(this, getString(R.string.accent_title))
        val current = Accent.preset(this)?.key
        for (option in Accent.OPTIONS) {
            sheet.addItem(swatch(getColor(option.color), getString(option.name)), option.key == current) {
                if (option.key != current) {
                    Settings.setAccent(this, option.key)
                    recreate()
                }
            }
        }
        // Siempre «Personalizado», aunque tenga nombre: así se ve que ahí se crea un color.
        val custom = Settings.customAccent(this)
        val customLabel = getString(R.string.accent_custom)
        sheet.addItem(
            if (custom != null) swatch(custom, customLabel) else "○  $customLabel",
            selected = current == null,
        ) { showCustomAccent() }
        sheet.show()
    }

    /** Un círculo del color delante del nombre. */
    private fun swatch(color: Int, name: String) = SpannableStringBuilder("●  ").apply {
        setSpan(ForegroundColorSpan(color), 0, 1, 0)
        append(name)
    }

    /** Hoja para escribir un color en HEX o RGB, con su vista previa, y un nombre opcional. */
    private fun showCustomAccent() {
        val sheet = Sheet(this, getString(R.string.accent_custom_title))
        val initial = Settings.customAccent(this) ?: Accent.color(this)
        val preview = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(initial)
        }
        val code = textField(getString(R.string.accent_code_hint), getString(R.string.accent_code), 24).apply {
            setText(Accent.hex(initial))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val name = textField(getString(R.string.accent_name_hint), getString(R.string.accent_name_hint), 20).apply {
            setText(Settings.customAccentName(this@SettingsActivity).orEmpty())
        }
        val save = pillButton(getString(R.string.save), filled = true)
        val picker = ColorPicker(this).apply { color = initial }
        // Al arrastrar en el selector se escribe el código; al escribir, se mueve el selector.
        var fromPicker = false
        picker.onPick = { color ->
            fromPicker = true
            code.setText(Accent.hex(color))
            code.setSelection(code.length())
            fromPicker = false
        }
        fun update() {
            val color = Accent.parse(code.text.toString())
            save.isEnabled = color != null
            save.alpha = if (color != null) 1f else 0.4f
            if (color != null) {
                preview.setColor(color)
                fillPill(save, color)
            }
        }
        code.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                update()
                if (!fromPicker) Accent.parse(code.text.toString())?.let { picker.color = it }
            }
        })
        var saved = false
        fun save() {
            val color = Accent.parse(code.text.toString()) ?: return
            if (saved) return // Enter puede llegar dos veces (al pulsar y al soltar).
            saved = true
            Settings.setCustomAccent(this, color, name.text.toString())
            sheet.dismiss()
            recreate()
        }
        name.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) save()
            action == EditorInfo.IME_ACTION_DONE
        }
        save.setOnClickListener { save() }

        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val codeRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        codeRow.addView(code, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        codeRow.addView(
            View(this).apply {
                background = preview
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            },
            LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginStart = dp(12) },
        )
        val wide = { top: Int ->
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { topMargin = dp(top) }
        }
        // Con el teclado abierto el selector se esconde: así los campos caben enteros encima.
        sheet.onKeyboard = { open -> picker.visibility = if (open) View.GONE else View.VISIBLE }
        // Arriba sin margen negativo: la hoja recortaría la bolita cuando está en el borde superior.
        content.addView(picker, wide(0).apply {
            marginStart = -dp(ColorPicker.INSET)
            marginEnd = -dp(ColorPicker.INSET)
            bottomMargin = -dp(ColorPicker.INSET)
        })
        content.addView(codeRow, wide(20))
        content.addView(name, wide(12))
        content.addView(save, wide(16))
        update()
        // Sin recortar: el selector se sale por los lados para que sus bolitas quepan enteras.
        (sheet.padded(content) as android.view.ViewGroup).apply {
            clipChildren = false
            clipToPadding = false
        }
        sheet.show()
    }

    /** Vibración: control deslizante de 0 (desactivada) a 100, con una prueba al soltar. */
    private fun buildHaptics(container: LinearLayout) {
        val value = label("").apply {
            setTextColor(Accent.color(this@SettingsActivity))
            setTypeface(typeface, Typeface.BOLD)
        }
        fun show(strength: Int) {
            value.text = if (strength == 0) getString(R.string.haptics_off) else "$strength %"
        }
        container.addView(
            LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(52)
                addView(
                    label(getString(R.string.haptics_title)),
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f),
                )
                addView(value)
            }
        )
        val strength = Settings.haptics(this)
        show(strength)
        container.addView(
            SeekBar(this).apply {
                max = 100
                progress = strength
                progressTintList = Accent.tint(this@SettingsActivity)
                thumbTintList = Accent.tint(this@SettingsActivity)
                progressBackgroundTintList = getColorStateList(R.color.text_muted)
                contentDescription = getString(R.string.haptics_title)
                minimumHeight = dp(48)
                // Hueco a los lados para que la bolita no se corte en 0 y en 100.
                setPadding(dp(14), dp(8), dp(14), dp(16))
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                        show(progress)
                    }

                    override fun onStartTrackingTouch(bar: SeekBar) = Unit

                    override fun onStopTrackingTouch(bar: SeekBar) {
                        Settings.setHaptics(this@SettingsActivity, bar.progress)
                        Haptics.play(this@SettingsActivity, turningOn = true, strength = bar.progress)
                    }
                })
            },
            // Margen negativo: la barra sigue alineada con el texto pese al hueco de la bolita.
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { marginStart = -dp(10); marginEnd = -dp(10) },
        )
    }

    /** Créditos en una hoja deslizable: icono, nombre, descripción, GitHub y software de terceros. */
    private fun showCredits() {
        val sheet = Sheet(this)
        val view = layoutInflater.inflate(R.layout.dialog_credits, sheet.body, false)
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        view.findViewById<TextView>(R.id.credits_title).text = SpannableStringBuilder("FuckAAC ").apply {
            val start = length
            append(version)
            setSpan(ForegroundColorSpan(getColor(R.color.text_muted)), start, length, 0)
            setSpan(RelativeSizeSpan(0.6f), start, length, 0)
        }
        view.findViewById<Button>(R.id.github).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
            sheet.dismiss()
        }
        fillPill(view.findViewById(R.id.github), Accent.color(this))
        view.findViewById<Button>(R.id.third_party).setOnClickListener { showThirdParty() }
        view.findViewById<TextView>(R.id.credits_forever).text =
            SpannableStringBuilder(getString(R.string.credits_forever, AUTHOR)).apply {
                val start = indexOf(AUTHOR)
                if (start >= 0) {
                    setSpan(StyleSpan(Typeface.BOLD), start, start + AUTHOR.length, 0)
                    setSpan(ForegroundColorSpan(Accent.color(this@SettingsActivity)), start, start + AUTHOR.length, 0)
                }
            }
        sheet.body.addView(view)
        sheet.show()
    }

    private fun showThirdParty() {
        val sheet = Sheet(this, getString(R.string.third_party))
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        list.addView(label(getString(R.string.thanks), muted = true))
        for ((index, entry) in THIRD_PARTY.withIndex()) {
            val (section, items) = entry
            list.addView(
                label(getString(section)).apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    letterSpacing = 0.12f
                    isAllCaps = true
                    setTextColor(getColor(R.color.text_muted))
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(0, if (index == 0) dp(12) else dp(20), 0, dp(6))
                    isAccessibilityHeading = true
                }
            )
            for ((name, detail) in items) {
                list.addView(label(name).apply {
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(0, dp(6), 0, 0)
                })
                list.addView(label(detail, muted = true).apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                })
            }
        }
        sheet.padded(list)
        sheet.show()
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
                    deviceRows(a2dp) to CodecSwitcher.support(app, a2dp)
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
                restoreScroll(done = true)
            }
        }
    }

    /** Primero los vinculados, aunque no estén conectados; luego los conectados sin vincular. */
    private fun deviceRows(a2dp: BluetoothA2dp): List<Row> {
        val adapter = getSystemService(BluetoothManager::class.java).adapter ?: return emptyList()
        val connected = a2dp.connectedDevices
        fun connectedWith(address: String) =
            connected.firstOrNull { it.address.equals(address, ignoreCase = true) }
        val linked = getSystemService(CompanionDeviceManager::class.java).myAssociations
            .filter { it.deviceMacAddress != null }
            .distinctBy { it.deviceMacAddress.toString().uppercase() }
            .map { association ->
                val address = association.deviceMacAddress.toString().uppercase()
                val live = connectedWith(address)
                val device = live ?: adapter.getRemoteDevice(address)
                Row(device, association.id, live != null, live?.let { CodecSwitcher.currentCodec(a2dp, it) })
            }
            .sortedWith(compareBy({ !it.connected }, { it.device.name ?: it.device.address }))
        val unlinked = connected
            .filter { device -> linked.none { it.device.address.equals(device.address, true) } }
            .map { Row(it, null, connected = true, codec = null) }
        return linked + unlinked
    }

    private fun showMessage(text: String) {
        devices.removeAllViews()
        devices.addView(label(text, muted = true).apply { setPadding(0, dp(14), 0, dp(14)) })
        restoreScroll(done = true)
    }

    private fun showDevices(rows: List<Row>) {
        if (rows.isEmpty()) return showMessage(getString(R.string.none_connected))
        devices.removeAllViews()
        val linked = rows.filter { it.linked }
        // Los vinculados se quitan deslizándolos a la derecha.
        if (linked.isNotEmpty()) {
            val list = SwipeList(
                this,
                SwipeList.Labels(getString(R.string.unlink), "", ""),
                onDelete = { index -> linked.getOrNull(index)?.let(::unlink) },
            )
            for (row in linked) list.addView(deviceLine(row))
            devices.addView(list)
        }
        for (row in rows.filterNot { it.linked }) devices.addView(deviceLine(row))
    }

    private fun deviceLine(row: Row): LinearLayout {
        val name = row.device.name ?: row.device.address
        val line = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(60)
        }
        // Los vinculados se tocan para darles sus propios ajustes; debajo, cuáles tienen.
        val title = if (!row.linked) label(name) else TextView(this).apply {
            text = SpannableStringBuilder(name).apply {
                append("\n")
                val start = length
                append(deviceSummary(row.device.address))
                setSpan(RelativeSizeSpan(0.8f), start, length, 0)
                setSpan(ForegroundColorSpan(getColor(R.color.text_muted)), start, length, 0)
            }
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(getColor(if (row.connected) R.color.text else R.color.text_muted))
            setPadding(0, dp(8), 0, dp(8))
        }
        line.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        if (row.linked) {
            line.isClickable = true
            line.isFocusable = true
            line.background = getDrawable(TypedValue().also {
                theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true)
            }.resourceId)
            line.setOnClickListener { showDeviceSheet(row) }
        }
        when {
            row.linked && row.connected -> line.addView(
                label(row.codec?.let(::codecName) ?: getString(R.string.codec_unknown)).apply {
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(Accent.color(this@SettingsActivity))
                }
            )
            row.linked -> line.addView(label(getString(R.string.not_connected), muted = true))
            else -> line.addView(
                Button(this, null, 0, android.R.style.Widget_DeviceDefault_Button_Borderless).apply {
                    text = getString(R.string.link)
                    isAllCaps = false
                    setTextColor(Accent.color(this@SettingsActivity))
                    setTypeface(typeface, Typeface.BOLD)
                    contentDescription = "${getString(R.string.link)} $name"
                    setOnClickListener { link(row.device) }
                }
            )
        }
        return line
    }

    /** «General», o el códec y el preajuste propios del dispositivo. */
    private fun deviceSummary(address: String): String {
        val ownCodec = Settings.deviceCodec(this, address)
        val ownLdac = Settings.deviceLdac(this, address)
        if (ownCodec == null && ownLdac == null) return getString(R.string.general)
        val codec = Settings.codecFor(this, address)
        if (codec != BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC) return codecName(codec)
        val preset = Settings.ldacChoiceName(this, ownLdac ?: Settings.ldacChoice(this))
        return "${codecName(codec)} · $preset"
    }

    /**
     * Ajustes propios de un dispositivo: códec y preajuste de LDAC. Se pueden elegir aunque no esté
     * conectado; se aplican la próxima vez que se conecte.
     */
    private fun showDeviceSheet(row: Row) {
        val address = row.device.address
        val sheet = Sheet(this, row.device.name ?: address)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        lateinit var build: () -> Unit
        fun changed() {
            build()
            refresh()
            if (row.connected && Settings.isEnabled(this)) applyAndRefresh()
        }
        fun section(title: Int) = TextView(this).apply {
            text = getString(title)
            isAllCaps = true
            letterSpacing = 0.12f
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(getColor(R.color.text_muted))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(4))
            isAccessibilityHeading = true
        }
        build = {
            content.removeAllViews()
            val ownCodec = Settings.deviceCodec(this, address)
            val phone = lastSupport?.phone ?: Settings.phoneCodecs(this)
            val offered = Settings.deviceCodecs(this, address)
            val aac = BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC

            content.addView(section(R.string.codec_title))
            content.addView(
                option(getString(R.string.use_general, codecName(Settings.codec(this))), null).apply {
                    isChecked = ownCodec == null
                    setOnClickListener { Settings.setDeviceCodec(this@SettingsActivity, address, null); changed() }
                }
            )
            val extra = phone.orEmpty() - Settings.KNOWN_CODECS.toSet() - aac
            for (codec in Settings.KNOWN_CODECS + extra.sorted() + aac) {
                // Si nunca se ha conectado, no se sabe qué ofrece: se deja elegir todo lo del móvil.
                val reason = when {
                    phone != null && codec !in phone -> getString(R.string.no_phone)
                    offered != null && codec !in offered -> getString(R.string.no_headphones)
                    else -> null
                }
                if (reason != null && Settings.hideUnsupported(this) && codec != ownCodec) continue
                if (codec == aac) content.addView(divider())
                val detail = reason ?: if (codec == aac) getString(R.string.aac_really) else null
                content.addView(
                    option(codecName(codec), detail, enabled = reason == null).apply {
                        isChecked = ownCodec == codec
                        setOnClickListener { Settings.setDeviceCodec(this@SettingsActivity, address, codec); changed() }
                    }
                )
            }

            if (Settings.codecFor(this, address) == BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC) {
                val ownLdac = Settings.deviceLdac(this, address)
                content.addView(section(R.string.ldac_title))
                content.addView(
                    option(
                        getString(R.string.use_general, Settings.ldacChoiceName(this, Settings.ldacChoice(this))),
                        null,
                    ).apply {
                        isChecked = ownLdac == null
                        setOnClickListener { Settings.setDeviceLdac(this@SettingsActivity, address, null); changed() }
                    }
                )
                val choices = listOf(
                    LdacPreset.AUTO, LdacPreset.HIRES, LdacPreset.FIDELITY, LdacPreset.BALANCED, LdacPreset.STABLE,
                ).map(Settings::choiceOf) + Settings.savedPresets(this).map(Settings::choiceOf)
                for (choice in choices) {
                    val config = Settings.ldacConfig(this, choice)
                    val detail = if (choice == Settings.choiceOf(LdacPreset.AUTO)) null
                    else Ldac.describe(this, config)
                    content.addView(
                        option(Settings.ldacChoiceName(this, choice), detail).apply {
                            isChecked = ownLdac == choice
                            setOnClickListener { Settings.setDeviceLdac(this@SettingsActivity, address, choice); changed() }
                        }
                    )
                }
            }
        }
        build()
        sheet.padded(content)
        sheet.show()
    }

    /** Quita la vinculación: FuckAAC deja de tocar el códec de esos auriculares. */
    private fun unlink(row: Row) {
        val id = row.association ?: return
        try {
            getSystemService(CompanionDeviceManager::class.java).disassociate(id)
            Settings.forgetDevice(this, row.device.address)
        } catch (e: RuntimeException) {
            Log.w(TAG, "No se ha podido quitar la vinculación", e)
        }
        refresh()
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
        val sheet = Sheet(this, getString(R.string.add))
        for (device in candidates) sheet.addItem(device.name ?: device.address) { link(device) }
        sheet.show()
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
