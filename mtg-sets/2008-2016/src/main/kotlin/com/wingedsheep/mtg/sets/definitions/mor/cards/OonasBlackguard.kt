package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Oona's Blackguard — Morningtide #72
 * {1}{B} · Creature — Faerie Rogue · 1/1
 *
 * Flying
 * Each other Rogue creature you control enters with an additional +1/+1 counter on it.
 * Whenever a creature you control with a +1/+1 counter on it deals combat damage to a player, that
 * player discards a card.
 *
 * The counter line is Sage of Fables' `otherOnly` [EntersWithCounters] replacement narrowed to Rogue
 * creatures (a Rogue entering simultaneously with the Blackguard gets nothing, per ruling). The
 * discard is Bred for the Hunt's per-creature damage observer with Cabal Slaver's effect: "that
 * player" is the damaged player, bound as `Player.TriggeringPlayer`.
 */
val OonasBlackguard = card("Oona's Blackguard") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Rogue"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Each other Rogue creature you control enters with an additional +1/+1 counter on it.\n" +
        "Whenever a creature you control with a +1/+1 counter on it deals combat damage to a player, " +
        "that player discards a card."

    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = 1,
            otherOnly = true,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.withSubtype(Subtype.ROGUE).youControl(),
                to = Zone.BATTLEFIELD,
            ),
        )
    )

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.youControl().withCounter(CounterType.PLUS_ONE_PLUS_ONE)
        ).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Whenever a creature you control with a +1/+1 counter on it deals combat damage " +
            "to a player, that player discards a card."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/180abc09-b098-4a51-bf4f-c1ad7c5e1c30.jpg?1783942791"
        ruling(
            "2008-04-01",
            "If a Rogue would normally enter with a certain number of +1/+1 counters on it, it enters " +
                "with that many +1/+1 counters plus one on it instead. If a Rogue would normally enter " +
                "with no +1/+1 counters on it, it enters with one +1/+1 counter on it instead."
        )
        ruling(
            "2008-04-01",
            "The creature gets the counter if it would enter under your control. It doesn't matter who " +
                "owns the creature or what zone it enters from (such as your opponent's graveyard, for example)."
        )
        ruling(
            "2008-04-01",
            "The effects from more than one of these cards are cumulative. That is, if you have two " +
                "Oona's Blackguard on the battlefield, Rogue creatures you control enter with two " +
                "additional +1/+1 counters on them."
        )
        ruling(
            "2008-04-01",
            "If Oona's Blackguard enters at the same time as another Rogue (due to Living End, for " +
                "example), that creature doesn't get a +1/+1 counter."
        )
    }
}
