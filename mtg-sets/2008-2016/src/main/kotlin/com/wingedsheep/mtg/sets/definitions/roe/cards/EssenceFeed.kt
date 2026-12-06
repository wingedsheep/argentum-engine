package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Essence Feed
 * {5}{B}
 * Sorcery
 *
 * Target player loses 3 life. You gain 3 life and create three 0/1 colorless Eldrazi Spawn
 * creature tokens. They have "Sacrifice this token: Add {C}."
 *
 * Modeling notes:
 *  - "Target player", not "target opponent": [Targets.Player] lets you aim the loss at yourself.
 *  - Only the loss is targeted; the gain and the Spawn go to the caster. The amounts are fixed and
 *    independent — you gain 3 and get three Spawn even if the target had less than 3 life to lose.
 */
val EssenceFeed = card("Essence Feed") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player loses 3 life. You gain 3 life and create three 0/1 colorless Eldrazi " +
        "Spawn creature tokens. They have \"Sacrifice this token: Add {C}.\""

    spell {
        val victim = target(Targets.Player)
        effect = Effects.LoseLife(3, victim) then
            Effects.GainLife(3) then
            Effects.CreateEldraziSpawn(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Daarken"
        flavorText = "Eldrazi grow wherever something else dies."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9cf2116-7ae5-4b6a-830a-919a55235690.jpg?1783941985"
    }
}
