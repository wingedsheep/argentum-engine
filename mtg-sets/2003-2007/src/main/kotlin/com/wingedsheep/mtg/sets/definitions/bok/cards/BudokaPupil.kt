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

private val BudokaPupilUpright = card("Budoka Pupil") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Monk"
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
        collectorNumber = "122"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73636ca0-2309-4bb3-9300-8bd0c0bb5b31.jpg?1783944186"
    }
}

private val IchigaWhoTopplesOaks = card("Ichiga, Who Topples Oaks") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 3
    oracleText = "Trample\n" +
        "Remove a ki counter from Ichiga: Target creature gets +2/+2 until end of turn."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.KI)
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73636ca0-2309-4bb3-9300-8bd0c0bb5b31.jpg?1783944186"
    }
}

val BudokaPupil: CardDefinition = CardDefinition.flipCard(
    unflipped = BudokaPupilUpright,
    flipped = IchigaWhoTopplesOaks
)
