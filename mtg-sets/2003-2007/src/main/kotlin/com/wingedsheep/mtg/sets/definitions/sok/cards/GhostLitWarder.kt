package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GhostLitWarder = card("Ghost-Lit Warder") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{3}{U}, {T}: Counter target spell unless its controller pays {2}.\n" +
        "Channel — {3}{U}, Discard this card: Counter target spell unless its controller pays {4}."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.Tap)
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{2}")
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{U}"), Costs.DiscardSelf)
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{4}")
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Kensuke Okabayashi"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/042b7666-8c58-48e5-8ec3-754611700e75.jpg?1783944164"
    }
}
