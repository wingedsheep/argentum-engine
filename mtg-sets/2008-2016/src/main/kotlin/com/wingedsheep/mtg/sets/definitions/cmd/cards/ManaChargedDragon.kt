package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ManaChargedDragon = card("Mana-Charged Dragon") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, trample\n" +
        "Join forces — Whenever this creature attacks or blocks, each player starting with you may pay any " +
        "amount of mana. This creature gets +X/+0 until end of turn, where X is the total amount of mana " +
        "paid this way."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)
    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Patterns.Mechanic.joinForces { total ->
            run(Effects.ModifyStats(total, DynamicAmounts.fixed(0), EffectTarget.Self))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c5a02b2-849e-467b-b8a7-0c9e352cfb99.jpg?1783941206"
    }
}
