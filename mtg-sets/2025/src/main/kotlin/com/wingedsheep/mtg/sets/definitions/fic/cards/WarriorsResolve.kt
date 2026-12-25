package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.trainingTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WarriorsResolve = card("Warrior's Resolve") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have training. (Whenever a creature you control attacks with another " +
        "creature with greater power, put a +1/+1 counter on the creature with lesser power.)\n" +
        "At the beginning of your end step, if you control a creature with a +1/+1 counter on it that " +
        "attacked this turn, draw a card."

    staticAbility {
        ability = GrantKeyword(Keyword.TRAINING, GroupFilter.AllCreaturesYouControl)
    }

    staticAbility {
        ability = GrantTriggeredAbility(trainingTriggeredAbility(), GroupFilter.AllCreaturesYouControl)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE).attackedThisTurn())
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "465"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7263ef64-dc8d-4a58-91b9-ff4f718e53ae.jpg?1783904648"
        ruling("2025-10-02", "A creature's training ability triggers only when both that creature and a creature with greater power are declared as attackers. Increasing a creature's power after attackers are declared won't cause a training ability to trigger.")
        ruling("2025-10-02", "Once a creature's training ability has triggered, destroying the other attacking creature or reducing its power won't stop the creature with training from getting a +1/+1 counter.")
        ruling("2025-10-02", "Warrior's Resolve's last ability checks at the moment it would trigger to see if any creatures you currently control with one or more +1/+1 counters on them attacked this turn. If none did, the ability won't trigger at all. It doesn't matter if the creatures had +1/+1 counters on them when they attacked.")
    }
}
