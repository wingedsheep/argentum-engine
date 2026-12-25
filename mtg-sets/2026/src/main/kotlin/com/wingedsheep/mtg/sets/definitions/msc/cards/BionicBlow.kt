package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val BionicBlow = card("Bionic Blow") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target creature you control gets +X/+0 until end of turn. Then it deals damage equal to its power " +
        "to up to one other target creature."

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetOther(TargetObject(filter = TargetFilter.Creature)), optional = true)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), source) then
            Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "680"
        artist = "Julia Vasilyeva"
        flavorText = "\"Spider-Man pulls his punches. I don't.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/5/956773a9-b604-46de-b7c4-28b8de49950a.jpg?1783903053"
    }
}
