package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TogetherForever = card("Together Forever") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, support 2. (Put a +1/+1 counter on each of up to two target " +
        "creatures.)\n" +
        "{1}: Choose target creature with a counter on it. When that creature dies this turn, return that " +
        "card to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter(GameObjectFilter.Creature.withAnyCounter()))
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = t,
            effect = Effects.ReturnToHandFromGraveyard(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baef97c2-9b1e-470f-8aeb-a64ef0e66eaa.jpg?1783934867"
        ruling("2018-06-08", "Together Forever's activated ability checks whether the target creature has a counter on it as the ability is activated and as the ability resolves. If the creature loses its counters later in the turn, the delayed triggered ability will still return it to its owner's hand when it dies.")
        ruling("2018-06-08", "You can't put more than one +1/+1 counter on any one target using the support action.")
        ruling("2018-06-08", "If a creature without counters receives enough -1/-1 counters to reduce its toughness to 0 or less, Together Forever's ability can't be activated before state-based actions put that creature into its owner's graveyard.")
        ruling("2018-06-08", "If some, but not all, targets for a spell become illegal, the remaining targets are affected as appropriate. If all of a spell's targets become illegal, that spell doesn't resolve.")
        ruling("2018-06-08", "Support can target a creature another player controls.")
        ruling("2018-06-08", "If a spell with support has other abilities that target creatures, those abilities and the support ability can target the same creature.")
    }
}
