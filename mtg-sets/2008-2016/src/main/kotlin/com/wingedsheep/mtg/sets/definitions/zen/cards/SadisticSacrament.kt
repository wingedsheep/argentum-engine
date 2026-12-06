package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

/**
 * Sadistic Sacrament — Zendikar #110
 * {B}{B}{B} · Sorcery
 * Kicker {7}
 * Search target player's library for up to three cards, exile them, then that player shuffles. If this
 * spell was kicked, instead search that player's library for up to fifteen cards, exile them, then that
 * player shuffles.
 *
 * The caster searches (the searcher stays `You`); kicked or not, it is one search of up to N cards.
 */
val SadisticSacrament = card("Sadistic Sacrament") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Kicker {7} (You may pay an additional {7} as you cast this spell.)\n" +
        "Search target player's library for up to three cards, exile them, then that player shuffles. " +
        "If this spell was kicked, instead search that player's library for up to fifteen cards, " +
        "exile them, then that player shuffles."

    keywordAbility(KeywordAbility.kicker("{7}"))

    spell {
        val player = target(Targets.Player)
        fun searchAndExile(count: Int, prompt: String) = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(Zone.LIBRARY, player.asPlayer, GameObjectFilter.Any),
                search = true
            )
            val exiled = chooseUpTo(count, from = searchable, chooser = Chooser.Controller, prompt = prompt)
            exile(exiled, player.asPlayer)
            run(Effects.ShuffleLibrary(player))
            run(EmitLibrarySearchedEventEffect)
        }
        effect = Effects.If(
            condition = WasKicked,
            then = searchAndExile(15, "Choose up to fifteen cards to exile"),
            otherwise = searchAndExile(3, "Choose up to three cards to exile")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3d82fd7-6af1-4a97-9d51-486a41224b35.jpg?1783942149"
    }
}
