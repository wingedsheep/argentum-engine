package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Conspiracy
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells

val EmissarysPloy = card("Emissary's Ploy") {
    colorIdentity = ""
    typeLine = "Conspiracy"
    oracleText = "(Start the game with this conspiracy face up in the command zone.)\n" +
        "Before drawing your opening hand, choose 1, 2, or 3.\n" +
        "You may spend mana as though it were mana of any color to cast creature spells with mana value equal to the chosen number."

    conspiracy = Conspiracy(numberChoices = listOf(1, 2, 3))

    staticAbility {
        activeZones = setOf(Zone.COMMAND)
        ability = SpendAnyManaTypeForSpells(
            filter = GameObjectFilter.Creature.manaValueEqualsDynamic(DynamicAmounts.castChoice(ChoiceSlot.CHOSEN_NUMBER)),
            asThoughAnyColor = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce5f3b5c-feb8-4304-852f-01c467d6517c.jpg?1783937371"
        ruling("2016-08-23", "Conspiracies are never put into your deck. Instead, you put any number of conspiracies from your card pool into the command zone as the game begins. These conspiracies are face up unless they have hidden agenda, in which case they begin the game face down.")
        ruling("2016-08-23", "A conspiracy's static and triggered abilities function as long as that conspiracy is face-up in the command zone.")
        ruling("2016-08-23", "A conspiracy doesn't count as a card in your deck for purposes of meeting minimum deck size requirements. (In most drafts, the minimum deck size is 40 cards.)")
        ruling("2016-08-23", "Conspiracies are colorless, have no mana cost, and can't be cast as spells.")
        ruling("2016-08-23", "You can look at any player's face-up conspiracies at any time. You'll also know how many face-down conspiracies a player has in the command zone, although you won't know what they are.")
        ruling("2016-08-23", "Conspiracies aren't legal for any sanctioned Constructed format, but may be included in other Limited formats, such as Cube Draft.")
        ruling("2016-08-23", "You don't have to play with any conspiracy you draft. However, you have only one opportunity to put conspiracies into the command zone, as the game begins. You can't put conspiracies into the command zone after this point.")
    }
}
