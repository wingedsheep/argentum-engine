package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RunedArch = card("Runed Arch") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped.\n" +
        "{X}, {T}, Sacrifice this artifact: X target creatures with power 2 or less can't be blocked this " +
        "turn."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap, Costs.SacrificeSelf)
        targets(TargetFilter(GameObjectFilter.Creature.powerAtMost(2)), exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "334"
        artist = "Phil Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca02861b-9639-480d-8e54-e024f0c70158.jpg?1783947457"
    }
}
