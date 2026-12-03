package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Septic Rats — Mirrodin Besieged #55
 * {1}{B}{B} · Creature — Phyrexian Rat · 2/2
 *
 * Infect
 * Whenever this creature attacks, if defending player is poisoned, it gets +1/+1 until end of turn.
 *
 * "Poisoned" is one or more poison counters. The intervening-if (CR 603.4) is checked both when the
 * attack trigger fires and on resolution; `Player.DefendingPlayer` resolves through the Rats'
 * combat assignment, as on Reaper of Night and Chained Throatseeker.
 */
val SepticRats = card("Septic Rats") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Rat"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "Whenever this creature attacks, if defending player is poisoned, it gets +1/+1 until end of turn."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.PoisonCountersAtLeast(1, Player.DefendingPlayer)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        description = "Whenever this creature attacks, if defending player is poisoned, it gets +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Cos Koniotis"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e7915d9-b941-4675-9a1b-18e579977144.jpg?1783941381"
    }
}
