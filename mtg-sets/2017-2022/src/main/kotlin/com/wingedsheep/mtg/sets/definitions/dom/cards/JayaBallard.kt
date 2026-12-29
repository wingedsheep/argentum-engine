package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.dsl.Effects

/**
 * Jaya Ballard
 * {2}{R}{R}{R}
 * Legendary Planeswalker — Jaya
 * Starting Loyalty: 5
 *
 * +1: Add {R}{R}{R}. Spend this mana only to cast instant or sorcery spells.
 * +1: Discard up to three cards, then draw that many cards.
 * −8: You get an emblem with "You may cast instant and sorcery spells from your graveyard.
 *     If a spell cast this way would be put into your graveyard, exile it instead."
 */
val JayaBallard = card("Jaya Ballard") {
    manaCost = "{2}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Jaya"
    startingLoyalty = 5
    oracleText = "+1: Add {R}{R}{R}. Spend this mana only to cast instant or sorcery spells.\n+1: Discard up to three cards, then draw that many cards.\n\u22128: You get an emblem with \"You may cast instant and sorcery spells from your graveyard. If a spell cast this way would be put into your graveyard, exile it instead.\""

    // +1: Add {R}{R}{R}. Spend this mana only to cast instant or sorcery spells.
    loyaltyAbility(+1) {
        description = "+1: Add {R}{R}{R}. Spend this mana only to cast instant or sorcery spells."
        effect = Effects.AddMana(Color.RED, 3, ManaRestriction.InstantOrSorceryOnly)
    }

    // +1: Discard up to three cards, then draw that many cards
    loyaltyAbility(+1) {
        description = "+1: Discard up to three cards, then draw that many cards."
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, Player.You))
            val toDiscard = chooseUpTo(3, from = hand)
            discard(toDiscard)
            run(Effects.DrawCards(toDiscard.count))
        }
    }

    // −8: Emblem — cast instants and sorceries from your graveyard; they're exiled afterwards.
    loyaltyAbility(-8) {
        description = "\u22128: You get an emblem with \"You may cast instant and sorcery spells from your graveyard. If a spell cast this way would be put into your graveyard, exile it instead.\""
        effect = Effects.CreatePermanentEmblem(
            ownedStaticAbilities = listOf(
                MayCastFromGraveyard(
                    filter = GameObjectFilter.InstantOrSorcery,
                    exileCastThisWay = CastThisWayExile.INSTEAD_OF_GRAVEYARD
                )
            ),
            emblemDescription = "You may cast instant and sorcery spells from your graveyard. " +
                "If a spell cast this way would be put into your graveyard, exile it instead."
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "132"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa25fedc-6038-48c8-b42a-817ac186492e.jpg?1562746099"
        ruling("2018-06-08", "Because it's a loyalty ability, Jaya's first ability isn't a mana ability. It can be activated only any time you could cast a sorcery.")
        ruling("2018-04-27", "Mana produced by Jaya's first ability can be spent among any number of instant and/or sorcery spells.")
        ruling("2018-04-27", "You choose how many cards to discard while Jaya's second ability is resolving. You can choose to discard zero cards this way (and then draw zero cards) if you wish.")
        ruling("2018-04-27", "Jaya's emblem doesn't grant you permission to do anything with instant and sorcery cards in your graveyard except cast them.")
    }
}
