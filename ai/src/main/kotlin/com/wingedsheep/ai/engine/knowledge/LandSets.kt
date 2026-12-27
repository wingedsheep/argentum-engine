package com.wingedsheep.ai.engine.knowledge

/**
 * Which lands that want other lands ([CardAsk.namesLandKinds]) a deck should play for each other: the
 * Urza lands, Cloudposts, a Baldur's Gate beside Guildgates.
 *
 * Such a land makes no colour, so each copy costs the deck a basic. That is worth paying only for a
 * set that will be assembled in play, and only out of the lands the deck's colours can spare. A lone
 * Urza's Tower is a worse Wastes.
 */
internal object LandSets {

    /** Share of every kind it asks for a land needs filled to be played: two copies of each other Urza land, two more Loci. */
    const val ASSEMBLED = 2.0 / 3.0

    /** Copies of one land a deck plays, counting any it already holds. */
    private const val COPIES = 4

    /**
     * The [candidates] worth playing in at most [room] land slots beside the lands already [played].
     * Names share the room evenly, and the least assembled one is dropped until every land left is
     * [ASSEMBLED], so a pool with four Cloudposts and one stray Tower plays the Cloudposts.
     */
    fun <T> pick(candidates: List<T>, played: List<SynergyProfile>, room: Int, profile: (T) -> SynergyProfile): List<T> {
        if (room <= 0) return emptyList()
        val names = candidates
            .filter { land -> profile(land).asks.any { it.namesLandKinds } }
            .groupBy { profile(it).card?.name }
            .mapValuesTo(LinkedHashMap()) { (name, copies) ->
                copies.take((COPIES - played.count { it.card?.name == name }).coerceAtLeast(0))
            }
        names.values.removeIf { it.isEmpty() }
        while (names.isNotEmpty()) {
            val picked = (0 until COPIES).flatMap { copy -> names.values.mapNotNull { it.getOrNull(copy) } }.take(room)
            val counts = DeckSynergy.counts(played + picked.map(profile))
            val shares = names.mapValues { (_, copies) -> assembled(profile(copies.first()), counts) }
            val least = shares.minBy { it.value }
            if (least.value >= ASSEMBLED - ROUNDING) return picked
            names.remove(least.key)
        }
        return emptyList()
    }

    /**
     * How assembled [land]'s set is: the share of its *scarcest* kind. Not the mean a pick is scored
     * by: a third Mine doesn't stand in for the second Power Plant.
     */
    private fun assembled(land: SynergyProfile, counts: DeckSynergy.Counts): Double =
        land.asks.filter { it.namesLandKinds }.maxOf { counts.kindShares(it, land).min() }

    private const val ROUNDING = 1e-9
}
