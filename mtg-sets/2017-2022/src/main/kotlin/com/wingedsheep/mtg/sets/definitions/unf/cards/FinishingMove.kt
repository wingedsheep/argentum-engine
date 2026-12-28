package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FinishingMove = card("Finishing Move") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You get {TK}{TK}, then you may put a sticker on a nonland permanent you own. Target creature you control deals damage equal to its power to target creature you don't control."

    spell {
        val yours = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter.Creature.youDontControl())
        effect = Effects.AddCounters(CounterType.TICKET, 2, EffectTarget.Controller) then
            Effects.PutSticker() then
            Effects.DealDamage(DynamicAmounts.powerOf(yours), theirs, damageSource = yours)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Dmitry Burmak"
        flavorText = "What the show lacks in historical accuracy, it makes up for in awesome submission holds."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cadd9acf-3c42-4be4-bb45-551736535cb7.jpg?1783920554"
        ruling("2022-10-07", "You must choose a creature you control and a creature you don’t control as targets to cast Finishing Move.")
        ruling("2022-10-07", "The nonland permanent you put a sticker on, if any, isn’t a target of the spell and is chosen as the spell resolves. It can be the creature that’s about to deal damage, but it doesn’t have to be.")
    }
}
