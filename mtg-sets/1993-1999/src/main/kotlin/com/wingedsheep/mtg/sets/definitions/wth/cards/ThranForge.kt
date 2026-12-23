package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThranForge = card("Thran Forge") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}: Until end of turn, target nonartifact creature gets +1/+0 and becomes an artifact in " +
        "addition to its other types."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter.Creature.nonartifact())
        effect = Effects.ModifyStats(1, 0, t) then Effects.AddCardType("Artifact", t, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "159"
        artist = "Mark Poole"
        flavorText = "\"This will work,\" Gerrard called to the elves as he used the forge to strengthen the aboroth, \"but if it doesn't, we won't survive to care.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9c9691b-bee8-4251-8275-5f6ba14a8ecd.jpg?1783946711"
        ruling("2008-04-01", "If Thran Forge’s ability is activated targeting a nonartifact creature, then it’s activated again in response targeting the same creature, the second instance will resolve. The first instance will then be countered for having an illegal target, since the target is no longer a nonartifact creature.")
        ruling("2005-11-01", "Now becomes an artifact in addition to its other types.")
    }
}
