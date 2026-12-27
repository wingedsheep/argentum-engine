package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GhostLitRaider = card("Ghost-Lit Raider") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "{2}{R}, {T}: This creature deals 2 damage to target creature.\n" +
        "Channel — {3}{R}, Discard this card: It deals 4 damage to target creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(2, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{R}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/4280a08a-90fe-445e-b49d-1a3b13d3c6e9.jpg?1783944147"
    }
}
