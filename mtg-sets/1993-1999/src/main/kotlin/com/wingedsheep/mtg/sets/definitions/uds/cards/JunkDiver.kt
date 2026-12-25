package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Junk Diver
 * {3}
 * Artifact Creature — Bird
 * 1/1
 * Flying
 * When this creature dies, return another target artifact card from your graveyard to your hand.
 */
val JunkDiver = card("Junk Diver") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Bird"
    oracleText = "Flying\nWhen this creature dies, return another target artifact card from your graveyard to your hand."
    power = 1
    toughness = 1
    keywords(Keyword.FLYING)
    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.ArtifactInYourGraveyard.other())
        effect = Effects.Move(t, Zone.HAND)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Eric Peterson"
        flavorText = "Garbage in, treasure out."
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4f5a9d8-80b9-4765-adb2-10d53baaacb0.jpg"
    }
}
