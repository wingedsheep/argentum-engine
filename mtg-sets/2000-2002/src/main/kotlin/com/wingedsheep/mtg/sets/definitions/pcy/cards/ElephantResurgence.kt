package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val ElephantResurgence = card("Elephant Resurgence") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player creates a green Elephant creature token. Those creatures have \"This token's power and " +
        "toughness are each equal to the number of creature cards in its controller's graveyard.\""

    spell {
        val size = CharacteristicValue.dynamic(DynamicAmounts.creatureCardsInYourGraveyard())
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.CreateToken(
                power = 0, toughness = 0,
                creatureTypes = setOf("Elephant"),
                colors = setOf(Color.GREEN),
                characteristicStats = CreatureStats(size, size)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22147f72-7ff8-40c4-9bdd-df41dce17dad.jpg?1783945773"
        ruling("2004-10-04", "The token creatures' power and toughness continuously adjust. They are not \"locked in\" when the spell resolves. This is because the tokens get an ability, rather than simply having their power and toughness set.")
    }
}
