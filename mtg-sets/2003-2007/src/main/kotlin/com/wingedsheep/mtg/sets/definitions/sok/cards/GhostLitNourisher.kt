package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GhostLitNourisher = card("Ghost-Lit Nourisher") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "{2}{G}, {T}: Target creature gets +2/+2 until end of turn.\n" +
        "Channel — {3}{G}, Discard this card: Target creature gets +4/+4 until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.DiscardSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 4, t)
        activateFromZone = Zone.HAND
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Tsutomu Kawade"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4becdbb-9089-4c54-a681-6510d90cc99e.jpg?1783944138"
    }
}
