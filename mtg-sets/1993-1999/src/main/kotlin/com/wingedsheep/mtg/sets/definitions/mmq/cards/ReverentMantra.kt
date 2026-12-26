package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReverentMantra = card("Reverent Mantra") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You may exile a white card from your hand rather than pay this spell's mana cost.\n" +
        "Choose a color. All creatures gain protection from the chosen color until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(Costs.additional.ExileCards(
            count = 1, filter = GameObjectFilter.Any.withColor(Color.WHITE), fromZone = CostZone.HAND
        ))
    )

    spell {
        effect = Effects.ChooseColorThen(
            Effects.ForEachInGroup(
                GroupFilter.AllCreatures,
                Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48364e19-a3ea-4980-925f-7918e57315f1.jpg?1783945974"
    }
}
