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
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaveIn = card("Cave-In") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "You may exile a red card from your hand rather than pay this spell's mana cost.\n" +
        "Cave-In deals 2 damage to each creature and each player."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(count = 1, filter = GameObjectFilter.Any.withColor(Color.RED), fromZone = CostZone.HAND)
        )
    )

    spell {
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(2, EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(2, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "180"
        artist = "Mark Tedin"
        flavorText = "One fleet was gone; others were poised."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/440d9d26-f304-467d-af79-914cc65f082e.jpg?1783945942"
    }
}
