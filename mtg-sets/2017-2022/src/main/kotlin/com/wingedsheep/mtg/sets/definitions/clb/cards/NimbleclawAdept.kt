package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val NimbleclawAdept = card("Nimbleclaw Adept") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon Wizard"
    power = 2
    toughness = 3
    oracleText = "Bigby's Hand — {T}: Untap two other target permanents. Activate only as a sorcery and only once " +
        "each turn."

    activatedAbility {
        cost = Costs.Tap
        target = TargetObject(filter = TargetFilter.Permanent.other(), count = 2, minCount = 2)
        effect = Effects.ForEachTarget(Effects.Untap(EffectTarget.ContextTarget(0)))
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "86"
        artist = "Scott Murphy"
        flavorText = "\"Don't worry, I can reach it.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0df69a02-0b89-46af-abbc-51d1c419daed.jpg?1783922781"
    }
}
