package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val MjolnirsMight = card("Mjölnir's Might") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Mjölnir's Might deals 4 damage to target player.\n" +
        "Exile the top card of your library. Until the end of your next turn, you may play that card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DealDamage(4, t) then Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "697"
        artist = "Eglė Mosakaitė"
        flavorText = "\"Foul villain! Have at thee and feel the might of Mjölnir!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbf0cc78-15e3-4924-a4c2-96db5c384a89.jpg?1783903047"
    }
}
