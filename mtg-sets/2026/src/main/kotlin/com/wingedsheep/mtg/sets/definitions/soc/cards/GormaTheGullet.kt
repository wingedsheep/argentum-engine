package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GormaTheGullet = card("Gorma, the Gullet") {
    manaCost = "{1}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Pest Frog"
    power = 1
    toughness = 1
    oracleText = "Lifelink\n" +
        "Whenever another creature you control dies, put a +1/+1 counter on Gorma.\n" +
        "Nontoken creatures you control enter with an additional +1/+1 counter on them for each creature " +
        "that died under your control this turn."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    replacementEffect(EntersWithDynamicCounters(
        count = DynamicAmounts.creaturesDiedThisTurn(),
        otherOnly = true,
        appliesTo = EventPattern.ZoneChangeEvent(
            filter = GameObjectFilter.Creature.youControl().nontoken(),
            to = Zone.BATTLEFIELD
        )
    ))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86f97dd8-8647-4938-aee0-690bb715f88b.jpg?1783903868"
        ruling("2026-03-20", "In the case where Gorma and one or more other creatures enter at the same time, those creatures won't enter with additional +1/+1 counters, even if one or more creatures died under your control this turn.")
    }
}
