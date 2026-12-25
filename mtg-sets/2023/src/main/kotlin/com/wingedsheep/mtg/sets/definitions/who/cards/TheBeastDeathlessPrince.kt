package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheBeastDeathlessPrince = card("The Beast, Deathless Prince") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "When you cast this spell, gain control of target creature until end of turn. Untap it. It gains " +
        "menace and haste until end of turn.\n" +
        "The Beast enters tapped with six stun counters on it. (If it would become untapped, remove a stun " +
        "counter from it instead.)\n" +
        "Whenever a creature deals combat damage to its owner, untap The Beast and draw a card."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.MENACE, t) then Effects.GrantKeyword(Keyword.HASTE, t)
    }

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithCounters(counterType = CounterType.STUN, count = 6))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dealsCombatDamage(Recipient.AnyPlayer)
        triggerRestriction = Conditions.TriggeringPlayerIs(Player.OwnerOfTriggeringEntity)
        effect = Effects.Untap(EffectTarget.Self) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "114"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6218badd-d352-4e6d-9c84-f1e3f2f84695.jpg?1783914641"
    }
}
