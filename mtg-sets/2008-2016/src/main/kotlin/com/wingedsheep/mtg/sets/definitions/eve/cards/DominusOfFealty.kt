package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Dominus of Fealty
 * {U/R}{U/R}{U/R}{U/R}{U/R}
 * Creature — Spirit Avatar
 * 4/4
 * Flying
 * At the beginning of your upkeep, you may gain control of target permanent until end of turn.
 * If you do, untap it and it gains haste until end of turn.
 */
val DominusOfFealty = card("Dominus of Fealty") {
    manaCost = "{U/R}{U/R}{U/R}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Spirit Avatar"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, you may gain control of target permanent until end of turn. " +
        "If you do, untap it and it gains haste until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        optional = true
        val t = target(TargetFilter.Permanent)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t)
        description = "At the beginning of your upkeep, you may gain control of target permanent until end of turn. " +
            "If you do, untap it and it gains haste until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Kev Walker"
        flavorText = "\"Nothing is truly your own. It is his, whether you know it or not.\"\n—*The Seer's Parables*"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4ff447e1-bbcc-4ada-87c0-04b6b144c2cd.jpg?1783942672"
    }
}
