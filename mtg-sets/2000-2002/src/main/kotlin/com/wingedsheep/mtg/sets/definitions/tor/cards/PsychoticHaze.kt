package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Psychotic Haze — Torment #76
 * {2}{B}{B} · Instant
 *
 * Psychotic Haze deals 1 damage to each creature and each player.
 * Madness {1}{B}
 */
val PsychoticHaze = card("Psychotic Haze") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Psychotic Haze deals 1 damage to each creature and each player.\n" +
        "Madness {1}{B} (If you discard this card, discard it into exile. When you do, cast it " +
        "for its madness cost or put it into your graveyard.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(1, EffectTarget.IterationEntity),
        ) then Effects.ForEachPlayer(
            Player.Each,
            listOf(Effects.DealDamage(1, EffectTarget.Controller)),
        )
    }

    madness("{1}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d3f6cd2-0138-40e7-a975-3f7c68db0d93.jpg?1783945154"
    }
}
