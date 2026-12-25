package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DeathKiss = card("Death Kiss") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beholder"
    power = 5
    toughness = 5
    oracleText = "Whenever a creature an opponent controls attacks one of your opponents, double its power until " +
        "end of turn.\n" +
        "{X}{X}{R}: Monstrosity X. (If this creature isn't monstrous, put X +1/+1 counters on it and it " +
        "becomes monstrous.)\n" +
        "When this creature becomes monstrous, goad up to X target creatures your opponents control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerIsOpponentOf(Player.DefendingPlayer)
        effect = Effects.ModifyStats(DynamicAmounts.triggeringPower(), DynamicAmounts.fixed(0), EffectTarget.TriggeringEntity)
    }

    activatedAbility {
        cost = Costs.Mana("{X}{X}{R}")
        effect = Effects.Monstrosity(DynamicAmounts.xValue())
    }

    triggeredAbility {
        trigger = Triggers.self.becomesMonstrous()
        target = TargetObject(filter = TargetFilter.CreatureOpponentControls, unlimited = true, dynamicMaxCount = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Goad(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "629"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc0c414b-4345-4787-8a9e-d9f82c5ba9b9.jpg?1783922529"
        ruling("2022-06-10", "To double a creature's power, it gets +X/+0, where X is its power as that ability resolves.")
        ruling("2022-06-10", "Once a creature becomes monstrous, it can't become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens.")
        ruling("2022-06-10", "Monstrous isn't an ability that a creature has. It's just something true about that creature. If the creature stops being a creature or loses its abilities, it will continue to be monstrous.")
        ruling("2022-06-10", "An ability that triggers when a creature becomes monstrous won't trigger if that creature isn't on the battlefield when its monstrosity ability resolves.")
    }
}
