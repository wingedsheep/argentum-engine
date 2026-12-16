package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Gathan Raiders
 * {3}{R}{R}
 * Creature — Human Warrior
 * 3/3
 *
 * Hellbent — This creature gets +2/+2 as long as you have no cards in hand.
 * Morph—Discard a card.
 *
 * Hellbent is a `ConditionalStaticAbility` over `ModifyStats` on the source, gated on
 * [Conditions.EmptyHand] (re-asked every projection). The morph cost is a non-mana
 * discard, as Putrid Raptor's — discarding your last card to turn it face up leaves it a 5/5.
 */
val GathanRaiders = card("Gathan Raiders") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Hellbent — This creature gets +2/+2 as long as you have no cards in hand.\n" +
        "Morph—Discard a card. (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.EmptyHand
        )
    }

    morphCost = Costs.pay.Discard()

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8af5c695-d0f4-4ea7-bc12-f3a24d5b6a11.jpg?1783943106"
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to Gathan Raiders while your hand is empty may become lethal if a card is put into your hand during that turn.")
    }
}
