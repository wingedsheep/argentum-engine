package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SivvisValor = card("Sivvi's Valor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If you control a Plains, you may tap an untapped creature you control rather than pay this " +
        "spell's mana cost.\n" +
        "All damage that would be dealt to target creature this turn is dealt to you instead."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.TapPermanents(filter = GameObjectFilter.Creature)),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Plains"))
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(t),
            redirectTo = EffectTarget.Controller,
            scope = RedirectScope.CONTINUOUS
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d15f7b5-5070-4742-a05c-623822d874fb.jpg?1783945840"
    }
}
