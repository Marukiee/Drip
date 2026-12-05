package nl.markmaaktmedia.drip.data

/**
 * The kinds of things the island can show, in the order the person put them: the first one that is going on is the
 * island, the next one its small drop. Paused music is not one of them; it only fills in after everything else.
 */
enum class ShownKind {
    CALL, NAVIGATION, LIVE, MUSIC, PRIVACY, TORCH, CHARGING;

    companion object {
        /** As it always was: a call, then a route, then the other live updates, then music, the camera, the torch, charging. */
        val DEFAULT_ORDER: List<ShownKind> = entries.toList()

        /**
         * The saved order, as names joined by commas. Unknown names (from a newer version) are skipped, a name twice
         * counts once, and a kind the saved order does not know yet (added in a later version) joins in its default place.
         */
        fun parse(saved: String?): List<ShownKind> {
            if (saved.isNullOrBlank()) return DEFAULT_ORDER
            val known = saved.split(',').mapNotNull { name -> entries.firstOrNull { it.name == name.trim() } }.distinct()
            if (known.isEmpty()) return DEFAULT_ORDER
            val order = known.toMutableList()
            for (kind in DEFAULT_ORDER) {
                if (kind in order) continue
                // After the kind that comes before it by default, or first when none of those is placed yet.
                val before = DEFAULT_ORDER.take(DEFAULT_ORDER.indexOf(kind)).lastOrNull { it in order }
                order.add(if (before == null) 0 else order.indexOf(before) + 1, kind)
            }
            return order
        }

        fun format(order: List<ShownKind>): String = order.joinToString(",") { it.name }
    }
}
