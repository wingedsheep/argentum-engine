package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RealityScramble = card("Reality Scramble") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Put target permanent you own on the bottom of your library. Reveal cards from the top of your " +
        "library until you reveal a card that shares a card type with that permanent. Put that card onto " +
        "the battlefield and the rest on the bottom of your library in a random order.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land),
        )
    }

    spell {
        val t = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou()))
        effect = Effects.PutOnBottomOfLibrary(t) then Effects.Pipeline {
            val (match, revealed) = gatherUntilMatch(GameObjectFilter.Any.sharingCardTypeWith(t))
            reveal(revealed)
            move(match, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(revealed, match), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34337c23-5dad-4ea3-84e9-aae7e34b2b17.jpg?1783934336"
        ruling("2018-07-13", "In most cases, at least one card in your library (the card you put on the bottom of your library) will share a card type with the target permanent. However, in some unusual situations, no cards in your library share a card type with the permanent (perhaps because the permanent was a token or its types were changed). In that case, you’ll reveal your entire library, put nothing onto the battlefield, and put the cards back in a random order.")
        ruling("2018-07-13", "Casting a card with retrace from your graveyard follows the normal timing rules for its card type.")
        ruling("2018-07-13", "You’ll stop as soon as you reveal a card that shares any card types with the target permanent. For example, if the target permanent is an artifact creature, you’ll stop as soon as you reveal a card that’s an artifact or a creature.")
        ruling("2018-07-13", "Casting a card by using its retrace ability works just like casting any other spell, with two exceptions: You’re casting it from your graveyard rather than your hand, and you must discard a land card in addition to any other costs.")
        ruling("2018-07-13", "Reality Scramble can target any permanent you own, including those another player controls. A token’s owner is the player who created it.")
        ruling("2018-07-13", "The target permanent’s last known existence on the battlefield is checked to determine its types.")
        ruling("2018-07-13", "When a retrace card you cast from your graveyard resolves or is countered, it’s put back into your graveyard. You may use the retrace ability to cast it again. If it’s your turn, you may do so before any other player may take actions to try to remove it from your graveyard.")
    }
}
