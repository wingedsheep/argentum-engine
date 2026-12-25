package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.KeywordAbility

val FellBeastOfMordor = card("Fell Beast of Mordor") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Drake Beast"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Devour 1 (As this creature enters, you may sacrifice any number of creatures. It enters with that " +
        "many +1/+1 counters on it.)\n" +
        "Whenever this creature enters or attacks, target opponent loses X life and you gain X life, where " +
        "X is the number of +1/+1 counters on it."

    keywords(Keyword.FLYING, Keyword.DEVOUR)

    keywordAbility(KeywordAbility.devour(1))

    replacementEffect(EntersWithDevour(multiplier = 1))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), t) then
            Effects.GainLife(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "513"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daa9c5dd-e7d9-4a7b-b75a-897911a3411b.jpg?1783914191"
        ruling("2023-11-03", "If Fell Beast of Mordor isn't on the battlefield as its ability resolves, use the number of +1/+1 counters that were on it when it was last on the battlefield to determine the value of X.")
        ruling("2023-11-03", "Fell Beast of Mordor can't devour creatures entering the battlefield at the same time as it.")
    }
}
