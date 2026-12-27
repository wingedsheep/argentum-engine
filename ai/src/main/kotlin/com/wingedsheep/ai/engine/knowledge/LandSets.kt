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

    /** Share of its ask a land needs filled to be played: two copies of each other Urza land, two more Loci. */
    const val ASSEMBLED = 2.0 / 3.0

    /** Copies of one land a deck plays. */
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
            .mapValuesTo(LinkedHashMap()) { (_, copies) -> copies.take(COPIES) }
        while (names.isNotEmpty()) {
            val picked = (0 until COPIES).flatMap { copy -> names.values.mapNotNull { it.getOrNull(copy) } }.take(room)
            val counts = DeckSynergy.counts(played + picked.map(profile))
            val shares = names.mapValues { (_, copies) -> DeckSynergy.fedShare(profile(copies.first()), counts) }
            val least = shares.minBy { it.value }
            if (least.value >= ASSEMBLED - ROUNDING) return picked
            names.remove(least.key)
        }
        return emptyList()
    }

    private const val ROUNDING = 1e-9
}
