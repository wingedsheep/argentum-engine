package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val KrovikanFetish = card("Krovikan Fetish") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw a card at the beginning of the next turn's upkeep.\n" +
        "Enchanted creature gets +1/+1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Heather Hudson"
        flavorText = "Some Krovikans find strength in the ears and eyes of their victims and wear such fetishes into battle."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/844e73e6-b201-4b2e-b46a-b719484fba0e.jpg?1783947500"
        ruling("2005-08-01", "You do not get a card if the target becomes illegal and Krovikan Fetish doesn't resolve. This is because it never successfully enters.")
        ruling("2005-08-01", "If it is moved to a new creature by something that moves Auras, the controller of the Fetish does not get to draw another card.")
    }
}
