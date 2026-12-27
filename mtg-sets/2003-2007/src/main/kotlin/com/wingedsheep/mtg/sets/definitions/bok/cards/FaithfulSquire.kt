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

private val FaithfulSquireUpright = card("Faithful Squire") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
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
        collectorNumber = "3"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/758abd53-6ad2-406e-8615-8e48678405b4.jpg?1783944216"
    }
}

private val KaisoMemoryOfLoyalty = card("Kaiso, Memory of Loyalty") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Remove a ki counter from Kaiso: Prevent all damage that would be dealt to target creature this turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.KI)
        val t = target(TargetFilter.Creature)
        effect = Effects.PreventDamage(target = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/758abd53-6ad2-406e-8615-8e48678405b4.jpg?1783944216"
    }
}

val FaithfulSquire: CardDefinition = CardDefinition.flipCard(
    unflipped = FaithfulSquireUpright,
    flipped = KaisoMemoryOfLoyalty
)
