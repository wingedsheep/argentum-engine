package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Stonybrook Schoolmaster — Morningtide #25
 * {2}{W} · Creature — Merfolk Wizard · 1/2
 *
 * Whenever this creature becomes tapped, you may create a 1/1 blue Merfolk Wizard creature token.
 *
 * Any tap counts — attacking, a cost, or an opponent's tap effect.
 */
val StonybrookSchoolmaster = card("Stonybrook Schoolmaster") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature becomes tapped, you may create a 1/1 blue Merfolk Wizard creature token."

    triggeredAbility {
        trigger = Triggers.self.becomesTapped()
        effect = Effects.May(
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.BLUE),
                creatureTypes = setOf("Merfolk", "Wizard"),
                imageUri = "https://cards.scryfall.io/normal/front/5/2/526da544-23dd-42b8-8c00-c3609eea4489.jpg?1783942838",
            ),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Quinton Hoover & Val Mayerik"
        flavorText = "Merrow schools rarely form by design. They come together naturally as eager " +
            "learners surround the wisest teachers."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69fa2293-f398-4ad8-895e-c739ddea56d0.jpg?1783942803"
    }
}
