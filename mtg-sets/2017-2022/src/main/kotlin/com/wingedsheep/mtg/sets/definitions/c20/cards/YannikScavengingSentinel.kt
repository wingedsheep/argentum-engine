package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val YannikScavengingSentinel = card("Yannik, Scavenging Sentinel") {
    manaCost = "{2}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Hyena Beast"
    power = 3
    toughness = 3
    oracleText = "Partner with Nikara, Lair Scavenger\n" +
        "Vigilance\n" +
        "When Yannik enters, exile another creature you control until Yannik leaves the battlefield. When " +
        "you do, distribute X +1/+1 counters among any number of target creatures, where X is the exiled " +
        "creature's power."

    keywordAbility(KeywordAbility.partnerWith("Nikara, Lair Scavenger"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            Effects.May(
                Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.Any.named("Nikara, Lair Scavenger"),
                    count = 1,
                    destination = SearchDestination.HAND,
                    reveal = true,
                    shuffleAfter = true,
                )
            ),
        )
    }

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(
            condition = Conditions.SourceInZone(Zone.BATTLEFIELD),
            then = Effects.Pipeline {
                val creatures = gather(GroupFilter.OtherCreaturesYouControl)
                val chosen = chooseExactly(1, creatures, prompt = "Exile another creature until Yannik leaves")
                ifNotEmpty(chosen) {
                    val power = storeNumber(DynamicAmounts.powerOf(chosen.asTarget))
                    run(Effects.ReflexiveTrigger(
                        action = Effects.MoveUntilSourceLeaves(chosen.asTarget, Zone.EXILE),
                        optional = false,
                    ) {
                        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = power.amount)
                        effect = Effects.DistributeCountersAmongTargets(power.amount)
                    })
                }
            },
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "19"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11c0e89b-ab29-4739-a88e-1e7966d87d25.jpg?1783931226"
        ruling("2020-04-17", "Yannik can be the target of its own reflexive triggered ability.")
        ruling("2020-04-17", "If one of the target creatures becomes an illegal target in response to the reflexive triggered ability, the +1/+1 counters that would have been put on that creature are lost. They can't be put on another legal target.")
        ruling("2020-04-17", "If a token is exiled this way, it will cease to exist and won't return to the battlefield. It will still let the ability distribute counters.")
        ruling("2020-04-17", "Yannik's triggered ability doesn't target the creature you control. That creature is chosen as the triggered ability resolves. After it's exiled, the reflexive triggered ability triggers and targets are chosen to receive the counters.")
        ruling("2020-04-17", "Use the power of the creature as it last existed on the battlefield to determine how many +1/+1 counters to distribute.")
        ruling("2020-04-17", "Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled.")
        ruling("2020-04-17", "You choose how the counters will be distributed as you put the reflexive triggered ability onto the stack. Each target creature must be assigned at least one counter.")
        ruling("2020-04-17", "You may choose zero target creatures for Yannik's reflexive triggered ability. If you do, no creature receives +1/+1 counters.")
        ruling("2020-04-17", "If Yannik leaves the battlefield before its triggered ability resolves, you won't exile any creature you control. Yannik's reflexive triggered ability won't trigger.")
    }
}
