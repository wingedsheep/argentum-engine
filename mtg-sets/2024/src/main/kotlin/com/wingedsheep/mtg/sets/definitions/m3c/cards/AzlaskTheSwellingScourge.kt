package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AzlaskTheSwellingScourge = card("Azlask, the Swelling Scourge") {
    manaCost = "{3}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Eldrazi"
    power = 2
    toughness = 2
    oracleText = "Whenever Azlask or another colorless creature you control dies, you get an experience counter.\n" +
        "{W}{U}{B}{R}{G}: Creatures you control get +X/+X until end of turn, where X is the number of " +
        "experience counters you have. Scions and Spawns you control gain indestructible and annihilator 1 " +
        "until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().exactlyColors(0) or GameObjectFilter.Any.sourceItself()).dies()
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Mana("{W}{U}{B}{R}{G}")
        effect = Effects.Pipeline {
            val bonus = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)
            run(Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.ModifyStats(bonus, bonus, EffectTarget.IterationEntity)))
            val brood = GroupFilter(GameObjectFilter.Permanent.youControl() and (
                GameObjectFilter.Any.withSubtype("Scion") or GameObjectFilter.Any.withSubtype("Spawn")
            ))
            run(Effects.ForEachInGroup(
                brood, Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity) then
                    Effects.GrantTriggeredAbility(
                        TriggeredAbility.create(
                            trigger = Triggers.self.attacks(),
                            effect = Effects.Sacrifice(GameObjectFilter.Permanent, 1, EffectTarget.PlayerRef(Player.DefendingPlayer)),
                        ),
                        EffectTarget.IterationEntity
                    )
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ced9db11-ba95-4b09-89b6-0b49ffb1fa82.jpg?1783911437"
        ruling("2024-06-07", "The value of X is determined only once, as Azlask's last ability resolves.")
        ruling("2024-06-07", "Annihilator abilities trigger and resolve during the declare attackers step. The defending player sacrifices the required number of permanents of their choice before they declare blockers. Any creatures sacrificed this way won't be able to block.")
        ruling("2024-06-07", "If a creature with annihilator is attacking a planeswalker, and the defending player chooses to sacrifice that planeswalker, the attacking creature continues to attack. It may be blocked. If it isn't blocked, it simply won't deal combat damage to anything.")
        ruling("2024-06-07", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the first ability, from another ability, from proliferating, and so on.")
    }
}
