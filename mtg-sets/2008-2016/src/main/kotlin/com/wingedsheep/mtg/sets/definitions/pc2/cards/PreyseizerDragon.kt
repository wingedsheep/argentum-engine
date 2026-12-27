package com.wingedsheep.mtg.sets.definitions.pc2.cards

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

val PreyseizerDragon = card("Preyseizer Dragon") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Devour 2 (As this creature enters, you may sacrifice any number of creatures. It enters with twice that many +1/+1 counters on it.)\n" +
        "Whenever this creature attacks, it deals damage to any target equal to the number of +1/+1 counters on this creature."

    keywords(Keyword.FLYING, Keyword.DEVOUR)
    keywordAbility(KeywordAbility.devour(2))
    replacementEffect(EntersWithDevour(multiplier = 2))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1c0caa9-f124-4859-881b-72ecaf8084bb.jpg?1783940617"
        ruling("2012-06-01", "Preyseizer Dragon's ability counts the number of +1/+1 counters on it when the ability resolves. It counts any +1/+1 counters, not just ones put on it due to devour.")
    }
}
