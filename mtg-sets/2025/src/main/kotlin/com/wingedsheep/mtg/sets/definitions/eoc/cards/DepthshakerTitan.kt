package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DepthshakerTitan = card("Depthshaker Titan") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Robot"
    power = 5
    toughness = 5
    oracleText = "When this creature enters, any number of target noncreature artifacts you control become 3/3 " +
        "artifact creatures. Sacrifice them at the beginning of the next end step.\n" +
        "Each artifact creature you control has melee, trample, and haste. (Whenever a creature with melee " +
        "attacks, it gets +1/+1 until end of turn for each opponent you attacked this combat.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter(GameObjectFilter.Artifact.youControl().withCardPredicate(CardPredicate.IsNoncreature)),
            unlimited = true
        )
        effect = Effects.Pipeline {
            val animated = gather(CardSource.ChosenTargets)
            run(Effects.ForEachTarget(
                Effects.BecomeCreature(EffectTarget.ContextTarget(0), 3, 3, duration = Duration.Permanent)
            ))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(animated),
                effect = Effects.Pipeline {
                    sacrifice(filter(animated, GameObjectFilter.Permanent.youControl()))
                }
            ))
        }
    }

    val robots = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val opponents = DynamicAmounts.opponentsAttackedThisCombat()
                effect = Effects.ModifyStats(opponents, opponents, EffectTarget.Self)
            },
            filter = robots
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, robots)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, robots)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "PINDURSKI"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/972f3582-ad7c-4fe9-af29-90fa695a623f.jpg?1783906065"
        ruling("2025-07-25", "If Depthshaker Titan’s first ability causes a Vehicle to become an artifact creature, it doesn’t count as “crewing” that Vehicle for any ability that would trigger due to a Vehicle becoming crewed.")
        ruling("2025-07-25", "If Depthshaker Titan’s first ability causes a Vehicle to become an artifact creature, its base power and toughness will be set to 3/3. Crewing that Vehicle will not restore its power and toughness. Similarly, if the ability causes a permanent with station to become an artifact creature, putting an amount of charge counters on it greater than or equal to the amount required for it to become an artifact creature won’t overwrite the base power and toughness set by Depthshaker Titan’s first ability.")
    }
}
