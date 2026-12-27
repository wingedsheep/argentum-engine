package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ValorMadeReal = card("Valor Made Real") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Target creature can block any number of creatures this turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantStaticAbility(CanBlockAnyNumber(), creature, Duration.EndOfTurn, gainsAbility = false)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Jeff Miracola"
        flavorText = "\"As my father taught, 'Training will raise your shield to the blow, but courage fills the gaps the shield leaves open.'\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3554f9e9-3f09-490a-9284-28c7aefc70d0.jpg?1783943441"
    }
}
