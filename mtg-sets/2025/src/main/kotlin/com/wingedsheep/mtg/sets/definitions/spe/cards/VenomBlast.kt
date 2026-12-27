package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val VenomBlast = card("Venom Blast") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put two +1/+1 counters on target creature you control. It deals damage equal to its power to up to one other target creature."

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetOther(TargetObject(filter = TargetFilter.Creature)), optional = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, source) then
            Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Toni Infante"
        flavorText = "Miles released his anger, his frustration, and his stored up bio-electricity."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e88f2d0-d014-49cf-bb3c-fadbfc12765d.jpg?1783905367"
    }
}
