package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KukemssaSerpent = card("Kukemssa Serpent") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 4
    toughness = 3
    oracleText = "This creature can't attack unless defending player controls an Island.\n" +
        "{U}, Sacrifice an Island: Target land an opponent controls becomes an Island until end of turn.\n" +
        "When you control no Islands, sacrifice this creature."

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Island")))
        val land = target(TargetFilter(GameObjectFilter.Land.opponentControls()))
        effect = Effects.SetLandType("Island", land)
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Island"), negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When you control no Islands, sacrifice this creature"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Ian Miller"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9099eacf-1898-493c-ae87-d5ff4a3646a2.jpg?1783947109"
    }
}
