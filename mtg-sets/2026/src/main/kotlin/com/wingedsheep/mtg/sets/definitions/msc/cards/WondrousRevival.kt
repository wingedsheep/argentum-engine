package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WondrousRevival = card("Wondrous Revival") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return up to three target Hero creature cards from your graveyard to the battlefield."

    spell {
        target = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.withSubtype("Hero").ownedByYou(), zone = Zone.GRAVEYARD), count = 3, minCount = 0)
        effect = Effects.Pipeline { move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD)) }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "528"
        artist = "Riccardo Federici"
        flavorText = "\"You're going to have to do better than just killing me.\"\n—Wonder Man, Simon Williams"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/39733bf4-44f9-41e6-adf5-35199571df81.jpg?1783903104"
    }
}
