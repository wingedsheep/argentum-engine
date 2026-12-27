package com.wingedsheep.mtg.sets.definitions.ymkm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.collectEvidence
import com.wingedsheep.sdk.model.Rarity

val SpotlightFalcon = card("Spotlight Falcon") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Bird"
    power = 4
    toughness = 3
    oracleText = "As an additional cost to cast this spell, you may collect evidence 5.\n" +
        "Flying\n" +
        "When this creature enters, if evidence was collected, conjure a card named Spotlight Falcon into your hand."

    collectEvidence(5)

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasEvidenceCollected
        effect = Effects.Conjure("Spotlight Falcon")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Julia Metzger"
        flavorText = "\"It's the newest model—10 percent lighter and 20 percent more expensive!\"\n—Kylox"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/0331d326-36b3-47fd-b6bd-c87a241f1995.jpg?1793873617"
    }
}
