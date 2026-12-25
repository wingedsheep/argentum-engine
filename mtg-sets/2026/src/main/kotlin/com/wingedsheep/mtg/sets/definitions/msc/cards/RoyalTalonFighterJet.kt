package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility

val RoyalTalonFighterJet = card("Royal Talon Fighter Jet") {
    manaCost = "{X}{W}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Vehicle"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "This Vehicle enters with X +1/+1 counters on it.\n" +
        "Whenever this Vehicle enters or attacks, create a number of 1/1 white Soldier creature tokens " +
        "equal to the number of +1/+1 counters on it.\n" +
        "Crew 2"

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/7/0/70205fb6-7722-4974-a8c6-8909dbb1c96d.jpg?1783902798"
        )
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Sean Vo"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e94da91d-6c76-4909-91e3-2f8d97398654.jpg?1783903295"
    }
}
