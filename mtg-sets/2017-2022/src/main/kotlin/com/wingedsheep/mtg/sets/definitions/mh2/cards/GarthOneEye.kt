package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GarthOneEye = card("Garth One-Eye") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "BGRUW"
    typeLine = "Legendary Creature — Human Wizard"
    power = 5
    toughness = 5
    oracleText = "{T}: Choose a card name that hasn't been chosen from among Disenchant, Braingeyser, Terror, Shivan Dragon, Regrowth, and Black Lotus. Create a copy of the card with the chosen name. You may cast the copy. (You still pay its costs.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val name = chooseUnusedCardName(
                listOf("Disenchant", "Braingeyser", "Terror", "Shivan Dragon", "Regrowth", "Black Lotus")
            )
            val copy = copyCardNamed(name)
            ifNotEmpty(copy) {
                run(Effects.May(Effects.CastFromCollection(copy), descriptionOverride = "You may cast the copy."))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "197"
        artist = "Micah Epstein"
        flavorText = "A humble appearance belies a master's skill."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23774462-9f17-4b50-a2ac-b2edd706bbfe.jpg?1783926818"
        ruling("2021-06-18", "Each Garth One-Eye keeps track of card names chosen for itself, but not for other Garth One-Eyes. (Garths One-Eye?) If Garth One-Eye leaves the battlefield and returns, or you control another copy of it, it won't remember the choices made during earlier activations. However, if another player gains control of Garth One-Eye, it will remember choices made for it.")
        ruling("2021-06-18", "Official card text for each card Garth One-Eye references can be found using the Gatherer card database at Gatherer.Wizards.com.")
        ruling("2021-06-18", "As Garth One-Eye's ability resolves, you must choose one of the listed card names. You may choose not to cast the copy created, but you won't be able choose that card name again later.")
        ruling("2021-06-18", "If all choices have been named before, Garth's ability won't do anything when it resolves.")
        ruling("2021-06-18", "You must pay the costs for the chosen card, but you cast the copy as the ability resolves, which may not be a time that you could normally cast that card.")
        ruling("2021-06-18", "Resolving copies of permanent spells become tokens as they enter the battlefield. These tokens are not considered “created” when this happens.")
    }
}
