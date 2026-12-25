package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FerociousColonist = card("Ferocious Colonist") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Klingon Citizen"
    power = 0
    toughness = 1
    oracleText = "Double strike\n" +
        "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you " +
        "attacked this combat.)"

    keywords(Keyword.DOUBLE_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.opponentsAttackedThisCombat(), DynamicAmounts.opponentsAttackedThisCombat(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Thanh Tuấn"
        flavorText = "\"Is the war going so badly that the Dominion has been reduced to raiding my kitchen?\""
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cb42c08-b167-40ac-a9be-00630ba31b83.jpg?1793196999"
        ruling("2026-10-07", "Melee will trigger if the creature with melee attacks a planeswalker or battle. However, the effect counts only opponents (and not planeswalkers or battles) that you attacked with a creature when determining the bonus.")
        ruling("2026-10-07", "It doesn't matter how many creatures you attacked a player with, only that you attacked a player with at least one creature. For example, if you attack one player with Ferocious Colonist and another player with five creatures, Ferocious Colonist will get +2/+2 until end of turn.")
        ruling("2026-10-07", "Creatures that enter the battlefield attacking were never declared as attackers, so they won't count toward melee's effect. Similarly, if a creature with melee enters the battlefield attacking, melee won't trigger.")
        ruling("2026-10-07", "You determine the size of the bonus as the melee ability resolves. Count each opponent that you attacked with one or more creatures. It doesn't matter if the attacking creatures are still attacking or even if they are still on the battlefield. It also doesn't matter if the opponent you attacked is still in the game.")
    }
}
