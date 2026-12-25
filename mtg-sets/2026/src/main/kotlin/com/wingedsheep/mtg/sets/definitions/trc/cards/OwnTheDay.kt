package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OwnTheDay = card("Own the Day") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Battlefront — This spell costs {1} less to cast for each opponent you attacked this turn.\n" +
        "Untap all creatures that attacked this turn. After this main phase, there is an additional combat " +
        "phase followed by an additional main phase."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.opponentsAttackedThisTurn()))
        )
    }

    spell {
        effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Creature.attackedThisTurn())) then Effects.If(
            Conditions.IsInPhase(Phase.PRECOMBAT_MAIN, Phase.POSTCOMBAT_MAIN, yoursOnly = false),
            Effects.AddCombatPhase then Effects.AddMainPhase
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Tomáš Honz"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/558edfb8-eaf1-4d8e-927c-85a43d2a01d7.jpg?1793197389"
        ruling("2026-10-07", "Opponents you attacked this turn that left the game later in the turn are still counted by battlefront abilities. For example, if you attack three opponents and one of them loses the game as a result, then you cast Own the Day during your second main phase, it will cost {3} less to cast.")
        ruling("2026-10-07", "Battlefront abilities won't count an opponent if you attacked only planeswalkers that player controlled and/or battles that player protected and not the player themself.")
        ruling("2026-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
