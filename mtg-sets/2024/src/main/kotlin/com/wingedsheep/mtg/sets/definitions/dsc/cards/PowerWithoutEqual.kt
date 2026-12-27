package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PowerWithoutEqual = card("Power Without Equal") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, draw three cards. You have no maximum hand size until your next turn. If you control six or more lands, you may cast up to three spells from your hand without paying their mana costs."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.DrawCards(3) then
            Effects.RemoveMaximumHandSize(duration = Duration.UntilYourNextTurn) then
            Effects.If(
                Conditions.YouControlAtLeast(6, GameObjectFilter.Land),
                Effects.Pipeline { castSpellsForFree(gather(Zone.HAND), maxCasts = 3) }
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "352"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3617d6c-f5a4-4f36-98a5-880985c7cca2.jpg?1783909532"
        ruling("2017-06-13", "The number of lands you control is checked as this scheme's triggered ability resolves. You can't play a land during your turn before it resolves.")
        ruling("2017-06-13", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2017-06-13", "If you control six or more lands, you'll draw three cards and get to cast three spells for free. No player may take any actions between the time you draw three cards and the time you finish casting free spells.")
        ruling("2017-06-13", "You must cast any of the three spells you wish to cast for free while this scheme's ability is resolving. You'll have to pay the mana cost of any spells cast later in the turn, even if you cast fewer than three as you resolved this ability. The spells will be added to the stack in the order that you cast them.")
        ruling("2017-06-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs, such as emerge costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, you must pay those to cast the card.")
    }
}
