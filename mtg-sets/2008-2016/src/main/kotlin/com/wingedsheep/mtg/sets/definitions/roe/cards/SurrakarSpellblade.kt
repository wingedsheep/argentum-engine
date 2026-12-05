package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Surrakar Spellblade
 * {1}{U}{U}
 * Creature — Surrakar
 * 2/1
 * Whenever you cast an instant or sorcery spell, you may put a charge counter on this creature.
 * Whenever this creature deals combat damage to a player, you may draw X cards, where X is the
 * number of charge counters on it.
 *
 * The "may" covers the whole draw — all X cards or none (2010-06-15 ruling). X reads the counters
 * on resolution, falling back to last-known information if the Spellblade has left the battlefield.
 */
val SurrakarSpellblade = card("Surrakar Spellblade") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Surrakar"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast an instant or sorcery spell, you may put a charge counter on this creature.\n" +
        "Whenever this creature deals combat damage to a player, you may draw X cards, where X is the " +
        "number of charge counters on it."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.May(Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.CHARGE)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a4199be-e1ec-4f0e-a31f-29a7007128a5.jpg?1783941990"
        ruling(
            "2010-06-15",
            "When Surrakar Spellblade's second ability resolves, you either draw a card for each charge " +
                "counter on it or you draw no cards at all."
        )
        ruling(
            "2010-06-15",
            "If Surrakar Spellblade leaves the battlefield after its second ability triggers but before it " +
                "resolves, its last existence on the battlefield is checked to determine how many charge " +
                "counters were on it."
        )
    }
}
