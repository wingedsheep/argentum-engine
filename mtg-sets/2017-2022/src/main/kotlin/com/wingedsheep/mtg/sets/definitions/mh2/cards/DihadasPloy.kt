package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastThisWayExile
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

val DihadasPloy = card("Dihada's Ploy") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Instant"
    oracleText = "Draw two cards, then discard a card. You gain life equal to the number of cards you've discarded this turn.\n" +
        "Jump-start (You may cast this card from your graveyard by discarding a card in addition to paying its other costs. Then exile this card.)"

    spell {
        effect = Effects.DrawCards(2) then Effects.Discard(1) then
            Effects.GainLife(DynamicAmounts.cardsDiscardedThisTurn())
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1),
            exileCastThisWay = CastThisWayExile.ON_ANY_STACK_EXIT
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Jason A. Engle"
        flavorText = "The last piece was finally in place."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9091e8dc-b546-4b74-9dc9-aef55f60d13a.jpg?1783926818"
        ruling("2021-06-18", "Dihada's Ploy counts the total number of cards discarded, including the card you discard as part of its effect and any cards you discarded prior to its resolution this turn. If you cast it with jump-start, this includes the card you discarded to cast it.")
        ruling("2021-06-18", "If a card with jump-start is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2021-06-18", "If the card draws are replaced by another effect, you will still discard a card and gain life. If you don't have any cards to discard, it will still count any cards previously discarded this turn.")
        ruling("2021-06-18", "A spell cast using jump-start will always be exiled afterward, whether it resolves, it's countered, or it leaves the stack in some other way.")
        ruling("2021-06-18", "If an effect allows you to pay an alternative cost rather than a spell's mana cost, you may pay that alternative cost when you jump-start a spell. You'll still discard a card as an additional cost to cast it.")
    }
}
