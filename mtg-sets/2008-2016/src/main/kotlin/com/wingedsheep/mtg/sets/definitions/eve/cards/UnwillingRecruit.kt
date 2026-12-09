package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Unwilling Recruit (Eventide #64)
 * {X}{R}{R}{R}
 * Sorcery
 *
 * Gain control of target creature until end of turn. Untap that creature. It gets +X/+0 and gains
 * haste until end of turn.
 */
val UnwillingRecruit = card("Unwilling Recruit") {
    manaCost = "{X}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of target creature until end of turn. Untap that creature. It gets +X/+0 " +
        "and gains haste until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), t) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Dave Allsop"
        flavorText = "Frorn didn't want to be kept, but he didn't want to be thrown back either."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1cdd83c-50e2-4c04-a4fe-1fe2f545c7a2.jpg?1783942681"
        ruling(
            "2008-08-01",
            "You may target a creature you already control with Unwilling Recruit. If you do, you'll gain " +
                "control of that creature (which usually won't have any visible effect), untap it, and it'll " +
                "get +X/+0 until end of turn.",
        )
    }
}
