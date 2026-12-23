package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Norritt = card("Norritt") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 1
    toughness = 1
    oracleText = "{T}: Untap target blue creature.\n" +
        "{T}: Choose target non-Wall creature the active player has controlled continuously since the " +
        "beginning of the turn. That creature attacks this turn if able. Destroy it at the beginning of " +
        "the next end step if it didn't attack this turn. Activate only before attackers are declared."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature.withColor(Color.BLUE))
        effect = Effects.Untap(creature)
    }

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.BeforeAttackersDeclared))
        val creature = target(TargetFilter(GameObjectFilter.Creature
            .notSubtype(Subtype.WALL)
            .controlledByActivePlayer()
            .controlledSinceTurnBegan()
        ))
        effect = Effects.MarkMustAttackThisTurn(creature) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                watchedTarget = creature,
                effect = Effects.If(
                    condition = Conditions.EntityMatches(
                        EffectTarget.TriggeringEntity, GameObjectFilter.Any.didntAttackThisTurn()
                    ),
                    then = Effects.Destroy(EffectTarget.TriggeringEntity)
                )
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "155"
        artist = "Mike Raabe"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35abefe6-c39b-4fe5-b2e3-d213f0c4f447.jpg?1783947497"
        ruling("2013-09-20", "If a turn has multiple combat phases, the ability can only be activated before the beginning of the declare attackers step of the first combat phase in that turn.")
        ruling("2004-10-04", "The creature is destroyed if it does not attack because it simply can’t do so legally.")
    }
}
