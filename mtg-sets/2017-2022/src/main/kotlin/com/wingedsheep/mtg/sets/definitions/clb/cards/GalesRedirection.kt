package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GalesRedirection = card("Gale's Redirection") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Exile target spell, then roll a d20 and add that spell's mana value.\n" +
        "1—14 | You may cast the exiled card for as long as it remains exiled, and you may spend mana as " +
        "though it were mana of any color to cast that spell.\n" +
        "15+ | You may cast the exiled card without paying its mana cost for as long as it remains exiled."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val cost = storeNumber(DynamicAmounts.manaValueOf(t))
            val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            run(Effects.Pipeline {
                    val result = rollDiceResult(sides = 20, modifier = cost.amount)
                    run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(14)), Effects.GrantMayPlayFromExile(exiled, MayPlayExpiry.Permanent, withAnyManaColor = true, nonLandOnly = true), Effects.GrantFreeCastTargetFromExile(exiled.asTarget)))
                })
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f5ddcf8-c87b-4a26-b226-8593f517a74a.jpg?1783922788"
        ruling("2022-06-10", "If the spell had {X} in its mana cost, X will be whatever value it had on the stack when calculating its mana value.")
        ruling("2022-06-10", "If the exiled card is an adventurer card, you may cast the Adventure spell this way.")
        ruling("2022-06-10", "Gale's Redirection exiles the spell directly from the stack without countering it. Because of this, it's effective against spells that can't be countered.")
    }
}
