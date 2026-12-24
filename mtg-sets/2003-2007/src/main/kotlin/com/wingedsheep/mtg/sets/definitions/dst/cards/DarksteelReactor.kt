package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DarksteelReactor = card("Darksteel Reactor") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Indestructible (Effects that say \"destroy\" don't destroy this artifact.)\n" +
        "At the beginning of your upkeep, you may put a charge counter on this artifact.\n" +
        "When this artifact has twenty or more charge counters on it, you win the game."

    keywords(Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    stateTriggeredAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.CHARGE, 20)
        effect = Effects.WinGame()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b2f1e30-7b30-4853-aeac-3b0933d4ac5e.jpg?1783944425"
    }
}
