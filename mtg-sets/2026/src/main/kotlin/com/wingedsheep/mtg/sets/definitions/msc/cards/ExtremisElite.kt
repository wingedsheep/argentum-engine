package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ExtremisElite = card("Extremis Elite") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Mercenary Villain"
    power = 2
    toughness = 2
    oracleText = "Power-up — {4}{R}: Put two +1/+1 counters on this creature. It deals 1 damage to any target. " +
        "(Activate each power-up ability only once. Reduce the cost by its mana cost if it entered this " +
        "turn.)"

    activatedAbility {
        cost = Costs.Mana("{4}{R}")
        val t = target(Targets.Any)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then Effects.DealDamage(1, t)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "763"
        artist = "Junggeun Yoon"
        flavorText = "In the arms race to recreate the Super-Soldier Serum, something far more dangerous was let loose on the world."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/102840eb-2fc2-4e93-ac60-035160b4a182.jpg?1783903025"
    }
}
