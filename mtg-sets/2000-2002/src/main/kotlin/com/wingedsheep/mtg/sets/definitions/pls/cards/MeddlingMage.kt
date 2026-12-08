package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Meddling Mage
 * {W}{U}
 * Creature — Human Wizard
 * 2/2
 * As this creature enters, choose a nonland card name.
 * Spells with the chosen name can't be cast.
 *
 * Nevermore on a 2/2 body: [EntersWithChoice]`(CARD_NAME, NONLAND)` stores the name on the
 * permanent, and [PlayersCantCastSpells]`(Player.Each, …)` keyed on
 * [GameObjectFilter.namedFromChosenComponent] locks that name for every player, controller included.
 */
val MeddlingMage = card("Meddling Mage") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "As this creature enters, choose a nonland card name.\n" +
        "Spells with the chosen name can't be cast."

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.CARD_NAME,
            cardNamePool = CardNamePool.NONLAND,
        )
    )

    staticAbility {
        ability = PlayersCantCastSpells(
            affected = Player.Each,
            spellFilter = GameObjectFilter.Any.namedFromChosenComponent(),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Christopher Moeller"
        flavorText = "Meddling mages chant so loudly that no one can get a spell in edgewise."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/176f84c6-aa5e-449c-bd2b-cc91a898f0c7.jpg?1783945604"
        ruling("2020-08-07", "No one can cast spells or activate abilities between the time a card is named and the time that Meddling Mage's ability begins to apply.")
        ruling("2020-08-07", "Spells with the chosen name that somehow happen to already be on the stack when Meddling Mage enters the battlefield aren't affected by Meddling Mage's ability.")
    }
}
