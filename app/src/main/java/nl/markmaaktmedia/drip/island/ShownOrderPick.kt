package nl.markmaaktmedia.drip.island

import nl.markmaaktmedia.drip.data.ShownKind

/**
 * What is [going] on, kind by kind in the person's [order]: the first is the island, the second its small drop. A call
 * that [ringing] comes first whatever the order, because it has to be answered.
 */
internal fun inShownOrder(order: List<ShownKind>, going: Map<ShownKind, List<IslandContent>>, ringing: Boolean): List<IslandContent> {
    // A kind missing from the order (it never should be) still shows, in its default place behind the others.
    val kinds = (order + ShownKind.DEFAULT_ORDER).distinct()
    val ordered = if (ringing) listOf(ShownKind.CALL) + (kinds - ShownKind.CALL) else kinds
    return ordered.flatMap { going[it].orEmpty() }
}
