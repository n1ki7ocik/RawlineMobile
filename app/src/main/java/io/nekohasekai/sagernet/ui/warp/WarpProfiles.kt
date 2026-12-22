package app.rawline.mobile.ui.warp

import app.rawline.mobile.database.GroupRepo
import app.rawline.mobile.database.ProfileManager
import app.rawline.mobile.database.ProxyEntity
import app.rawline.mobile.database.ProxyGroup
import app.rawline.mobile.database.SagerDatabase
import app.rawline.mobile.outbound.Outbound
import app.rawline.mobile.outbound.config.WarpHop
import app.rawline.mobile.outbound.types.Chain
import app.rawline.mobile.outbound.types.Masque
import app.rawline.mobile.outbound.types.WireGuard
import app.rawline.mobile.outbound.types.WireGuardPeer
import app.rawline.mobile.outbound.QtStrings

/** WARP identities of their own (the desktop's MakeWarpProfile): ordinary profiles for chains and routing rules. */
object WarpProfiles {

    const val GROUP = "WARP"
    private const val PEER_KEY = "bmXOC+F1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo="
    private const val HOST_SUFFIX = ".cloudflareclient.com"

    /** [mode] is a warp_mode; [packets] are the AmneziaWG I1-I5. */
    fun outbound(mode: String, name: String, identity: WarpClient.Identity, packets: List<String>): Outbound {
        if (mode == WarpClient.TUNNEL_MASQUE) return Masque().apply {
            this.name = name.trim()
            val (host, port) = WarpHop.splitEndpoint(identity.endpoint, 443)
            server = host
            serverPort = port
            private_key = identity.privateKey.trim()
            peer_public_key = identity.peerPublicKey.trim()
            address = identity.addresses.toMutableList()
            mtu = 1280
        }
        return WireGuard().apply {
            this.name = name.trim()
            val (host, port) = WarpHop.splitEndpoint(identity.endpoint, 2408)
            server = host
            serverPort = port
            private_key = identity.privateKey.trim()
            address = identity.addresses.toMutableList()
            mtu = 1280
            peer = WireGuardPeer().also {
                it.public_key = identity.peerPublicKey.trim()
                it.address = host
                it.port = port
                it.reserved = identity.reserved.mapTo(ArrayList()) { value -> QtStrings.toInt(value) }
                it.persistent_keepalive = "10"
            }
            if (mode == WarpClient.MODE_AMNEZIA) WarpHop.applyCamouflage(this, packets)
        }
    }

    /** Whether the profile is a WARP one, wherever it came from. */
    fun isWarp(outbound: Outbound): Boolean = when (outbound) {
        is Masque -> true
        is WireGuard -> outbound.peer.let {
            it.public_key.trim() == PEER_KEY || it.address.trim().endsWith(HOST_SUFFIX, ignoreCase = true)
        }
        else -> false
    }

    fun modeName(outbound: Outbound): String = WarpClient.modeName(
        when {
            outbound is Masque -> WarpClient.TUNNEL_MASQUE
            outbound is WireGuard && outbound.enable_amnezia -> WarpClient.MODE_AMNEZIA
            else -> WarpClient.TUNNEL_WIREGUARD
        }
    )

    /** Off the main thread. */
    fun all(): List<ProxyEntity> = SagerDatabase.proxyDao.getByTypes(listOf("wireguard", "masque")).filter { isWarp(it.outbound) }

    fun nextName(taken: Collection<String>): String = generateSequence(1) { it + 1 }.map { "WARP $it" }.first { it !in taken }

    /** Saves [outbound] to the WARP group; with [server] also a chain that dials the server first and leaves through WARP. */
    suspend fun save(outbound: Outbound, server: ProxyEntity?): ProxyEntity {
        // A subscription's update would remove the profile.
        val group = GroupRepo.all().firstOrNull { !it.isSubscription && !it.archive && it.name == GROUP }
            ?: GroupRepo.add(ProxyGroup(name = GROUP))
        val saved = ProfileManager.createProfile(group.id, outbound)
        if (server != null) ProfileManager.createProfile(group.id, Chain().apply {
            name = server.displayName() + " + " + outbound.name
            list = arrayListOf(server.id, saved.id)
        })
        return saved
    }
}
