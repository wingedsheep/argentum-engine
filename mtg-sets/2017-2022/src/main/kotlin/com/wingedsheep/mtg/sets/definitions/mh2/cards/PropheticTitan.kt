package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val PropheticTitan = card("Prophetic Titan") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Creature — Giant Wizard"
    power = 4
    toughness = 4
    oracleText = "Delirium — When this creature enters, choose one. If there are four or more card types among cards in your graveyard, choose both instead.\n" +
        "• This creature deals 4 damage to any target.\n" +
        "• Look at the top four cards of your library. Put one of them into your hand and the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val count = DynamicAmounts.conditional(Conditions.Delirium(), 2, 1)
        effect = Effects.Modal(
            chooseCount = 2, minChooseCount = 1,
            dynamicChooseCount = count, dynamicMinChooseCount = count,
            modes = listOf(
                mode("Deal 4 damage to any target") {
                    val t = target(Targets.Any)
                    effect = Effects.DealDamage(4, t)
                },
                mode("Look at the top four cards of your library and put one into your hand") {
                    effect = Patterns.Library.lookAtTopAndKeep(
                        count = 4, keepCount = 1,
                        restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
                        restOrder = CardOrder.Random
                    )
                }
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "209"
        artist = "Slawomir Maniak"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/468b92ae-eb84-4548-a5e5-a07c79b77f7f.jpg?1783926812"
        ruling("2021-06-18", "The card types that can appear in a graveyard are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Giant and Wizard are subtypes, not card types.")
        ruling("2021-06-18", "Prophetic Titan's ability checks the number of card types in your graveyard as it's put on the stack. If you have four or more types in your graveyard at that time, but fewer than four as it resolves, you will still get to use both modes chosen.")
        ruling("2021-06-18", "If only the first mode is chosen, or if both modes are chosen, and the chosen target is illegal as the ability tries to resolve, the ability won't resolve and none of its effects will happen.")
    }
}
