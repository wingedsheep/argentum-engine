package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Body Double
 * {4}{U}
 * Creature — Shapeshifter
 * 0/0
 * You may have this creature enter as a copy of any creature card in a graveyard.
 *
 * The choice reads every player's graveyard, targets nothing, and leaves the copied card where it is.
 */
val BodyDouble = card("Body Double") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature card in a graveyard."

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature,
            copyFromZone = Zone.GRAVEYARD,
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Steve Prescott"
        flavorText = "Where the dead outnumbered the living, mimics scavenged faces from the fallen."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d66895b2-07f9-46b1-80e6-2d573e532fc5.jpg?1783943163"
        ruling("2007-02-01", "Treat Body Double as though it were the chosen card entering. Any \"As this card enters,\" \"This card enters with,\" and \"When this card enters\" abilities of the chosen card will work.")
        ruling("2007-02-01", "You don't have to choose a card to copy. If you don't, Body Double enters as a 0/0 creature and is probably put into your graveyard immediately, unless something is increasing its toughness to keep it alive.")
        ruling("2007-02-01", "If Body Double copies a Vesuvan Shapeshifter which then copies another creature and then is somehow turned face down, the Body Double is now a face-down Vesuvan Shapeshifter and may be turned face up via its Morph ability.")
    }
}
