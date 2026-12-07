package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithRevealCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Arsenal Thresher
 * {2}{W/B}{U}
 * Artifact Creature — Construct
 * 2/2
 * As this creature enters, you may reveal any number of other artifact cards from your hand.
 * This creature enters with a +1/+1 counter on it for each card revealed this way.
 *
 * The Amplify-style as-enters reveal with an artifact filter: the Thresher itself is on the
 * stack while the reveal is chosen, so every artifact card in hand is an "other" one.
 */
val ArsenalThresher = card("Arsenal Thresher") {
    manaCost = "{2}{W/B}{U}"
    colorIdentity = "WUB"
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "As this creature enters, you may reveal any number of other artifact cards from your hand. " +
        "This creature enters with a +1/+1 counter on it for each card revealed this way."

    replacementEffect(
        EntersWithRevealCounters(
            filter = GameObjectFilter.Artifact,
            countersPerReveal = 1
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f63c72f4-fbce-41c5-a46f-bfe4d1833965.jpg?1783942412"
    }
}
