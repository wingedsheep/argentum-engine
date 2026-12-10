package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Daily Regimen — Morningtide #8
 * {W} · Enchantment — Aura
 *
 * Enchant creature
 * {1}{W}: Put a +1/+1 counter on enchanted creature.
 */
val DailyRegimen = card("Daily Regimen") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n{1}{W}: Put a +1/+1 counter on enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Warren Mahy"
        flavorText = "What self-indulgence tears down, discipline builds up again."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45d83dae-747b-4acf-adfd-7822dd64cfcc.jpg"
        ruling(
            "2008-04-01",
            "The +1/+1 counters that are put on the enchanted creature are independent of Daily " +
                "Regimen. If Daily Regimen leaves the battlefield or is moved to another creature, the " +
                "counters will stay put."
        )
    }
}
