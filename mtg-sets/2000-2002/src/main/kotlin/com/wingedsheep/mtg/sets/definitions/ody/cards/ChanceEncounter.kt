package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChanceEncounter = card("Chance Encounter") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you win a coin flip, put a luck counter on this enchantment.\n" +
        "At the beginning of your upkeep, if this enchantment has ten or more luck counters on it, you win " +
        "the game."

    triggeredAbility {
        trigger = Triggers.you.flipsCoin(won = true)
        effect = Effects.AddCounters(CounterType.LUCK, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceCounterCountAtLeast(CounterType.LUCK, 10)
        effect = Effects.WinGame()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "182"
        artist = "Mark Brill"
        flavorText = "The more unlikely the victory, the more memorable the success."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57817159-de10-4a68-83e1-971fa9cfee2c.jpg?1783945233"
        ruling("2009-02-01", "You can only win a coin flip if you are the player flipping the coin. Your opponent losing a flip does not count as you winning one.")
    }
}
