package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoratamiMindsweeper = card("Soratami Mindsweeper") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 1
    toughness = 4
    oracleText = "Flying\n" +
        "{2}, Return a land you control to its owner's hand: Target player mills two cards."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ReturnToHand(GameObjectFilter.Land))
        val t = target(Targets.Player)
        effect = Patterns.Library.mill(2, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "52"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c71d1c3-7a8f-404f-a448-cd5cf97ec7de.jpg?1783944204"
    }
}
