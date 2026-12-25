package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheMoment = card("The Moment") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "At the beginning of your upkeep, put a time counter on The Moment.\n" +
        "{2}, {T}: Untap target creature you control. It phases out until The Moment leaves the battlefield.\n" +
        "{3}, {T}: Destroy each nonland permanent with mana value less than or equal to the number of time " +
        "counters on The Moment. Then sacrifice The Moment. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.Untap(t) then Effects.PhaseOutUntilLeaves(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.DestroyAll(GameObjectFilter.NonlandPermanent.manaValueAtMostDynamic(DynamicAmounts.countersOnSelf(CounterType.TIME))) then Effects.SacrificeTarget(EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "180"
        artist = "Patrik Hell"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f233e7db-321f-4ab1-ae49-e45eae188f3f.jpg?1783914614"
        ruling("2023-10-13", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
        ruling("2023-10-13", "If The Moment leaves the battlefield before its first activated ability resolves, the target creature will be untapped, but won't phase out.")
        ruling("2023-10-13", "While a permanent is phased out, it's treated as though it doesn't exist. It can't be the target of spells or abilities, its static abilities have no effect on the game, its triggered abilities can't trigger, it can't attack or block, and so on.")
        ruling("2023-10-13", "A creature phased out by The Moment doesn't phase in during its controller's untap step as normal. Rather, it phases in immediately after The Moment leaves the battlefield.")
        ruling("2023-10-13", "Any continuous effects with a \"for as long as\" duration ignore phased-out objects. Any such effects will expire if their conditions are no longer met after ignoring the phased-out objects.")
        ruling("2023-10-13", "Any one-shot effects that are waiting \"until [this] leaves the battlefield,\" won't happen when a permanent phases out.")
        ruling("2023-10-13", "Each Aura and Equipment attached to a permanent that's phasing out also phases out. They will phase in with that permanent and still be attached to it. Similarly, permanents that phase out with counters phase in with those counters.")
        ruling("2023-10-13", "Abilities that trigger when a creature becomes tapped won't trigger when the creature phases in tapped.")
        ruling("2023-10-13", "The Moment's last ability will destroy itself before you can sacrifice it if there are two or more time counters on it as its last ability resolves. Effects that trigger when you sacrifice a permanent will not trigger when it is destroyed this way.")
        ruling("2023-10-13", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-10-13", "An attacking or blocking creature that phases out is removed from combat.")
    }
}
