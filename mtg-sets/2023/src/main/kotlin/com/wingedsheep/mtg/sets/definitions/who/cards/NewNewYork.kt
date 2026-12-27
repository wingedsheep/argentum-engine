package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NewNewYork = card("New New York") {
    colorIdentity = ""
    typeLine = "Plane — New Earth"
    oracleText = "At the beginning of combat on your turn, until end of turn, noncreature artifacts you control become 3/3 Vehicles in addition to their other types and gain flying, haste, and crew 1.\nWhenever chaos ensues, create a Treasure token and a 2/2 white Alien creature token."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val artifacts = GroupFilter(GameObjectFilter.Artifact.notCreature().youControl())
        effect = Effects.ForEachInGroup(artifacts) { artifact ->
            Effects.AddSubtype("Vehicle", artifact) then
                Effects.SetBasePowerAndToughness(3, 3, artifact) then
                Effects.GrantKeyword(Keyword.FLYING, artifact) then
                Effects.GrantKeyword(Keyword.HASTE, artifact) then
                GrantKeywordEffect(KeywordAbility.grantedCrew(1), artifact)
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateTokensTogether(Effects.CreateTreasure(), Effects.CreateToken(2, 2, setOf(Color.WHITE), setOf("Alien")))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "592"
        artist = "Sean Vo"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5185dfce-d3ad-4509-b356-f6750d7c6a09.jpg?1783914452"
    }
}
