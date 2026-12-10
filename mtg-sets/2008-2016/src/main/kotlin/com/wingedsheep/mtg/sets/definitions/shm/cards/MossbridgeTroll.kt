package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RegenerateInsteadOfDestruction
import com.wingedsheep.sdk.scripting.costs.VariableCostMeasure
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mossbridge Troll
 * {5}{G}{G}
 * Creature — Troll
 * 5/5
 * If this creature would be destroyed, regenerate it.
 * Tap any number of untapped creatures you control other than this creature with total power 10
 * or greater: This creature gets +20/+20 until end of turn.
 *
 * Static regeneration (CR 701.19b) is never spent. The tap cost is a cost, not the {T} symbol, so
 * summoning-sick creatures may be tapped; the floor is on their summed projected power.
 */
val MossbridgeTroll = card("Mossbridge Troll") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll"
    power = 5
    toughness = 5
    oracleText = "If this creature would be destroyed, regenerate it.\n" +
        "Tap any number of untapped creatures you control other than this creature with total power 10 or greater: " +
        "This creature gets +20/+20 until end of turn."

    replacementEffect(RegenerateInsteadOfDestruction())

    activatedAbility {
        cost = Costs.TapPermanentsVariable(
            filter = GameObjectFilter.Creature,
            minCount = 1,
            excludeSelf = true,
            xMeasure = VariableCostMeasure.TOTAL_POWER,
            minMeasure = 10
        )
        effect = Effects.ModifyStats(20, 20, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/537c39cc-44d3-4869-9e76-dd9c2c68ee90.jpg?1783942741"
    }
}
