package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Deadshot = card("Deadshot") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Tap target creature. It deals damage equal to its power to another target creature."

    spell {
        val source = target(TargetFilter.Creature)
        val victim = target(TargetFilter.Creature.otherThan(source))
        effect = Effects.Tap(source) then
            Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "170"
        artist = "Heather Hudson"
        flavorText = "\"Carrion! Keep your distance. My blade will come to you!\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55d212c5-1642-456f-829f-57f68a2116b6.jpg?1783946632"
        ruling("2004-10-04", "Deadshot can target a creature which is already tapped as its first target, and it will still damage the second target. This is because it taps that creature as an effect, not as a cost.")
    }
}
