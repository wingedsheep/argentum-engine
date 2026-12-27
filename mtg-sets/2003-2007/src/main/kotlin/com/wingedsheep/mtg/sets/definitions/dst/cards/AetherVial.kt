package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AetherVial = card("Aether Vial") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, you may put a charge counter on this artifact.\n" +
        "{T}: You may put a creature card with mana value equal to the number of charge counters on this " +
        "artifact from your hand onto the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.manaValueEqualsDynamic(
                DynamicAmounts.countersOnSelf(CounterType.CHARGE)
            ),
            prompt = "You may put a creature card with the matching mana value onto the battlefield"
        )
        description = "Put a creature card with mana value equal to the number of charge counters onto the battlefield"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/741c479b-5e92-4837-9673-9bc72aa11d26.jpg?1783944432"
        ruling("2017-11-17", "If Aether Vial leaves the battlefield while its second ability is on the stack, use its last known number of charge counters to determine what you may put from your hand onto the battlefield.")
        ruling("2017-11-17", "If a card in a player's hand has {X} in its mana cost, X is considered to be 0.")
    }
}
