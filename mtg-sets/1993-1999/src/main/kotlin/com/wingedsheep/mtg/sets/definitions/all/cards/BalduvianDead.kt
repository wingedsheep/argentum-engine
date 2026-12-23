package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BalduvianDead = card("Balduvian Dead") {
    manaCost = "{3}{B}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 3
    oracleText = "{2}{R}, Exile a creature card from your graveyard: Create a 3/1 black and red Graveborn creature " +
        "token with haste. Sacrifice it at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{R}"),
            Costs.ExileFromGraveyard(1, GameObjectFilter.Creature)
        )
        effect = Effects.CreateToken(
            power = 3,
            toughness = 1,
            colors = setOf(Color.BLACK, Color.RED),
            creatureTypes = setOf("Graveborn"),
            keywords = setOf(Keyword.HASTE),
            sacrificeAtStep = Step.END,
        )
        description = "{2}{R}, Exile a creature card from your graveyard: Create a 3/1 black and red Graveborn creature token with haste. Sacrifice it at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Mike Kimble"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fac1875a-feab-4213-aa15-69892b7df58b.jpg?1783947192"
        ruling("2008-10-01", "If the ability is activated during a turn’s Ending phase (after any “at the beginning of the End step” triggers would have triggered that turn), the Graveborn token will remain on the battlefield until the following turn’s End step.")
    }
}
