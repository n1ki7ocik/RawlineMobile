package app.rawline.mobile.ui.settings

import android.content.Context
import android.content.Intent
import android.util.AttributeSet
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceDataStore
import androidx.preference.SwitchPreference
import app.rawline.mobile.R
import app.rawline.mobile.SagerNet
import app.rawline.mobile.database.DataStore
import app.rawline.mobile.database.SettingValidators
import app.rawline.mobile.database.ProxyEntity
import app.rawline.mobile.database.SettingsMapper
import app.rawline.mobile.database.SettingsRegistry
import app.rawline.mobile.database.preference.OnPreferenceDataStoreChangeListener
import app.rawline.mobile.ktx.needReload
import app.rawline.mobile.ktx.readableMessage
import app.rawline.mobile.ktx.runOnMainDispatcher
import app.rawline.mobile.database.ProfileManager
import app.rawline.mobile.ui.MobileAlertDialogBuilder
import app.rawline.mobile.outbound.config.WarpHop
import app.rawline.mobile.outbound.link.Hosts
import app.rawline.mobile.ui.ProfileSelectActivity
import app.rawline.mobile.ui.scan.ScanClient
import app.rawline.mobile.ui.scan.WarpFinderActivity
import app.rawline.mobile.ui.profile.ProfileSettingsActivity
import app.rawline.mobile.ui.profile.profileSettingsIntent
import app.rawline.mobile.utils.ru
import app.rawline.mobile.ui.warp.WarpClient
import app.rawline.mobile.ui.warp.WarpGenerate
import app.rawline.mobile.ui.warp.WarpProfiles
import app.rawline.mobile.validation.Validation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.matsuri.nb4a.ui.SimpleMenuPreference

/**
 * Routing Settings › WARP: the desktop Warp tab (dialog_manage_routes.cpp:433-503, 570-590), saved as it is edited.
 * The WARP fields only shape the generated config while WARP is enabled.
 */
class WarpSettingsFragment : SettingsScreenFragment(R.xml.settings_warp) {

    private var amneziaPending = false
    private var amneziaError = ""

    override fun bind() {
        val enable = pref<SwitchPreference>(SettingsRegistry.ENABLE_WARP.key)
        enable.setOnPreferenceChangeListener { _, newValue ->
            val enabled = newValue as Boolean
            if (enabled && !WarpClient.isGenerated()) {
                DataStore.enableWarp = false
                toast(R.string.warp_not_generated)
                return@setOnPreferenceChangeListener false
            }
            DataStore.enableWarp = enabled
            if (DataStore.serviceState.started) SagerNet.reloadService()
            true
        }

        val wireGuard = pref<PreferenceCategory>(KEY_WIREGUARD)
        val masque = pref<PreferenceCategory>(KEY_MASQUE)
        val mode = pref<SimpleMenuPreference>(SettingsRegistry.WARP_MODE.key)
        mode.summaryProvider = Preference.SummaryProvider<SimpleMenuPreference> {
            getString(R.string.warp_mode_sum, it.entry ?: "")
        }
        fun showMode(value: String?) {
            masque.isVisible = value == WarpClient.TUNNEL_MASQUE
            wireGuard.isVisible = !masque.isVisible
            if (value == WarpClient.MODE_AMNEZIA && DataStore.warpAmneziaPackets.isEmpty()) generateAmneziaPackets()
        }
        showMode(mode.value)
        mode.setOnPreferenceChangeListener { _, newValue ->
            showMode(newValue as String)
            reloadIfEnabled()
            true
        }
        validation.addRule(listOf(enable.key, mode.key), label = mode.title?.toString()) {
            when {
                !enable.isChecked || mode.value != WarpClient.MODE_AMNEZIA -> ""
                DataStore.warpAmneziaPackets.isNotEmpty() -> ""
                amneziaPending -> getString(R.string.warp_amnezia_generating)
                else -> amneziaError.ifEmpty { getString(R.string.warp_amnezia_missing) }
            }
        }

        for (setting in listOf(
            SettingsRegistry.WARP_EP, SettingsRegistry.WARP_PRIVATE_KEY, SettingsRegistry.WARP_PUBLIC_KEY,
            SettingsRegistry.WARP_MASQUE_EP, SettingsRegistry.WARP_MASQUE_PRIVATE_KEY,
            SettingsRegistry.WARP_MASQUE_PEER_PUBLIC_KEY, SettingsRegistry.WARP_MASQUE_SNI,
        )) trimmedText(setting.key)
        for (setting in listOf(SettingsRegistry.WARP_PRIVATE_KEY, SettingsRegistry.WARP_MASQUE_PRIVATE_KEY)) {
            pref<EditTextPreference>(setting.key).summaryProvider = ProfileSettingsActivity.PasswordSummaryProvider
        }
        for (setting in listOf(
            SettingsRegistry.WARP_IFC_ADDRS, SettingsRegistry.WARP_RESERVED, SettingsRegistry.WARP_MASQUE_IFC_ADDRS,
        )) itemList(setting.key)

        val httpMode = pref<SimpleMenuPreference>(SettingsRegistry.WARP_MASQUE_HTTP_MODE.key)
        httpMode.summaryProvider = Preference.SummaryProvider<SimpleMenuPreference> {
            getString(R.string.warp_http_version_sum, it.entry ?: "")
        }
        httpMode.setOnPreferenceChangeListener { _, _ ->
            reloadIfEnabled()
            true
        }

        pref<Preference>(KEY_GENERATE).setOnPreferenceClickListener { button ->
            val masqueMode = mode.value == WarpClient.TUNNEL_MASQUE
            val tunnelType = if (masqueMode) WarpClient.TUNNEL_MASQUE else WarpClient.TUNNEL_WIREGUARD
            val onPackets = if (mode.value == WarpClient.MODE_AMNEZIA) ::packetsGenerated else null
            WarpGenerate.generate(
                this, requireContext(), button, tunnelType, R.string.warp_generate_failed, onPackets,
            ) { fill(it, masqueMode) }
            true
        }

        // editWarpApiHosts (dialog_manage_routes.cpp:51-81): shows the default host while empty, saves normalised.
        val hosts = pref<StringListPreference>(SettingsRegistry.WARP_API_HOSTS.key)
        hosts.dialogMessage = getString(R.string.warp_api_hosts_message, WarpClient.DEFAULT_API_HOST)
        hosts.summaryProvider = Preference.SummaryProvider<StringListPreference> {
            if (it.text.isNullOrBlank()) {
                getString(R.string.setting_default_value, WarpClient.DEFAULT_API_HOST)
            } else {
                LinesSummaryProvider(maxLines = 3).provideSummary(it)
            }
        }
        hosts.setOnBindEditTextListener { editText ->
            if (editText.text.isNullOrBlank()) editText.setText(WarpClient.DEFAULT_API_HOST)
            editText.setHorizontallyScrolling(true)
            editText.setSelection(editText.text.length)
        }
        hosts.setOnPreferenceChangeListener { _, newValue ->
            hosts.text = WarpClient.normalizeApiHosts(newValue as String?).joinToString("\n")
            false
        }

        pref<PreferenceCategory>(KEY_PROFILES).title = ru("Отдельные WARP")
        val create = pref<Preference>(KEY_PROFILE_CREATE)
        create.title = ru("Создать WARP")
        create.summary = ru("Своя регистрация в Cloudflare. Появится в выбранной группе как обычный профиль для цепочек и правил маршрутизации")
        create.setOnPreferenceClickListener {
            askWarpProfile()
            true
        }

        pref<Preference>(KEY_FIND_ADDRESS).setOnPreferenceClickListener {
            askWarpToSearch()
            true
        }

        val fragment = pref<SwitchPreference>(SettingsRegistry.WARP_API_TLS_FRAGMENT.key)
        val fallbackDelay = pref<EditTextPreference>(SettingsRegistry.WARP_API_TLS_FRAGMENT_FALLBACK_DELAY.key)
        fallbackDelay.isEnabled = fragment.isChecked
        fragment.setOnPreferenceChangeListener { _, newValue ->
            fallbackDelay.isEnabled = newValue as Boolean
            validation.refresh()
            true
        }
        gateText(
            fallbackDelay.key, Validation.Rules.duration(), reload = false,
            invalid = R.string.invalid_duration, valid = SettingValidators::isDurationOrEmpty,
        )
        fallbackDelay.summaryProvider = DefaultSummaryProvider("500ms")
    }

    private val warpFinder = registerForActivityResult(WarpFinderActivity.Contract()) { choice ->
        if (choice != null) applyFoundAddress(choice)
    }

    /** The search needs a WARP to try the addresses with: the common one, or one of the separate ones. */
    private fun askWarpToSearch() {
        lifecycleScope.launch {
            val (common, profiles) = withContext(Dispatchers.IO) {
                val settings = SettingsMapper.generatorSettings()
                val draft = if (!WarpClient.isGenerated() || WarpHop.missing(settings)) null
                else ProxyEntity(id = 0L).putOutbound(WarpHop.outbound(settings))
                draft to WarpProfiles.all().map { it.id to it.displayName() }
            }
            if (!isAdded) return@launch
            val requests = ArrayList<Pair<String, WarpFinderActivity.Request>>()
            if (common != null) requests.add(ru("Общий WARP") to WarpFinderActivity.Request(0L, common))
            for ((id, name) in profiles) requests.add(name to WarpFinderActivity.Request(id))
            when (requests.size) {
                0 -> MobileAlertDialogBuilder(requireContext()).setTitle(R.string.scan_finder_title)
                    .setMessage(ru("Сначала создайте WARP: адреса проверяются настоящим подключением.")).setPositiveButton(android.R.string.ok, null).show()
                1 -> warpFinder.launch(requests[0].second)
                else -> MobileAlertDialogBuilder(requireContext()).setTitle(ru("Для какого WARP искать адрес"))
                    .setItems(requests.map { it.first }.toTypedArray()) { _, which -> warpFinder.launch(requests[which].second) }
                    .setNegativeButton(android.R.string.cancel, null).show()
            }
        }
    }

    private fun applyFoundAddress(choice: WarpFinderActivity.Choice) {
        if (choice.profileId > 0) {
            lifecycleScope.launch {
                val error = ScanClient.applyWarpEndpoint(choice.profileId, choice.entry, choice.junk, choice.http2)
                if (!isAdded) return@launch
                if (error.isEmpty()) {
                    reloadWarpProfiles()
                    if (ProfileManager.runningUses(choice.profileId)) needReload()
                }
                else MobileAlertDialogBuilder(requireContext()).setTitle(R.string.scan_finder_title).setMessage(error)
                    .setPositiveButton(android.R.string.ok, null).show()
            }
            return
        }
        val masque = DataStore.warpMode == WarpClient.TUNNEL_MASQUE
        val host = choice.entry.cidr.substringBefore('/')
        val port = choice.entry.port.takeIf { it > 0 } ?: if (masque) 443 else 2408
        if (masque && DataStore.warpMasqueSni.isBlank()) {
            // The search kept the old host name as SNI.
            val previous = WarpHop.splitEndpoint(DataStore.warpMasqueEp, 443).first
            if (previous.isNotEmpty() && !Hosts.isIpAddress(previous)) setText(SettingsRegistry.WARP_MASQUE_SNI, previous)
        }
        setText(if (masque) SettingsRegistry.WARP_MASQUE_EP else SettingsRegistry.WARP_EP, Hosts.displayAddress(host, port))
        // The addresses were found with camouflage only, so plain WireGuard would not connect to them.
        if (!masque && choice.junk && DataStore.warpMode == WarpClient.TUNNEL_WIREGUARD) {
            val mode = pref<SimpleMenuPreference>(SettingsRegistry.WARP_MODE.key)
            if (mode.callChangeListener(WarpClient.MODE_AMNEZIA)) mode.value = WarpClient.MODE_AMNEZIA
        }
        if (masque && choice.http2 && DataStore.warpMasqueHttpMode == 1) {
            // Found over HTTP/2 only: "HTTP/3 only" becomes the automatic choice.
            pref<SimpleMenuPreference>(SettingsRegistry.WARP_MASQUE_HTTP_MODE.key).value = "0"
        }
        reloadIfEnabled()
    }

    override fun onResume() {
        super.onResume()
        // An editor opened from the list may have renamed or deleted a profile.
        reloadWarpProfiles()
    }

    private fun reloadWarpProfiles() {
        lifecycleScope.launch {
            val rows = withContext(Dispatchers.IO) {
                WarpProfiles.all().map { Triple(it, it.displayName(), WarpProfiles.modeName(it.outbound) + " · " + it.outbound.displayAddress()) }
            }
            if (!isAdded) return@launch
            profileNames = rows.map { it.second }
            val category = pref<PreferenceCategory>(KEY_PROFILES)
            for (index in category.preferenceCount - 1 downTo 0) {
                val row = category.getPreference(index)
                if (row.key != KEY_PROFILE_CREATE && row.key != KEY_FIND_ADDRESS) category.removePreference(row)
            }
            for ((profile, name, details) in rows) category.addPreference(Preference(requireContext()).apply {
                key = "warpProfile" + profile.id
                isPersistent = false
                title = name
                summary = details
                setIcon(R.drawable.ic_warp_cloud)
                setOnPreferenceClickListener {
                    startActivity(profile.profileSettingsIntent(requireContext(), false))
                    true
                }
            })
        }
    }

    private class WarpRequest(val name: String, val mode: String, val groupId: Long)

    private var profileNames = emptyList<String>()
    private var chainRequest: WarpRequest? = null

    private val pickServer = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val request = chainRequest ?: return@registerForActivityResult
        chainRequest = null
        val id = result.data?.getLongExtra(ProfileSelectActivity.EXTRA_PROFILE_ID, 0L) ?: 0L
        if (result.resultCode == android.app.Activity.RESULT_OK && id > 0) createWarpProfile(request, id)
    }

    private fun askWarpProfile() {
        lifecycleScope.launch {
            val targets = withContext(Dispatchers.IO) { WarpProfiles.targets().map { it.id to it.displayName() } }
            if (isAdded) showWarpDialog(targets)
        }
    }

    private fun showWarpDialog(existing: List<Pair<Long, String>>) {
        val context = requireContext()
        val targets = if (existing.any { it.second == WarpProfiles.GROUP }) existing else listOf(0L to ru("Новая группа WARP")) + existing
        var target = targets.first().first
        val density = resources.displayMetrics.density
        val name = EditText(context).apply {
            setSingleLine()
            setText(WarpProfiles.nextName(profileNames))
        }
        val modes = listOf(WarpClient.TUNNEL_WIREGUARD, WarpClient.MODE_AMNEZIA, WarpClient.TUNNEL_MASQUE)
        val group = RadioGroup(context)
        for (mode in modes) group.addView(RadioButton(context).apply {
            id = View.generateViewId()
            text = "WARP " + WarpClient.modeName(mode)
            minHeight = (48 * density).toInt()
            tag = mode
        })
        val current = modes.indexOf(DataStore.warpMode).coerceAtLeast(0)
        group.check(group.getChildAt(current).id)
        val chain = CheckBox(context).apply {
            text = ru("Сразу собрать цепочку через сервер")
            minHeight = (48 * density).toInt()
        }
        val density48 = (48 * density).toInt()
        fun targetText(): String = ru("Группа") + ": " + targets.first { it.first == target }.second
        val place = android.widget.TextView(context).apply {
            text = targetText()
            minHeight = density48
            gravity = android.view.Gravity.CENTER_VERTICAL
            setTextColor(app.rawline.mobile.ui.MobilePalette.accent(context))
            textSize = 15f
            app.rawline.mobile.ui.MobileFeedback.apply(this, radius = 12f)
            setOnClickListener {
                MobileAlertDialogBuilder(context).setTitle(ru("Группа"))
                    .setSingleChoiceItems(targets.map { it.second }.toTypedArray(), targets.indexOfFirst { it.first == target }) { dialog, index ->
                        target = targets[index].first
                        text = targetText()
                        dialog.dismiss()
                    }
                    .setNegativeButton(android.R.string.cancel, null).show()
            }
        }
        val placeNote = android.widget.TextView(context).apply {
            text = ru("Можно выбрать и подписку: при её обновлении WARP останется в группе.")
            textSize = 12f
            setTextColor(app.rawline.mobile.ui.MobilePalette.muted)
        }
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val side = (24 * density).toInt()
            setPadding(side, (8 * density).toInt(), side, 0)
            addView(name)
            addView(group)
            addView(place)
            addView(placeNote)
            addView(chain)
        }
        MobileAlertDialogBuilder(context)
            .setTitle(ru("Создать WARP"))
            .setView(ScrollView(context).apply { addView(box) })
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val mode = group.findViewById<View>(group.checkedRadioButtonId)?.tag as? String ?: WarpClient.TUNNEL_WIREGUARD
                val request = WarpRequest(name.text.toString().trim().ifEmpty { WarpProfiles.nextName(profileNames) }, mode, target)
                if (chain.isChecked) {
                    chainRequest = request
                    pickServer.launch(Intent(requireContext(), ProfileSelectActivity::class.java))
                } else {
                    createWarpProfile(request, 0L)
                }
            }
            .show()
    }

    private fun createWarpProfile(request: WarpRequest, serverId: Long) {
        // The packets come before the identity, and a failure of theirs is shown by generate itself.
        var packets: Result<List<String>>? = null
        val masque = request.mode == WarpClient.TUNNEL_MASQUE
        WarpGenerate.generate(
            this, requireContext(), pref(KEY_PROFILE_CREATE),
            if (masque) WarpClient.TUNNEL_MASQUE else WarpClient.TUNNEL_WIREGUARD, R.string.warp_generate_failed,
            if (request.mode == WarpClient.MODE_AMNEZIA) { result -> packets = result } else null,
        ) { identity ->
            if (packets?.isFailure == true) return@generate
            val outbound = WarpProfiles.outbound(request.mode, request.name, identity, packets?.getOrNull().orEmpty())
            lifecycleScope.launch {
                val saved = withContext(Dispatchers.IO) {
                    val server = if (serverId > 0) ProfileManager.getProfile(serverId) else null
                    val usable = server == null || (server.type != "chain" && server.type != "autoselector")
                    WarpProfiles.save(outbound, server.takeIf { usable }, request.groupId)
                    usable
                }
                if (!saved && isAdded) MobileAlertDialogBuilder(requireContext())
                    .setTitle(ru("Создать WARP"))
                    .setMessage(ru("WARP создан, но цепочка не собрана: для неё нужен обычный сервер, а не цепочка или автовыбор."))
                    .setPositiveButton(android.R.string.ok, null).show()
                reloadWarpProfiles()
            }
        }
    }

    /** The fields of the generated mode (dialog_manage_routes.cpp:480-495), saved at once. */
    private fun fill(identity: WarpClient.Identity, masque: Boolean) {
        val addresses = identity.addresses.joinToString("\n")
        if (masque) {
            setText(SettingsRegistry.WARP_MASQUE_PRIVATE_KEY, identity.privateKey)
            setText(SettingsRegistry.WARP_MASQUE_PEER_PUBLIC_KEY, identity.peerPublicKey)
            setText(SettingsRegistry.WARP_MASQUE_EP, identity.endpoint)
            setText(SettingsRegistry.WARP_MASQUE_IFC_ADDRS, addresses)
        } else {
            setText(SettingsRegistry.WARP_PRIVATE_KEY, identity.privateKey)
            setText(SettingsRegistry.WARP_PUBLIC_KEY, identity.peerPublicKey)
            setText(SettingsRegistry.WARP_EP, identity.endpoint)
            setText(SettingsRegistry.WARP_IFC_ADDRS, addresses)
            setText(SettingsRegistry.WARP_RESERVED, identity.reserved.joinToString("\n"))
        }
        reloadIfEnabled()
    }

    /** generate_amnezia_packets (dialog_manage_routes.cpp): picking the amnezia mode without packets makes them. */
    private fun generateAmneziaPackets() {
        if (amneziaPending) return
        amneziaPending = true
        validation.refresh()
        lifecycleScope.launch {
            val result = WarpClient.generateCamouflage()
            amneziaPending = false
            packetsGenerated(result)
            if (result.isSuccess && DataStore.warpMode == WarpClient.MODE_AMNEZIA) reloadIfEnabled()
        }
    }

    /** New packets are saved at once; a failure keeps the old ones and is shown on the mode row. */
    private fun packetsGenerated(result: Result<List<String>>) {
        result.onSuccess { DataStore.warpAmneziaPackets = it }
        amneziaError = result.exceptionOrNull()?.readableMessage.orEmpty()
        validation.refresh()
    }

    private fun setText(setting: SettingsRegistry.Setting<*>, value: String) {
        pref<EditTextPreference>(setting.key).text = value
    }

    private fun reloadIfEnabled() {
        if (DataStore.enableWarp) needReload()
    }

    private fun trimmedText(key: String) {
        val preference = pref<EditTextPreference>(key)
        preference.setOnPreferenceChangeListener { _, newValue ->
            val raw = newValue?.toString().orEmpty()
            val value = raw.trim()
            if (value != preference.text) reloadIfEnabled()
            if (value != raw) {
                preference.text = value
                return@setOnPreferenceChangeListener false
            }
            true
        }
    }

    /** One item per line; commas separate items too, as in the desktop's single-line fields. */
    private fun itemList(key: String) {
        val preference = pref<StringListPreference>(key)
        preference.setOnPreferenceChangeListener { _, newValue ->
            val text = newValue?.toString().orEmpty().split('\n', ',').map { it.trim() }.filter { it.isNotEmpty() }
                .joinToString("\n")
            if (text != preference.text) {
                preference.text = text
                reloadIfEnabled()
            }
            false
        }
    }

    private companion object {
        const val KEY_WIREGUARD = "warpWireGuard"
        const val KEY_MASQUE = "warpMasque"
        const val KEY_GENERATE = "warpGenerate"
        const val KEY_PROFILES = "warpProfiles"
        const val KEY_PROFILE_CREATE = "warpProfileCreate"
        const val KEY_FIND_ADDRESS = "warpFindAddress"
    }
}

/**
 * The Settings › Routing row of the WARP screen, summarised as "On · WireGuard" or "Off"; the summary follows
 * changes made elsewhere on the screen (the route quick switch toggles WARP).
 */
class WarpEntryPreference @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : Preference(context, attrs), OnPreferenceDataStoreChangeListener {

    override fun getSummary(): CharSequence = if (DataStore.enableWarp) {
        context.getString(R.string.warp_state_on, WarpClient.modeName(DataStore.warpMode))
    } else {
        context.getString(R.string.warp_state_off)
    }

    override fun onAttached() {
        super.onAttached()
        DataStore.configurationStore.registerChangeListener(this)
    }

    override fun onDetached() {
        DataStore.configurationStore.unregisterChangeListener(this)
        super.onDetached()
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        if (key == SettingsRegistry.ENABLE_WARP.key || key == SettingsRegistry.WARP_MODE.key) {
            runOnMainDispatcher { notifyChanged() }
        }
    }
}
