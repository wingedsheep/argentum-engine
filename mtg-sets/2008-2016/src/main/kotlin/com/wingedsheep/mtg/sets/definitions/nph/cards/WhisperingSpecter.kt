package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Whispering Specter — New Phyrexia #77
 * {1}{B}{B} · Creature — Phyrexian Specter · 1/1
 *
 * The poison counters are counted on resolution, so the one its own infect damage just gave counts.
 * "If you do" gates on the sacrifice actually happening ([SuccessCriterion.PermanentsSacrificed]).
 */
val WhisperingSpecter = card("Whispering Specter") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Specter"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Whenever this creature deals combat damage to a player, you may sacrifice it. If you do, that player discards a card for each poison counter they have."

    keywords(Keyword.FLYING, Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.SacrificeTarget(EffectTarget.Self),
                then = Effects.Discard(
                    DynamicAmounts.playerCounterCount(CounterType.POISON, Player.TriggeringPlayer),
                    EffectTarget.PlayerRef(Player.TriggeringPlayer),
                ),
                successCriterion = SuccessCriterion.PermanentsSacrificed,
            )
        )
        description = "Whenever this creature deals combat damage to a player, you may sacrifice it. " +
            "If you do, that player discards a card for each poison counter they have."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcb1b486-e336-4e88-b635-b6ff18cb4841.jpg?1783941310"
        ruling("2011-06-01", "You choose whether or not to sacrifice Whispering Specter, and the number of poison counters the player has is counted, when the triggered ability resolves.")
    }
}
