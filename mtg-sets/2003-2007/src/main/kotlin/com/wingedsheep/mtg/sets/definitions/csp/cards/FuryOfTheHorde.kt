package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fury of the Horde — Coldsnap #81 (canonical printing)
 * {5}{R}{R} · Sorcery
 *
 * The phases are gated on resolving during a main phase, anyone's (first ruling); the untap is not.
 */
val FuryOfTheHorde = card("Fury of the Horde") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "You may exile two red cards from your hand rather than pay this spell's mana cost.\n" +
        "Untap all creatures that attacked this turn. After this main phase, there is an additional combat phase followed by an additional main phase."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 2,
                filter = GameObjectFilter.Any.withColor(Color.RED),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attackedThisTurn()),
            Effects.Untap(EffectTarget.IterationEntity)
        ) then Effects.If(
            Conditions.IsInPhase(Phase.PRECOMBAT_MAIN, Phase.POSTCOMBAT_MAIN, yoursOnly = false),
            Effects.AddCombatPhase then Effects.AddMainPhase
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Stephen Tappin"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3223ef9-787a-40ac-8ab2-79ac75664aa2.jpg?1783943340"
        ruling("2006-07-15", "If it's somehow not a main phase when Fury of the Horde resolves, all it does is untap all creatures that attacked that turn. No new phases are created.")
        ruling("2006-07-15", "Paying the alternative cost doesn't change when you can cast the spell. A creature spell you cast this way, for example, can still only be cast during your main phase while the stack is empty.")
        ruling("2006-07-15", "You can't exile a card from your hand to pay for itself. At the time you would pay costs, that card is on the stack, not in your hand.")
    }
}
