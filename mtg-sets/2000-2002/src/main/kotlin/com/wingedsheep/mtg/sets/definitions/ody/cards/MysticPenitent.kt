package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MysticPenitent = card("Mystic Penitent") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad Mystic"
    power = 1
    toughness = 1
    oracleText = "Vigilance\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1 " +
        "and has flying."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Larry Elmore"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb37f08b-019e-4e6b-8b15-b2971a3b5ebb.jpg?1783945277"
    }
}
