package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val HiredMuscleUpright = card("Hired Muscle") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a ki counter on this creature.\n" +
        "At the beginning of the end step, if there are two or more ki counters on this creature, you may flip it."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.AddCounters(CounterType.KI, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.SourceCounterCountAtLeast(CounterType.KI, 2)
        effect = Effects.May(Effects.Flip())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f72260-c8f9-4c44-92b5-23cef6690fdd.jpg?1783944199"
    }
}

private val Scarmaker = card("Scarmaker") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Remove a ki counter from Scarmaker: Target creature gains fear until end of turn. (It can't be blocked except by artifact creatures and/or black creatures.)"

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.KI)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FEAR, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "69"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28f72260-c8f9-4c44-92b5-23cef6690fdd.jpg?1783944199"
    }
}

val HiredMuscle: CardDefinition = CardDefinition.flipCard(
    unflipped = HiredMuscleUpright,
    flipped = Scarmaker
)
