package com.wingedsheep.mtg.sets.definitions.spm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Anti-Venom, Horrifying Healer — Marvel's Spider-Man #1
 * {W}{W}{W}{W}{W} · Legendary Creature — Symbiote Hero · 5/5
 *
 * When Anti-Venom enters, if he was cast, return target creature card from your graveyard to
 * the battlefield.
 * If damage would be dealt to Anti-Venom, prevent that damage and put that many +1/+1 counters
 * on him.
 *
 * The damage clause says "prevent", not "instead", so it is a prevention effect ([PreventDamage])
 * whose `onPrevented` rest puts `wouldBeDamage()` +1/+1 counters on him — the shape of The
 * Mindskinner's "prevent that damage. Each opponent mills that many": damage that can't be prevented
 * is dealt, and he still gets the counters.
 */
val AntiVenomHorrifyingHealer = card("Anti-Venom, Horrifying Healer") {
    manaCost = "{W}{W}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Symbiote Hero"
    power = 5
    toughness = 5
    oracleText = "When Anti-Venom enters, if he was cast, return target creature card from your " +
        "graveyard to the battlefield.\n" +
        "If damage would be dealt to Anti-Venom, prevent that damage and put that many +1/+1 " +
        "counters on him."

    // When Anti-Venom enters, if he was cast, reanimate a creature from your graveyard.
    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasCast
        val creature = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOntoBattlefield(creature)
    }

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
            onPrevented = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.wouldBeDamage(), EffectTarget.Self)
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Néstor Ossandón Leal"
        flavorText = "\"You are a sickness on this city. I am the cure!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/6/560384fe-7be0-4b93-a515-2fe687ab2492.jpg?1783905365"
    }
}
