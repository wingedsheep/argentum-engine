package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val KaerveksTorch = card("Kaervek's Torch") {
    manaCost = "{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As long as Kaervek's Torch is on the stack, spells that target it cost {2} more to cast.\n" +
        "Kaervek's Torch deals X damage to any target."

    staticAbility {
        activeZones = setOf(Zone.STACK)
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.IncreaseGenericIfAnyTargetMatches(2, GameObjectFilter.Any.sourceItself())
        )
    }

    spell {
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), recipient)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "185"
        artist = "John Coulthart"
        flavorText = "The pulsing heat of the midday Sun burns in the Lion's eye.\n—Stone inscription, source unknown"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a1624ab-e50e-48a3-acf7-457069914616.jpg?1783947078"
    }
}
