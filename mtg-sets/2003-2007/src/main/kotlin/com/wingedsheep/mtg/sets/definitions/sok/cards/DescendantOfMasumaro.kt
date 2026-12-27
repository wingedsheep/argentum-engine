package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DescendantOfMasumaro = card("Descendant of Masumaro") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Monk"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, put a +1/+1 counter on this creature for each card in your hand, then remove a +1/+1 counter from this creature for each card in target opponent's hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.cardsInYourHand(), EffectTarget.Self
        ) then Effects.RemoveCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.zone(t.asPlayer, Zone.HAND).count(), EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7512d74-4330-4de7-9c0c-4bb7f37f6066.jpg?1783944141"
        ruling("2005-06-01", "All +1/+1 counters on Descendant of Masumaro are removed, including those put on it by other effects.")
        ruling("2005-06-01", "The counters are added and then removed without a pause for priority or state-based actions being checked in between.")
        ruling("2005-06-01", "Descendant of Masumaro’s printed power and toughness is 1/1, so removing all the +1/+1 counters usually doesn’t reduce the creature’s toughness to 0.")
    }
}
