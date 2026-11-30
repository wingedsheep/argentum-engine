package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Master Thief
 * {2}{U}{U}
 * Creature — Human Rogue
 * 2/2
 *
 * When this creature enters, gain control of target artifact for as long as you control this
 * creature.
 *
 * Aladdin's steal on an enters trigger: `Duration.WhileYouControlSource` hands the artifact back
 * once Master Thief leaves the battlefield or changes controller.
 */
val MasterThief = card("Master Thief") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, gain control of target artifact for as long as you control this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.GainControl(artifact, Duration.WhileYouControlSource("Master Thief"))
        description = "When this creature enters, gain control of target artifact for as long as you control this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Christopher Moeller"
        flavorText = "Possession is ten-tenths of the law."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77c273d3-ef0f-40c6-baf5-e39279d10509.jpg?1783941089"
    }
}
