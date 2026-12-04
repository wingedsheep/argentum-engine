package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Hunters' Feast
 * {3}{G}
 * Sorcery
 * Any number of target players each gain 6 life.
 *
 * `TargetPlayer(unlimited = true)` iterated with [Effects.ForEachTarget] — the Riverchurn Monument
 * idiom — so each chosen player gains 6 life via `Player.ContextPlayer(0)`.
 */
val HuntersFeast = card("Hunters' Feast") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Any number of target players each gain 6 life."

    spell {
        target(TargetPlayer(unlimited = true))
        effect = Effects.ForEachTarget(
            Effects.GainLife(6, EffectTarget.PlayerRef(Player.ContextPlayer(0)))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "182"
        artist = "Matt Stewart"
        flavorText = "Those who kill a jawspur rhino must prepare spells to lift the carcass—even a dozen " +
            "hunters can't lift its bulk."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fc0c0d2-bae4-4bec-b85c-498db713fd4a.jpg?1783941796"
    }
}
