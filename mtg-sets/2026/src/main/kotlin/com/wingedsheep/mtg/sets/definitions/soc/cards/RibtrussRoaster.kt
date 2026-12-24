package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility

val RibtrussRoaster = card("Ribtruss Roaster") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll Druid"
    power = 3
    toughness = 3
    oracleText = "Devour 1 (As this creature enters, you may sacrifice any number of creatures. This creature " +
        "enters with that many +1/+1 counters on it.)\n" +
        "At the beginning of your end step, create a number of 1/1 black and green Pest creature tokens " +
        "equal to the number of +1/+1 counters on this creature. They have \"When this token dies, you gain " +
        "1 life.\""

    keywords(Keyword.DEVOUR)

    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            creatureTypes = setOf("Pest"),
            colors = setOf(Color.BLACK, Color.GREEN),
            triggeredAbilities = listOf(
                TriggeredAbility.create(
                    trigger = Triggers.self.dies(),
                    effect = Effects.GainLife(1)
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/c/7/c72ceae7-72d6-41dc-82cc-b86e845d7aa6.jpg?1783903568"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Steve Ellis"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/8217100d-8244-4565-97bd-6c0f38c3e2f0.jpg?1783903852"
        ruling("2026-03-20", "If Ribtruss Roaster is no longer on the battlefield when its last ability resolves, use the number of +1/+1 counters that were on it as it last existed on the battlefield to determine how many tokens to create.")
        ruling("2026-03-20", "Ribtruss Roaster can't devour creatures entering at the same time as it.")
    }
}
