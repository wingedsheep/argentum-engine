package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShiningShoal = card("Shining Shoal") {
    manaCost = "{X}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant — Arcane"
    oracleText = "You may exile a white card with mana value X from your hand rather than pay this spell's mana cost.\n" +
        "The next X damage that a source of your choice would deal to you and/or creatures you control this turn is dealt to any target instead."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                filter = GameObjectFilter.Any.withColor(Color.WHITE).manaValueEqualsX(),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val t = target(Targets.Any)
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = EffectTarget.Controller,
            redirectTo = t,
            dynamicAmount = DynamicAmounts.xValue(),
            protectedFilter = GameObjectFilter.Creature.youControl(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78ca16f8-336a-444b-9f78-e97a3f20a3bc.jpg?1783944211"
        ruling("2005-02-01", "The redirection protects both you and your creatures from the source. If the source would deal more than X damage to multiple objects, you decide which damage is redirected until X is used up. For example, your opponent casts a spell that deals 1 damage to you and 1 damage to two of your creatures. If you cast Shining Shoal with X = 2, you can have damage to you and one creature redirected to the target, or you could have damage to both creatures redirected.")
        ruling("2005-02-01", "If the player or creature that was targeted is no longer playing or on the battlefield when the damage would occur, the damage isn’t redirected.")
    }
}
