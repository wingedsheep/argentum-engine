package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nightmare Incursion — Eventide #40
 * {5}{B} · Sorcery
 * Search target player's library for up to X cards, where X is the number of Swamps you control, and
 * exile them. Then that player shuffles.
 *
 * The caster searches; X is counted on resolution.
 */
val NightmareIncursion = card("Nightmare Incursion") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search target player's library for up to X cards, where X is the number of Swamps you " +
        "control, and exile them. Then that player shuffles."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, player.asPlayer, GameObjectFilter.Any),
                search = true
            )
            val exiled = chooseUpTo(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Swamp")).count(),
                from = searchable,
                chooser = Chooser.Controller,
                prompt = "Choose up to X cards to exile"
            )
            exile(exiled, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(EmitLibrarySearchedEventEffect)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Chuck Lukacs"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cccd244-9fd4-4f58-85da-af6d235ef7bb.jpg?1783942686"
        ruling("2008-08-01", "The cards are exiled face up, so everyone can see what they are. (This is true of every effect that exiles cards, unless the effect specifically says it exiles those cards face down.)")
    }
}
