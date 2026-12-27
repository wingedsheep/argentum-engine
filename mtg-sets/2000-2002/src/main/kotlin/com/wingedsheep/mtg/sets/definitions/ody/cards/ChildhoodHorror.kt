package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ChildhoodHorror = card("Childhood Horror") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +2/+2 " +
        "and can't block."

    keywords(Keyword.FLYING)

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = CantBlock(GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Larry Elmore"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10c180ea-2d1e-458e-b5d4-e87975eba968.jpg?1783945250"
    }
}
