package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SokkaSCharge = card("Sokka's Charge") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "During your turn, Allies you control have double strike and lifelink."

    staticAbility {
        ability = GrantKeyword(
            Keyword.DOUBLE_STRIKE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl())
        )
        condition = Conditions.IsYourTurn
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.Creature.withSubtype("Ally").youControl()))
        condition = Conditions.IsYourTurn
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Fahmi Fauzi"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9dd7fc2-1eab-4f73-a4e8-6d7551c73a3e.jpg?1783904839"
    }
}
