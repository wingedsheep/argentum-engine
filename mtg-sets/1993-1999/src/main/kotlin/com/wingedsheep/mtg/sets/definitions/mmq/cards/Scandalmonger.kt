package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule

val Scandalmonger = card("Scandalmonger") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Boar Monger"
    power = 3
    toughness = 3
    oracleText = "{2}: Target player discards a card. Any player may activate this ability but only as a sorcery."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(Targets.Player)
        effect = Effects.Discard(1, t)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "158"
        artist = "Matt Cavotta"
        flavorText = "Silence costs extra. Breaking it costs extra still."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10c97baa-9bc0-4894-867c-ad1f56c469fd.jpg?1783945946"
    }
}
