package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val CogworkLibrarian = card("Cogwork Librarian") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 3
    toughness = 3
    oracleText = "Draft this card face up.\n" +
        "As you draft a card, you may draft an additional card from that booster pack. If you do, put this card into that booster pack."

    draftAbility = DraftAbility.COGWORK_LIBRARIAN

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Dan Murayama Scott"
        flavorText = "Why wait for answers?"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/453de664-0f09-4772-a626-51d58d1173f3.jpg?1783939368"
        ruling("2014-05-29", "The two cards you draft are drafted one at a time, in case one of the cards cares about when it was drafted or what the next card you draft is.")
        ruling("2014-05-29", "You may use the ability of more than one Cogwork Librarian while drafting from one booster pack. For example you can draft three cards from one booster pack and put two Cogwork Librarians into that booster pack.")
        ruling("2014-05-29", "Cogwork Librarian essentially lets you draft two cards from a booster pack in exchange for putting Cogwork Librarian back into that booster pack.")
    }
}
