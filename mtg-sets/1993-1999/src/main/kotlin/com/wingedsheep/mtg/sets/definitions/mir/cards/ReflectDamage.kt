package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.RedirectScope

val ReflectDamage = card("Reflect Damage") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Instant"
    oracleText = "The next time a source of your choice would deal damage this turn, that damage is dealt to that " +
        "source's controller instead."

    spell {
        effect = Effects.RedirectDamageFromChosenSource(
            protectedTarget = null,
            redirectTo = null,
            scope = RedirectScope.NEXT_BATCH
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "277"
        artist = "Ron Spencer"
        flavorText = "From you to me, so me to you.\n—Femeref children's taunt"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a2bf39b-9665-426b-b618-eb731d24a1ee.jpg?1783947050"
    }
}
