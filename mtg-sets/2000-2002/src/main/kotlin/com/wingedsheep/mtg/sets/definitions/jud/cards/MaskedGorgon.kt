package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MaskedGorgon = card("Masked Gorgon") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Gorgon"
    power = 5
    toughness = 5
    oracleText = "Green creatures and white creatures have protection from Gorgons.\n" +
        "Threshold — This creature has protection from green and from white as long as there are seven or more cards in your graveyard."

    staticAbility {
        ability = GrantProtectionFromToGroup(
            ProtectionScope.Subtype("Gorgon"),
            GroupFilter(GameObjectFilter.Creature.withAnyColor(Color.GREEN, Color.WHITE)),
        )
    }

    for (color in listOf(Color.GREEN, Color.WHITE)) {
        staticAbility {
            condition = Conditions.CardsInGraveyardAtLeast(7)
            ability = GrantProtection(color, GroupFilter.source())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Matthew D. Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d62728b-b834-4fa8-aed5-6348033ee69c.jpg"
    }
}
