package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val Mindslicer = card("Mindslicer") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 3
    oracleText = "When this creature dies, each player discards their hand."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val hands = collectFrom(Player.ActivePlayerFirst) { gather(Zone.HAND, Player.You) }
            discard(hands)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Kev Walker"
        flavorText = "It *is* the thing that goes bump in the night."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/895b1c9b-b1a1-457b-92cd-3469a38b69a3.jpg?1783945243"
    }
}
