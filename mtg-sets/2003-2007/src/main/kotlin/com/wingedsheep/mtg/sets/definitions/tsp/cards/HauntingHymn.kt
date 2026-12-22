package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Haunting Hymn — Time Spiral #112
 * {4}{B}{B} · Instant · Uncommon
 *
 * Target player discards two cards. If you cast this spell during your main phase, that player
 * discards four cards instead.
 *
 * Same shape as [CarefulConsideration]: checked at resolution, [Conditions.YouCastIt] excludes
 * copies (never cast), and [Conditions.IsYourMainPhase] reads the cast-time phase, since a phase
 * can only end with an empty stack. "Your" is the caster's, not the target player's.
 */
val HauntingHymn = card("Haunting Hymn") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target player discards two cards. If you cast this spell during your main phase, " +
        "that player discards four cards instead."

    spell {
        val player = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.All(Conditions.YouCastIt(), Conditions.IsYourMainPhase),
            then = Effects.Discard(4, player),
            otherwise = Effects.Discard(2, player),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "112"
        artist = "rk post"
        flavorText = "The hymn's melody has persisted since Tourach's time, but the words changed to invoke the phobias of each listener."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8163a9d-5a1b-4d36-b20a-b220207a3b94.jpg?1783943232"
    }
}
