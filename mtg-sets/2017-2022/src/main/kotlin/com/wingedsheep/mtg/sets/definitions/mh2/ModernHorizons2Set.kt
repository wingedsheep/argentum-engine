package com.wingedsheep.mtg.sets.definitions.mh2

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.DedicatedSlot
import com.wingedsheep.sdk.limited.DedicatedSlotBooster
import com.wingedsheep.sdk.limited.SheetSelector
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Modern Horizons 2
 *
 * Set Code: MH2
 */
object ModernHorizons2Set : MtgSet {

    override val code = "MH2"
    override val displayName = "Modern Horizons 2"
    override val releaseDate = "2021-06-18"

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * mtg.wtf/pack/mh2 — the new-to-Modern reprints (#262–303) have their own slot,
     * independent of the ordinary rare. Summing the sheet entries across treatments gives
     * 20 × 16/2375 for a regular mythic and 300:110:13 for the three reprint rarities.
     * Names within a rarity are uniform. Foils replacing commons are not modelled.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        DedicatedSlotBooster(
            base = StandardBooster(commons = 10, mythicChance = 320.0 / 2375),
            slots = listOf(
                DedicatedSlot(
                    SheetSelector.Named(NEW_TO_MODERN_REPRINTS),
                    mapOf(
                        Rarity.UNCOMMON to 300.0 / 423,
                        Rarity.RARE to 110.0 / 423,
                        Rarity.MYTHIC to 13.0 / 423,
                    ),
                ),
            ),
        )
    }

    private val NEW_TO_MODERN_REPRINTS = setOf(
        "Angelic Curator", "Karmic Guide", "Seal of Cleansing", "Solitary Confinement",
        "Soul Snare", "Counterspell", "Sea Drake", "Seal of Removal",
        "Upheaval", "Wonder", "Bone Shredder", "Braids, Cabal Minion",
        "Greed", "Patriarch's Bidding", "Skirge Familiar", "Chance Encounter",
        "Flame Rift", "Goblin Bombardment", "Gorilla Shaman", "Imperial Recruiter",
        "Mogg Salvage", "Enchantress's Presence", "Hunting Pack", "Quirion Ranger",
        "Squirrel Mob", "Titania, Protector of Argoth", "Yavimaya Elder", "Chainer, Nightmare Adept",
        "Fire // Ice", "Mirari's Wake", "Shardless Agent", "Sterling Grove",
        "Vindicate", "Cursed Totem", "Extruder", "Millikin",
        "Nevinyrral's Disk", "Patchwork Gnomes", "Zuran Orb", "Cabal Coffers",
        "Mishra's Factory", "Riptide Laboratory",
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mh2.cards"
}
