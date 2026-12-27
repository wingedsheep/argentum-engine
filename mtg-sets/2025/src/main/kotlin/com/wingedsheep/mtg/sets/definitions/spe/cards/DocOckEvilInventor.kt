package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DocOckEvilInventor = card("Doc Ock, Evil Inventor") {
    manaCost = "{5}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Legendary Creature — Human Scientist Villain"
    power = 8
    toughness = 8
    oracleText = "At the beginning of combat on your turn, target noncreature artifact you control becomes an 8/8 Robot Villain artifact creature in addition to its other types."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.Artifact.youControl().notCreature()))
        effect = Effects.BecomeCreature(t, 8, 8, duration = Duration.Permanent) then
            Effects.AddCreatureType("Robot", t, Duration.Permanent) then
            Effects.AddCreatureType("Villain", t, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad287357-9602-4090-8feb-6f658f2a47b0.jpg?1783905368"
    }
}
