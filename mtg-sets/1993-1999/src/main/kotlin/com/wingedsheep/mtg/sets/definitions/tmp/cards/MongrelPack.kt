package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MongrelPack = card("Mongrel Pack") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dog"
    power = 4
    toughness = 1
    oracleText = "When this creature dies during combat, create four 1/1 green Dog creature tokens."

    triggeredAbility {
        trigger = Triggers.self.dies()
        triggerRestriction = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false)
        effect = Effects.CreateToken(1, 1, setOf(Color.GREEN), setOf("Dog"), count = 4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "237"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56b84315-5287-4401-a4c8-34c192423270.jpg?1783946616"
        ruling("2004-10-04", "The Hound tokens are put onto the battlefield if it dies during the combat phase, even if it was not an attacker or blocker.")
    }
}
