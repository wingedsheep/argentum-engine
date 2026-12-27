package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val CogworkSpy = card("Cogwork Spy") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Bird Construct"
    power = 2
    toughness = 1
    oracleText = "Reveal this card as you draft it. You may look at the next card drafted from this booster pack.\n" +
        "Flying"

    draftAbility = DraftAbility.COGWORK_SPY

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Tomasz Jedruszek"
        flavorText = "Paliano's creations provide ample opportunities to plot the downfall of a neighbor."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/661a7927-73ad-4230-a754-ba43b35be149.jpg?1783939368"
        ruling("2014-05-29", "You may look at the card even if it's removed from the draft face down by Cogwork Grinder.")
        ruling("2014-05-29", "If you are the next person to draft from the booster pack (perhaps because of Cogwork Librarian), the first ability doesn't do anything.")
    }
}
