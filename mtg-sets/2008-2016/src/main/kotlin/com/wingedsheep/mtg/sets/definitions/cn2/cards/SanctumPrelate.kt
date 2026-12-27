package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

val SanctumPrelate = card("Sanctum Prelate") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "As this creature enters, choose a number.\n" +
        "Noncreature spells with mana value equal to the chosen number can't be cast."

    replacementEffect(EntersWithChoice(choiceType = ChoiceType.NUMBER, minValue = 0, maxValue = Int.MAX_VALUE))

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Any.notCreature()
                .manaValueEqualsDynamic(DynamicAmounts.castChoice(ChoiceSlot.CHOSEN_NUMBER))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "23"
        artist = "Winona Nelson"
        flavorText = "\"These halls are sacred. You *will* be silent.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d95a7dd-2803-4164-8979-d7e8e8085ca2.jpg?1783937362"
        ruling("2016-08-23", "For spells with {X} in their mana costs, use the value chosen for X to determine if the spell's mana value is the chosen number. For example, if the chosen number is 4, a noncreature spell with mana cost {X}{R}{R} couldn't be cast with X equal to 2, but it could be cast with X equal to any other number.")
        ruling("2016-08-23", "Effects that increase or reduce the cost to cast a spell don't affect that spell's mana value.")
    }
}
