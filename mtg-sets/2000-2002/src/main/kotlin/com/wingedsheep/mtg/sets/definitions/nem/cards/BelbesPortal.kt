package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BelbesPortal = card("Belbe's Portal") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose a creature type.\n" +
        "{3}, {T}: You may put a creature card of the chosen type from your hand onto the battlefield."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Creature.withChosenSubtype(),
            prompt = "You may put a creature card of the chosen type onto the battlefield"
        )
        description = "{3}, {T}: You may put a creature card of the chosen type from your hand onto the " +
            "battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Mark Tedin"
        flavorText = "The fight will continue on a new battlefield."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb4eeea1-693e-475c-a209-8a0464df8081.jpg?1783945811"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
    }
}
