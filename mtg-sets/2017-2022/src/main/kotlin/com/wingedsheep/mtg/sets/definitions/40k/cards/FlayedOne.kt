package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FlayedOne = card("Flayed One") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 4
    toughness = 1
    oracleText = "Lifelink\n" +
        "Flesh Flayer — When this creature enters, mill three cards."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.mill(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34★"
        artist = "David Sondered"
        flavorText = "Those suspected of carrying the flayer curse are summarily banished, lest the corruption spread to other Necrons."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6296e73f-52ca-4ebd-b9eb-66ea393679fe.jpg?1783920927"
    }
}
