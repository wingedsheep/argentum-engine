package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val ArchdemonOfPaliano = card("Archdemon of Paliano") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 4
    oracleText = "Draft this card face up.\n" +
        "As long as this card is face up during the draft, you can't look at booster packs and must draft cards at random. After you draft three cards this way, turn this card face down. (You may look at cards as you draft them.)\n" +
        "Flying"

    draftAbility = DraftAbility.ARCHDEMON_OF_PALIANO

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/632122b0-6525-4b41-840f-4fd5bea2f0ea.jpg?1783937355"
        ruling("2016-08-23", "If you have more than one face-up Archdemon of Paliano, keep track of the number of cards you've drafted at random for each one. Each card you draft at random counts toward the demands of all your Archdemons. While you're doing this, consider carefully why the Archdemon seems to favor you.")
        ruling("2016-08-23", "Once Archdemon of Paliano is turned face down, you may look at booster packs and draft cards as normal.")
        ruling("2016-08-23", "After you draft a card at random, look at it to determine whether it needs to be revealed as it's drafted or drafted face up. If it does, follow its instructions as normal.")
    }
}
