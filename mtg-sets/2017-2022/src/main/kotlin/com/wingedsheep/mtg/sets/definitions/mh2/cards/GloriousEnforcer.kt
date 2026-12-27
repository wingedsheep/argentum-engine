package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GloriousEnforcer = card("Glorious Enforcer") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 5
    toughness = 5
    oracleText = "Flying, lifelink\n" +
        "At the beginning of each combat, if you have more life than an opponent, this creature gains double strike until end of turn."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lifeTotal(Player.You),
            ComparisonOperator.GT,
            DynamicAmounts.leastAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.EachOpponent)
        )
        effect = Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Eric Deschamps"
        flavorText = "\"You are unworthy of life, but take heart. You have earned a clean death.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de1365aa-e814-471b-8c9e-cf4c5011bcc3.jpg?1783926892"
        ruling("2021-06-18", "Glorious Enforcer's triggered ability checks whether you have more life than an opponent at the beginning of each combat to see if it triggers. If you don't, the ability won't trigger at all. The ability will check again as it tries to resolve. If you don't at that time, the ability won't do anything. You must have more life than an opponent at both times for Glorious Enforcer to get double strike. It does not, however, need to be the same opponent both times.")
        ruling("2021-06-18", "After the triggered ability resolves, Glorious Enforcer will continue to have double strike until the end of the turn no matter what players' life totals are.")
    }
}
