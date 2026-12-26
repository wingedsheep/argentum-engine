package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PuppetsVerdict = card("Puppet's Verdict") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Flip a coin. If you win the flip, destroy all creatures with power 2 or less. If you lose the " +
        "flip, destroy all creatures with power 3 or greater."

    spell {
        effect = Effects.FlipCoin(
            wonEffect = Effects.DestroyAll(GameObjectFilter.Creature.powerAtMost(2)),
            lostEffect = Effects.DestroyAll(GameObjectFilter.Creature.powerAtLeast(3))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "208"
        artist = "Edward P. Beard, Jr."
        flavorText = "\"What was heads again?\"\n—Mercadian magistrate"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/052b743a-456d-49c3-881e-4f30c7645fa5.jpg?1783945934"
    }
}
