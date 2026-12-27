package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ToArms = card("To Arms!") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Untap all creatures you control.\n" +
        "Draw a card."

    spell {
        effect = Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Aleksi Briclot"
        flavorText = "\"The call came, spell-borne through mortar and stone to the ear of every soldier. The call came, and the advantage was ours.\"\n—Lodusz, captain of the watch"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f72d4b7-3b65-411b-a072-8218a0202974.jpg"
    }
}
