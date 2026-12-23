package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Marjhan = card("Marjhan") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 8
    toughness = 8
    oracleText = "This creature doesn't untap during your untap step.\n" +
        "{U}{U}, Sacrifice a creature: Untap this creature. Activate only during your upkeep.\n" +
        "This creature can't attack unless defending player controls an Island.\n" +
        "{U}{U}: This creature gets -1/-0 until end of turn and deals 1 damage to target attacking " +
        "creature without flying.\n" +
        "When you control no Islands, sacrifice this creature."

    flags(AbilityFlag.DOESNT_UNTAP)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Untap(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn, ActivationRestriction.DuringStep(Step.UPKEEP))
        description = "{U}{U}, Sacrifice a creature: Untap this creature. Activate only during your upkeep."
    }

    staticAbility {
        ability = CantAttackUnless(Conditions.DefendingPlayerControlsLandType("Island"))
    }

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        val attacker = target(TargetFilter(GameObjectFilter.Creature.attacking().withoutKeyword(Keyword.FLYING)))
        effect = Effects.ModifyStats(-1, 0, EffectTarget.Self) then Effects.DealDamage(1, attacker)
    }

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), negate = true)
        effect = SacrificeSelfEffect
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Daniel Gelon"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6aa3299-3b7a-4ea5-bc1f-beead26d8116.jpg?1783947296"
        ruling("2008-05-01", "The ability that untaps it during your upkeep has been returned to an activated ability. There is no restriction on how many times it can be untapped during your upkeep with this ability.")
    }
}
