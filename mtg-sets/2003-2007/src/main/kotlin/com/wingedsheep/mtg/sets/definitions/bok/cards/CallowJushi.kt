package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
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

private val CallowJushiUpright = card("Callow Jushi") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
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
        collectorNumber = "31"
        artist = "Tsutomu Kawade"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca03131a-9bd4-4fba-b95c-90f1831e86e7.jpg?1783944207"
    }
}

private val JarakuTheInterloper = card("Jaraku the Interloper") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 4
    oracleText = "Remove a ki counter from Jaraku: Counter target spell unless its controller pays {2}."

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.KI)
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{2}")
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Tsutomu Kawade"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca03131a-9bd4-4fba-b95c-90f1831e86e7.jpg?1783944207"
    }
}

val CallowJushi: CardDefinition = CardDefinition.flipCard(
    unflipped = CallowJushiUpright,
    flipped = JarakuTheInterloper
)
