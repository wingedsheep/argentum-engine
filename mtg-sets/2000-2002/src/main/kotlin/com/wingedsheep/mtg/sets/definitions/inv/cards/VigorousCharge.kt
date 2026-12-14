package com.wingedsheep.mtg.sets.definitions.inv.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vigorous Charge
 * {G}
 * Instant
 * Kicker {W}
 * Target creature gains trample until end of turn. Whenever that creature deals
 * combat damage this turn, if this spell was kicked, you gain life equal to that damage.
 *
 * The "whenever" clause is a delayed triggered ability (CR 603.7), not one the creature gains: the
 * spell's controller gains the life, even if the creature changes hands or loses all abilities.
 */
val VigorousCharge = card("Vigorous Charge") {
    manaCost = "{G}"
    colorIdentity = "GW"
    typeLine = "Instant"
    oracleText = "Kicker {W} (You may pay an additional {W} as you cast this spell.)\n" +
        "Target creature gains trample until end of turn. Whenever that creature deals combat damage this turn, " +
        "if this spell was kicked, you gain life equal to that damage."

    keywordAbility(KeywordAbility.kicker("{W}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.If(
                condition = WasKicked,
                then = Effects.CreateDelayedTrigger(
                    effect = Effects.GainLife(DynamicAmounts.triggerDamageAmount()),
                    trigger = Triggers.self.dealsCombatDamage(),
                    watchedTarget = t,
                )
            )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "222"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af6f57ad-d370-4c81-8da0-c15d87725ab1.jpg?1562930306"
    }
}
