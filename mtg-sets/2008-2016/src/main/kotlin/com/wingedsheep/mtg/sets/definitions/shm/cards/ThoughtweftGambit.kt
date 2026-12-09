package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Thoughtweft Gambit
 * {4}{W/U}{W/U}
 * Instant
 * Tap all creatures your opponents control and untap all creatures you control.
 */
val ThoughtweftGambit = card("Thoughtweft Gambit") {
    manaCost = "{4}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Tap all creatures your opponents control and untap all creatures you control."

    spell {
        effect = Patterns.Group.tapAll(GroupFilter.AllCreaturesOpponentsControl) then
            Patterns.Group.untapGroup(GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Steve Prescott"
        flavorText = "The kithkin mind-bond is even tighter in Shadowmoor, reinforcing the unity of their community to the point of xenophobia."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7990b23-d460-46e2-bb05-396e2a653429.jpg"
    }
}
