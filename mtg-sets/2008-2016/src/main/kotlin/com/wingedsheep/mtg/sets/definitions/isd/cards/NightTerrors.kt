package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

/**
 * Night Terrors
 * {2}{B}
 * Sorcery
 * Target player reveals their hand. You choose a nonland card from it. Exile that card.
 *
 * Duress's reveal-and-choose pipeline, exiling the chosen card instead of discarding it.
 */
val NightTerrors = card("Night Terrors") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. You choose a nonland card from it. Exile that card."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(player))
            val hand = gather(CardSource.FromZone(Zone.HAND, player.asPlayer))
            val chosen = chooseExactly(
                1,
                from = hand,
                chooser = Chooser.Controller,
                filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to exile",
                alwaysPrompt = true,
                showAllCards = true
            )
            exile(chosen, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Christopher Moeller"
        flavorText = "Innistrad is a place where dreams invade the mind and mere shadows exact a terrible toll."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/5091658c-0314-42ee-87d8-95d3f457c4ab.jpg?1783940951"
        ruling(
            "2014-02-01",
            "If you target yourself with this spell, you must reveal your entire hand to the other " +
                "players just as any other player would."
        )
    }
}
