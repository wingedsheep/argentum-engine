package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Magus of the Candelabra
 * {G}
 * Creature — Human Wizard
 * 1/2
 * {X}, {T}: Untap X target lands.
 */
val MagusOfTheCandelabra = card("Magus of the Candelabra") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 2
    oracleText = "{X}, {T}: Untap X target lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.UntapEachTarget()
        description = "{X}, {T}: Untap X target lands."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "203"
        artist = "Terese Nielsen"
        flavorText = "\"What would Urza think, I wonder, if he could hear how the nature mages still snarl at his name, but venerate the work of his apprentice?\"\n—Teferi, to Jhoira"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/960ba1a0-eb35-4622-a7c5-6f9eb1357e23.jpg?1783943211"
    }
}
