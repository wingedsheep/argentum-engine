package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val XiraTheGoldenSting = card("Xira, the Golden Sting") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Insect Assassin"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "Whenever Xira attacks, put an egg counter on another target creature without an egg counter on " +
        "it. When that creature dies, if it has an egg counter on it, draw a card and create a 1/1 black " +
        "Insect creature token with flying."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.other().withoutCounter(CounterType.EGG))
        effect = Effects.AddCounters(CounterType.EGG, 1, t) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.matching(GameObjectFilter.Any.withCounter(CounterType.EGG)).dies(),
                watchedTarget = t,
                expiry = DelayedTriggerExpiry.Never,
                fireOnce = true,
                effect = Effects.DrawCards(1) then Effects.CreateToken(
                    power = 1, toughness = 1,
                    creatureTypes = setOf("Insect"),
                    colors = setOf(Color.BLACK),
                    keywords = setOf(Keyword.FLYING),
                    imageUri = "https://cards.scryfall.io/normal/front/c/4/c41933b2-a91f-4c43-8734-08fc3a392ac2.jpg?1783921130"
                )
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48e60dff-8ac0-4e70-a7a8-a177e9e6847b.jpg?1783921457"
        ruling("2022-09-09", "The delayed triggered ability created as Xira's ability resolves will trigger even if Xira is no longer on the battlefield when that creature dies.")
    }
}
