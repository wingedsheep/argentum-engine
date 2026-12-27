package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Floodbringer = card("Floodbringer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "{2}, Return a land you control to its owner's hand: Tap target land."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ReturnToHand(GameObjectFilter.Land))
        val t = target(TargetFilter.Land)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "34"
        artist = "Ittoku"
        flavorText = "\"Such a small thing, a drop of water . . . And yet enough of them together can flood a field, cleanse a mire, or choke a forest.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/0058be07-a8a1-448e-8c3d-61718cb384ec.jpg?1783944208"
        ruling("2005-02-01", "The land Floodbringer returns to its owner’s hand can be the targeted land.")
    }
}
