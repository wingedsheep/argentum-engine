package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MysticVisionary = card("Mystic Visionary") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad Mystic"
    power = 2
    toughness = 1
    oracleText = "Threshold — This creature has flying as long as there are seven or more cards in your graveyard."

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.FLYING, GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "35"
        artist = "Matt Cavotta"
        flavorText = "\"The aven are heralds of divinity. The greatest glory is to join them in the sky.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48ed1b3d-0f7e-46ff-ada7-ebbd416ecf5b.jpg?1783945275"
    }
}
