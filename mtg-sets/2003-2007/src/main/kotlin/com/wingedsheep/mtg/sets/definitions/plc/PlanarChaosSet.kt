package com.wingedsheep.mtg.sets.definitions.plc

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
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Planar Chaos (2007)
 *
 * The second set of the Time Spiral block: an alternate-reality Dominaria where 45 "colour-shifted"
 * cards replay older cards in other colours, alongside suspend, vanishing, echo and split cards.
 *
 * Set Code: PLC
 * Release Date: 2007-02-02
 */
object PlanarChaosSet : MtgSet {

    override val code = "PLC"
    override val displayName = "Planar Chaos"
    override val releaseDate = "2007-02-02"
    override val block = "Time Spiral"

    /** Planar Chaos printed no basic lands; its drafts and sealed pools used Time Spiral's. */
    override val basicLandsFallbackCode = "TSP"

    /**
     * Draft Booster: 8 commons, 2 uncommons and a rare from the 120 ordinary cards (40 / 40 / 40), then
     * 3 colour-shifted commons and 1 colour-shifted uncommon or rare from the 45-card colour-shifted sheet
     * (20 / 15 / 10). The colour-shifted uncommon/rare sheet prints each uncommon twice and each rare once,
     * so that slot is an uncommon three packs in four. No mythics in 2007, no basic land slot (Time Spiral's
     * are supplied at deck building — see [basicLandsFallbackCode]); the foil that replaced a common in
     * 9 packs of 40 is cosmetic and not modelled. Figures from mtg.wtf/pack/plc.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        val colourShifted = SheetSelector.Named(COLOUR_SHIFTED)
        val colourShiftedCommon = DedicatedSlot(colourShifted, mapOf(Rarity.COMMON to 1.0))
        DedicatedSlotBooster(
            base = StandardBooster(commons = 8, uncommons = 2, mythicChance = 0.0, commonOfEachColorChance = 0.0),
            slots = listOf(
                colourShiftedCommon,
                colourShiftedCommon,
                colourShiftedCommon,
                DedicatedSlot(
                    colourShifted,
                    mapOf(Rarity.UNCOMMON to 15.0 / 20, Rarity.RARE to 10.0 / 40),
                    mythicChance = 0.0,
                ),
            ),
        )
    }

    override val tokenArt: List<TokenPrinting> = listOf(
        // TTSR #11
        TokenPrinting(
            name = "Insect",
            imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff2e2bd-b8e9-4563-85ad-fdbb0607fb7c.jpg?1783927694",
        ),
        // TTSR #13
        TokenPrinting(
            name = "Saproling",
            imageUri = "https://cards.scryfall.io/normal/front/e/d/ed58cd8c-b11a-4109-b789-0eb92eaf0184.jpg?1783927694",
        ),
    )

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /** The 45 colour-shifted cards, which shared their own print sheet (Scryfall `set:plc frame:colorshifted`). */
    val COLOUR_SHIFTED: Set<String> = setOf(
        // Commons
        "Bog Serpent", "Brute Force", "Essence Warden", "Fa'adiyah Seer", "Gossamer Phantasm", "Healing Leaves",
        "Mana Tithe", "Melancholy", "Merfolk Thaumaturgist", "Piracy Charm", "Primal Plasma", "Prodigal Pyromancer",
        "Rathi Trapper", "Revered Dead", "Seal of Primordium", "Simian Spirit Guide", "Sinew Sliver", "Skirk Shaman",
        "Sunlance", "Vampiric Link",
        // Uncommons
        "Blood Knight", "Calciderm", "Dunerider Outlaw", "Frozen Aether", "Harmonize", "Hedge Troll", "Keen Sense",
        "Kor Dirge", "Malach of the Dawn", "Mycologist", "Ovinize", "Pyrohemia", "Reckless Wurm", "Riptide Pilferer",
        "Shrouded Lore",
        // Rares
        "Damnation", "Gaea's Anthem", "Groundbreaker", "Mesa Enchantress", "Molten Firebird", "Null Profusion",
        "Porphyry Nodes", "Serendib Sorcerer", "Serra Sphinx", "Shivan Wumpus",
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.plc.cards"
}
