package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RhysticCave = card("Rhystic Cave") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Choose a color. Add one mana of that color unless any player pays {1}. Activate only as an " +
        "instant."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ChooseColorThen(
            Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{1}"), Effects.AddAnyColorMana())
        )
        manaAbility = true
        requiresPriority = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Rob Alexander"
        flavorText = "\"All mages dip into the same well; some are just in more of a hurry.\"\n—Alexi, zephyr mage"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4ae74463-4426-4ad4-b7a2-324694854245.jpg?1783945766"
        ruling("2004-10-04", "If a player pays {1}, Rhystic Cave does not produce any mana, and is not considered to have been tapped for mana. Things which trigger of the land being tapped for mana will not trigger.")
        ruling("2004-10-04", "Each player (starting with the current player and going in turn order) gets the option to pay when this ability resolves.")
        ruling("2004-10-04", "The card’s ability has errata so you can’t activate the ability during casting of a spell or activating of an ability. This prevents you from getting into a position where someone paying {1} could stop you from having enough mana to pay for the spell. If you want to use it pay for a spell or ability, you need to use this card before you start the casting or activating.")
    }
}
