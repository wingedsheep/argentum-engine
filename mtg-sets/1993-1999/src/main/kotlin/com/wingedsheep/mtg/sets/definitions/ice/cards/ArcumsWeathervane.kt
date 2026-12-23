package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcumsWeathervane = card("Arcum's Weathervane") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Target snow land is no longer snow.\n" +
        "{2}, {T}: Target nonsnow basic land becomes snow."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val land = target(TargetFilter(GameObjectFilter.Land.snow()))
        effect = Effects.GrantStaticAbility(
            RemoveCardType("SNOW", GroupFilter.source()), land, Duration.Permanent, gainsAbility = false
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val land = target(TargetFilter(GameObjectFilter.BasicLand.nonsnow()))
        effect = Effects.AddCardType("SNOW", land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "310"
        artist = "Tom Wänerstrand"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e142435-6930-4596-bc3b-60abde1229df.jpg?1783947462"
        ruling("2006-10-15", "Adds the snow or removes the snow supertype to or from a land. Adding snow doesn’t overwrite other supertypes.")
        ruling("2006-10-15", "Can’t be used on a dual land to add the Snow Supertype even though it is a basic land subtype. You can use it on any land to remove the snow supertype.")
    }
}
