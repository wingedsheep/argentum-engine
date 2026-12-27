package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Ghirapur = card("Ghirapur") {
    colorIdentity = ""
    typeLine = "Plane — Avishkar"
    oracleText = "At the beginning of combat on your turn, until end of turn, each noncreature, non-Vehicle artifact you control becomes a 5/3 Vehicle in addition to its other types and gains trample, haste, and crew 2.\nWhenever chaos ensues, return target noncreature artifact card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val artifacts = GameObjectFilter.Artifact.notCreature().notSubtype(Subtype("Vehicle")).youControl()
        effect = Effects.ForEachInGroup(GroupFilter(artifacts)) {
            Effects.AddSubtype("Vehicle", it) then
                Effects.SetBasePowerAndToughness(5, 3, it) then
                Effects.GrantKeyword(Keyword.TRAMPLE, it) then
                Effects.GrantKeyword(Keyword.HASTE, it) then
                GrantKeywordEffect(KeywordAbility.grantedCrew(2), it)
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val card = target(TargetFilter(GameObjectFilter.Artifact.notCreature().ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(card)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "David Álvarez"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c8456bd-d290-43af-b2b9-06823bab65a2.jpg?1783917280"
        ruling("2023-04-14", "The set of artifacts affected by Ghirapur’s first ability is determined as the ability resolves. Artifacts you begin to control later in the turn and nonartifact permanents that become artifacts later in the turn won’t become Vehicles.")
        ruling("2023-04-14", "The affected artifacts retain any other card types, subtypes, and abilities they had.")
    }
}
