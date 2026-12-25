package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RepulsorBots = card("Repulsor Bots") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Robot Hero"
    power = 4
    toughness = 4
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When this creature enters, return up to two other target artifacts and/or creatures to their " +
        "owners' hands."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = TargetObject(filter = TargetFilter(GameObjectFilter.CreatureOrArtifact).other(), count = 2, minCount = 0)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "532"
        artist = "Milivoj Ćeran"
        flavorText = "\"I can't be everywhere at once, but they can.\"\n—Iron Man, Tony Stark"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9982511-0486-4d23-9932-78dc52f846f3.jpg?1783903103"
    }
}
