package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stronghold Discipline
 * {2}{B}{B}
 * Sorcery
 * Each player loses 1 life for each creature they control.
 *
 * `ForEachPlayer(Each)` rebinds "you" to the visited player, so `creaturesYouControl()` counts
 * *that* player's creatures and `EffectTarget.Controller` is that player (same shape as Batwing Brume).
 */
val StrongholdDiscipline = card("Stronghold Discipline") {
    manaCost = "{2}{B}{B}"
    typeLine = "Sorcery"
    oracleText = "Each player loses 1 life for each creature they control."

    spell {
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.LoseLife(DynamicAmounts.creaturesYouControl(), EffectTarget.Controller),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Li Tie"
        flavorText = "\"Crovax never passes up an opportunity to cause widespread misery.\"\n—Belbe"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46fa5472-5341-47cd-884e-fe2fcca12c0d.jpg"
    }
}
