package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

/**
 * See Beyond
 * {1}{U}
 * Sorcery
 *
 * Draw two cards, then shuffle a card from your hand into your library.
 *
 * Draw, then Gather → Select → Move over the hand (Jace, the Mind Sculptor's 0 shape) with a
 * [ZonePlacement.Shuffled] destination. Any card in hand may be chosen, not only the ones just
 * drawn; an empty hand gathers nothing, so nothing moves and the library isn't shuffled
 * (2010-06-15 rulings).
 */
val SeeBeyond = card("See Beyond") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw two cards, then shuffle a card from your hand into your library."

    spell {
        effect = Effects.DrawCards(2) then
            Effects.Pipeline {
                val hand = gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Any))
                val chosen = chooseExactly(
                    count = 1,
                    from = hand,
                    prompt = "Shuffle a card from your hand into your library"
                )
                move(
                    chosen,
                    CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled)
                )
            }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Andrew Robinson"
        flavorText = "Ancient lore locked in a mind driven mad is just as safe as when it was locked deep underground."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7242e6e-b2e6-42f5-b611-3e8e0dfc0b6b.jpg?1783941991"

        ruling(
            "2010-06-15",
            "The card you shuffle into your library may be any card from your hand. It doesn't have " +
                "to be one of the cards you drew with the spell."
        )
        ruling(
            "2010-06-15",
            "You have to shuffle a card from your hand into your library even if you don't draw any " +
                "cards (due to replacement effects or Maralen of the Mornsong's ability, for example). " +
                "If your hand is empty, you don't shuffle your library."
        )
    }
}
