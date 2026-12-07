package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Retaliator Griffin — Alara Reborn #123
 * {1}{R}{G}{W} · Creature — Griffin · 2/2
 *
 * Flying
 * Whenever a source an opponent controls deals damage to you, you may put that many +1/+1 counters
 * on this creature.
 *
 * Flameblade Angel's "source an opponent controls deals damage to you" trigger (any source — spell,
 * ability source or creature) paired with War Elemental's "that many" counters, read from the damage
 * amount in the trigger context. "You may" is a resolution-time yes/no (`optional`).
 */
val RetaliatorGriffin = card("Retaliator Griffin") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "RGW"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever a source an opponent controls deals damage to you, you may put that many +1/+1 " +
        "counters on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.opponentControls()).dealsDamage(Recipient.You)
        optional = true
        effect = Effects.AddDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            amount = DynamicAmounts.triggerDamageAmount(),
            target = EffectTarget.Self,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Jesper Ejsing"
        flavorText = "For every eye, an eye. For every tooth, a tooth. Griffins are nothing if not fair."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/289adeb9-952d-437e-aa66-358a780dc083.jpg?1783942415"
        ruling(
            "2009-05-01",
            "If the source of the damage is a permanent, Retaliator Griffin checks whether an opponent " +
                "controls that permanent at the time that damage is dealt. If the permanent has left the " +
                "battlefield by then, its last known information is used. If the source of the damage is a " +
                "spell, whether it's controlled by an opponent is obvious. If the source of the damage is a " +
                "card in some other zone (such as a cycled Jund Sojourners), Retaliator Griffin checks " +
                "whether the card's owner, rather than its controller, is an opponent."
        )
        ruling(
            "2009-05-01",
            "If Retaliator Griffin is dealt lethal damage at the same time that you're dealt damage by a " +
                "source an opponent controls, Retaliator Griffin will be put into a graveyard before it " +
                "would receive any counters. Its ability will still trigger, but it will do nothing when it " +
                "resolves."
        )
    }
}
