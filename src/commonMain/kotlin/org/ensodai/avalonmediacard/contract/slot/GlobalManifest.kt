package org.ensodai.avalonmediacard.contract.slot

import kotlinx.serialization.Serializable


@Serializable
data class LayoutNode(
    val nodeId: String,
    val slotId: SlotId,
    val title: String? = null
) {
    constructor(nodeId: String, slotId: SlotId) : this(nodeId, slotId, null)
}

@Serializable
data class ScreenManifest(
    val slots: List<SlotId>,
    val layout: List<LayoutNode> = emptyList()
)

@Serializable
data class GlobalManifest(
    val screens: Map<String, ScreenManifest>
)
