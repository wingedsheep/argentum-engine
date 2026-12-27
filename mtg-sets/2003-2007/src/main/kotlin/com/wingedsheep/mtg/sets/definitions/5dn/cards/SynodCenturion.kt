package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SynodCenturion = card("Synod Centurion") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 4
    toughness = 4
    oracleText = "When you control no other artifacts, sacrifice this creature."

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Artifact, negate = true, excludeSelf = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Kev Walker"
        flavorText = "\"We order them to stand, they stand. We order them to wait, they wait. We order them to die, they die.\"\n—Pontifex, elder researcher"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a16ef3b5-31ad-45f8-bac1-3b0a08964888.jpg?1783944371"
    }
}
