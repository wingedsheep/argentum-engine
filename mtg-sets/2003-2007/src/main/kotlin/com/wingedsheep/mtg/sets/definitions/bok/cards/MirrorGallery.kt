package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo

val MirrorGallery = card("Mirror Gallery") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "The \"legend rule\" doesn't apply."

    staticAbility {
        ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Permanent, controllerOnly = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Scott M. Fischer"
        flavorText = "Only in mirrors do heroes find their equal."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00beba34-54cc-4a30-8424-71a1215647a6.jpg?1783944177"
        ruling("2005-02-01", "Mirror Gallery removes the “Legend rule” while it’s on the battlefield. If all Mirror Galleries leave the battlefield, the “Legend rule” will apply the next time state-based actions are performed.")
    }
}
