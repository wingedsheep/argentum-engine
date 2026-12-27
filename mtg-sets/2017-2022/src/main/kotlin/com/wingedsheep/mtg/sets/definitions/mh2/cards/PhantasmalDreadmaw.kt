package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantasmalDreadmaw = card("Phantasmal Dreadmaw") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dinosaur Illusion"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature becomes the target of a spell or ability, sacrifice it."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Jesper Ejsing"
        flavorText = "\"That was perhaps the most terrifying thing I thought I almost saw.\"\n—Captain Lannery Storm"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7f09ddb-0dec-47a7-92d4-efbeaf8cd85c.jpg?1783926874"
        ruling("2021-06-18", "If Phantasmal Dreadmaw becomes the target of a spell or ability, its ability triggers and goes on the stack on top of that spell or ability. Phantasmal Dreadmaw will be sacrificed before that spell or ability tries to resolve. Unless the spell or ability has another target, it will then be removed from the stack as it tries to resolve for having no legal targets.")
        ruling("2021-06-18", "Countering the spell or ability will not save Phantasmal Dreadmaw from being sacrificed.")
    }
}
