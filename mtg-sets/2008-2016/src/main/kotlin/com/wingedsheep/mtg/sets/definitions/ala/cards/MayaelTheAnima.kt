package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder

/**
 * Mayael the Anima
 * {R}{G}{W}
 * Legendary Creature — Elf Shaman
 * 2/3
 * {3}{R}{G}{W}, {T}: Look at the top five cards of your library. You may put a creature card with
 * power 5 or greater from among them onto the battlefield. Put the rest on the bottom of your library
 * in any order.
 */
val MayaelTheAnima = card("Mayael the Anima") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "RGW"
    typeLine = "Legendary Creature — Elf Shaman"
    power = 2
    toughness = 3
    oracleText = "{3}{R}{G}{W}, {T}: Look at the top five cards of your library. You may put a creature card " +
        "with power 5 or greater from among them onto the battlefield. Put the rest on the bottom of your " +
        "library in any order."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{R}{G}{W}"), Costs.Tap)
        effect = Patterns.Library.lookAtTopAndTakeMatching(
            count = DynamicAmounts.fixed(5),
            filter = GameObjectFilter.Creature.powerAtLeast(5),
            prompt = "You may put a creature card with power 5 or greater from among them onto the battlefield",
            keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD),
            restOrder = CardOrder.ControllerChooses,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "179"
        artist = "Jason Chan"
        flavorText = "The sacred Anima's eyes are blind to all but the grandest truths."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/316b1fd1-5ec4-4bdc-938b-cbace1bb3f42.jpg?1783942543"
    }
}
