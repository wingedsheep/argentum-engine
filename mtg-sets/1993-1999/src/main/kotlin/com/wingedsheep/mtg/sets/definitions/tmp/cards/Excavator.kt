package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Excavator = card("Excavator") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice a basic land: Target creature gains landwalk of each of the land types of the " +
        "sacrificed land until end of turn. (It can't be blocked as long as defending player controls a " +
        "land of any of those types.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.BasicLand))
        val t = target(TargetFilter.Creature)
        val landwalk = listOf(
            "Plains" to Keyword.PLAINSWALK,
            "Island" to Keyword.ISLANDWALK,
            "Swamp" to Keyword.SWAMPWALK,
            "Mountain" to Keyword.MOUNTAINWALK,
            "Forest" to Keyword.FORESTWALK,
            "Desert" to Keyword.DESERTWALK
        )
        effect = Effects.Composite(landwalk.map { (type, walk) ->
            Effects.If(Conditions.SacrificedHadSubtype(type, fixedWord = true), Effects.GrantKeyword(walk, t, fixedWord = true))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "287"
        artist = "Tom Kyffin"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6dc3d5b4-b04f-4b34-afd2-72fb3de0a33b.jpg?1783946605"
        ruling("2005-11-01", "If a land with the supertype “basic” somehow has multiple subtypes, then the creature will gain landwalk of all those types.")
    }
}
