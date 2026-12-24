package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CraterHellion = card("Crater Hellion") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hellion Beast"
    power = 6
    toughness = 6
    oracleText = "Echo {4}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, it deals 4 damage to each other creature."

    echo(ManaCost.parse("{4}{R}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter.AllOtherCreatures, Effects.DealDamage(4, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "179"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/2382e525-1750-484a-bf95-dbb42bbb30ae.jpg?1783946333"
    }
}
