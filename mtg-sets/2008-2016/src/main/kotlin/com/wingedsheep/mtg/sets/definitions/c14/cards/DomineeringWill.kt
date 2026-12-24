package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DomineeringWill = card("Domineering Will") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player gains control of up to three target nonattacking creatures until end of turn. Untap " +
        "those creatures. They block this turn if able."

    spell {
        val player = target(Targets.Player)
        val creatures = targets(
            TargetFilter.Creature.withStatePredicate(StatePredicate.Not(StatePredicate.IsAttacking)),
            count = 3,
            optional = true,
        )
        val creature = EffectTarget.IterationEntity
        effect = Effects.If(
            condition = Conditions.TargetIsPlayer(0),
            then = Effects.ForEachTargetOf(creatures, Effects.GiveControl(creature, player, Duration.EndOfTurn)),
        ) then Effects.ForEachTargetOf(creatures, Effects.Untap(creature)) then
            Effects.ForEachTargetOf(creatures, Effects.MarkMustBlockThisTurn(creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Mike Sass"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/daec34ec-964f-456b-b1af-4eb4fb41c968.jpg?1783938872"
        ruling("2014-11-07", "Each of those creatures blocks only if it's able to do so as the declare blockers step begins. If, at that time, one of the creatures is tapped, is affected by a spell or ability that says it can't block, or no creatures are attacking that creature's controller or a planeswalker controlled by that player, then it doesn't block. If there's a cost associated with having the creature block, the player isn't forced to pay that cost, so it doesn't block in that case either.")
        ruling("2014-11-07", "Notably, Domineering Will doesn't give any of the target creatures haste. Unless they have haste due to some other means, they won't be able to attack that turn.")
        ruling("2014-11-07", "The controller of the creatures still chooses which attacking creature each of the three target creatures blocks.")
    }
}
