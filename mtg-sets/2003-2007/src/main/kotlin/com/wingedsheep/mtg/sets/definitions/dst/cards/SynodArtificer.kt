package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SynodArtificer = card("Synod Artificer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Artificer"
    power = 1
    toughness = 2
    oracleText = "{X}, {T}: Tap X target noncreature artifacts.\n" +
        "{X}, {T}: Untap X target noncreature artifacts."

    val noncreatureArtifact = TargetFilter(GameObjectFilter.Artifact.notCreature())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val chosen = targets(noncreatureArtifact, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(chosen, Effects.Tap(EffectTarget.IterationEntity))
        description = "{X}, {T}: Tap X target noncreature artifacts."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val chosen = targets(noncreatureArtifact, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(chosen, Effects.Untap(EffectTarget.IterationEntity))
        description = "{X}, {T}: Untap X target noncreature artifacts."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Mark Zug"
        flavorText = "Memnarch shared a touch of his power with the vedalken in return for their service. It is a debt he intends to collect."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc895eea-505d-4a12-936b-dcf9895d01a1.jpg?1783944446"
    }
}
