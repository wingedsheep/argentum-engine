package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulsatingIllusion = card("Pulsating Illusion") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "Discard a card: This creature gets +4/+4 until end of turn. Activate only once each turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.DiscardCard
        effect = Effects.ModifyStats(4, 4, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "96"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3297f28-a15d-43dd-a96e-09701d5f9aed.jpg?1783945256"
    }
}
