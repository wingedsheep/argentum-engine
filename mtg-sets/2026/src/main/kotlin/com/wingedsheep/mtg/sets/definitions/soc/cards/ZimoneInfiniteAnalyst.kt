package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostGating
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZimoneInfiniteAnalyst = card("Zimone, Infinite Analyst") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Wizard"
    power = 0
    toughness = 4
    oracleText = "The first spell you cast with {X} in its mana cost each turn costs {1} less to cast for each " +
        "+1/+1 counter on Zimone.\n" +
        "Whenever you cast your first spell with {X} in its mana cost each turn, put two +1/+1 counters on " +
        "Zimone."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.hasXInManaCost()),
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE))
            ),
            gating = CostGating.OnlyIf(Conditions.Not(Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Any.hasXInManaCost())))
        )
    }

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.Any.hasXInManaCost())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "10"
        artist = "Carly Milligan"
        flavorText = "\"The best answers leave you with more questions.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/605afac4-d2e5-4e68-97d2-3ac2ead5f3a9.jpg?1783903866"
        ruling("2026-03-20", "Since Zimone's last ability won't trigger until you've finished casting your first spell with {X} in its mana cost each turn, the counters from that ability won't be placed on Zimone until after that spell's cost has been determined. The counters put on Zimone from casting your first spell with {X} in its mana cost do not reduce that same spell's cost. ")
        ruling("2026-03-20", "Zimone's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2026-03-20", "If you cast your first spell with {X} in its mana cost during a turn before Zimone is on the battlefield, casting another spell with {X} in its mana cost later in the turn won't cause her last ability to trigger. That spell also won't have the cost reduction from Zimone's first ability.")
    }
}
