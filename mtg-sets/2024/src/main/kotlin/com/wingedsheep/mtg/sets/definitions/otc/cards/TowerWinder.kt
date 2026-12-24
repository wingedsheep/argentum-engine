package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TowerWinder = card("Tower Winder") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 1
    toughness = 1
    oracleText = "Reach, deathtouch\n" +
        "When this creature enters, search your library and/or graveyard for a card named Command Tower, " +
        "reveal it, and put it into your hand. If you search your library this way, shuffle."

    keywords(Keyword.REACH, Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.searchLibraryAndOrGraveyard(GameObjectFilter.Any.named("Command Tower"), reveal = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Kekai Kotaki"
        flavorText = "The tower guards eventually gave up, figuring it was better at the job anyway."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97bf6a6a-e377-4f42-84dd-baf6055c0fb1.jpg?1783911961"
    }
}
