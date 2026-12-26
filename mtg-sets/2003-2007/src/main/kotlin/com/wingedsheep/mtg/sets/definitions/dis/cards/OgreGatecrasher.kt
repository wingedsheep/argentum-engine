package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OgreGatecrasher = card("Ogre Gatecrasher") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Rogue"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, destroy target creature with defender."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER)))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Daren Bader"
        flavorText = "A popular game among ogres is to see how many revolutions a head can make before it pops off."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffddd4e2-e98c-4535-bac2-0af73f1535c5.jpg?1783943419"
    }
}
