package com.clientconnect.mod

/**
 * Fabric mod initializer entry point
 * Called by Fabric loader on mod initialization
 */
object ClientConnectModInitializer {
    fun onInitialize() {
        ClientConnectMod.initialize()
    }
}
