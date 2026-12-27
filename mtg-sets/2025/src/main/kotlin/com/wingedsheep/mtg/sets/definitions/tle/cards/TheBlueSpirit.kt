package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val TheBlueSpirit = card("The Blue Spirit") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Rogue Ally"
    power = 2
    toughness = 4
    oracleText = "You may cast the first creature spell you cast each turn as though it had flash.\n" +
        "Whenever a nontoken creature you control enters during combat, draw a card."

    staticAbility {
        ability = GrantFlashToSpellType(GameObjectFilter.Creature, controllerOnly = true, nthOfTypePerTurn = 1)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).enters()
        triggerRestriction = Conditions.IsInPhase(Phase.COMBAT, yoursOnly = false)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Claudiu-Antoniu Magherusan"
        flavorText = "To the Avatar, was the Blue Spirit a friend? A foe? Or something else entirely?"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0d1f5b0-f842-40d5-ae51-015eefe68fa1.jpg?1783904832"
    }
}
