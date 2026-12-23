package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.ReplaceDrawWith
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination

val ForbiddenCrypt = card("Forbidden Crypt") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "If you would draw a card, return a card from your graveyard to your hand instead. If you can't, " +
        "you lose the game.\n" +
        "If a card would be put into your graveyard from anywhere, exile that card instead."

    replacementEffect(
        ReplaceDrawWith(
            replacementEffect = Effects.Pipeline {
                val graveyard = gather(Zone.GRAVEYARD)
                val card = chooseExactly(1, graveyard, prompt = "Choose a card to return to your hand")
                val moved = moveTracked(card, CardDestination.ToZone(Zone.HAND))
                val returned = filter(moved, GameObjectFilter.Any.currentlyIn(Zone.HAND))
                run(Effects.If(Conditions.CompareAmounts(returned.count, ComparisonOperator.EQ, 0), Effects.LoseGame()))
            }
        )
    )

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.EXILE,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Any.nontoken().ownedByYou(),
                to = Zone.GRAVEYARD
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6168af2-e49b-4c57-91c0-2cac9290a560.jpg?1783947094"
        ruling("2004-10-04", "It will replace itself being sent to the graveyard, and exile itself.")
        ruling("2004-10-04", "The second ability is a replacement effect, not a triggered ability. The card never gets to the graveyard.")
        ruling("2004-10-04", "The “if you can’t” in the first ability refers to putting the card in your hand, as well as being unable to choose a card. Thus, if you can’t choose a card during resolution, you lose the game.")
        ruling("2004-10-04", "If more than one card is being drawn due to a single effect, apply the replacement as if the cards were being drawn one at a time.")
    }
}
