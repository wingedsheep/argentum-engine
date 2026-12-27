package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GhostLitRedeemer = card("Ghost-Lit Redeemer") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "{W}, {T}: You gain 2 life.\n" +
        "Channel — {1}{W}, Discard this card: You gain 4 life."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        effect = Effects.GainLife(2)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.DiscardSelf)
        effect = Effects.GainLife(4)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa90c02d-3090-402e-b74b-fc0358953263.jpg?1783944172"
    }
}
