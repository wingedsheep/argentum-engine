package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val IllusionaryInformant = card("Illusionary Informant") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Illusion"
    power = 1
    toughness = 3
    oracleText = "Draft this card face up.\n" +
        "During the draft, you may turn this card face down. If you do, look at the next card drafted by a player of your choice.\n" +
        "Flying"

    draftAbility = DraftAbility.ILLUSIONARY_INFORMANT

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/766150d9-c795-4675-a849-a388e8ae148d.jpg?1783937358"
        ruling("2016-08-23", "Once a player has put a card into their pile of drafted cards, it's too late to turn Illusionary Informant face down to look at that card. As a courtesy, you should alert the player as soon as they are passed the booster pack.")
    }
}
