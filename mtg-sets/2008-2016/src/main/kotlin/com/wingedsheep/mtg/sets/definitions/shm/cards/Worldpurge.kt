package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Worldpurge — Shadowmoor #156
 * {4}{W/U}{W/U}{W/U}{W/U} · Sorcery
 *
 * Return all permanents to their owners' hands. Each player chooses up to seven cards in their
 * hand, then shuffles the rest into their library. Each player loses all unspent mana.
 *
 * Each player, in APNAP order, picks the cards they keep from their own hand and shuffles the
 * rest into their library — the library is shuffled even when they keep everything, since the
 * empty-collection shuffle still runs. Finally every player's mana pool is emptied, restricted
 * and combat-duration mana included.
 */
val Worldpurge = card("Worldpurge") {
    manaCost = "{4}{W/U}{W/U}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Sorcery"
    oracleText = "Return all permanents to their owners' hands. Each player chooses up to seven " +
        "cards in their hand, then shuffles the rest into their library. Each player loses all " +
        "unspent mana."

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter.AllPermanents) then
            Effects.Pipeline {
                forEachPlayer(Player.ActivePlayerFirst) {
                    val worldpurgeHand = gather(CardSource.FromZone(Zone.HAND, Player.You))
                    val (_, worldpurgeRest) = chooseUpToSplit(
                        7,
                        from = worldpurgeHand,
                        chooser = Chooser.Controller,
                        selectedLabel = "Keep",
                        remainderLabel = "Shuffle into library",
                        prompt = "Choose up to seven cards to keep; the rest are shuffled into your library."
                    )
                    move(
                        worldpurgeRest,
                        CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled)
                    )
                }
                forEachPlayer(Player.Each) {
                    run(Effects.LoseUnspentMana(EffectTarget.PlayerRef(Player.You)))
                }
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Chippy"
        flavorText = "The Aurora is not the only magic capable of remaking a world."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6f70fdb-264f-4545-97fa-3702168a66d4.jpg?1783942734"
    }
}
