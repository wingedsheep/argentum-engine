package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RammasEchorAncientShield = card("Rammas Echor, Ancient Shield") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Artifact"
    oracleText = "Whenever you cast your second spell each turn, draw a card, then create a 0/3 white Wall creature " +
        "token with defender.\n" +
        "At the beginning of combat on your turn, creatures you control with defender gain exalted until " +
        "end of turn. (Whenever a creature you control attacks alone, it gets +1/+1 until end of turn for " +
        "each instance of exalted among permanents you control.)"

    triggeredAbility {
        trigger = Triggers.you.castsNth(2)
        effect = Effects.DrawCards(1) then Effects.CreateToken(
            power = 0, toughness = 3, count = 1,
            creatureTypes = setOf("Wall"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.DEFENDER),
            imageUri = "https://cards.scryfall.io/normal/front/e/8/e8ae8c31-70cb-44e1-a105-f4d29f1f9356.jpg?1783933354"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Group.grantKeywordToAll(Keyword.EXALTED, GroupFilter(GameObjectFilter.Creature.youControl().withKeyword(Keyword.DEFENDER)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "505"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/558c1fcc-cb01-4031-ada5-4e39d65aee27.jpg?1783914195"
        ruling("2023-11-03", "If Rammas Echor was the second spell you cast in a turn, its first ability won't trigger that turn.")
        ruling("2023-11-03", "A creature attacks alone if it's the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, exalted won't trigger if you attack with multiple creatures and all but one of them are removed from combat.")
        ruling("2023-11-03", "Spells that were cast before Rammas Echor, Ancient Shield entered the battlefield count. If Rammas Echor was the first spell you cast in a turn, the next spell you cast that turn is your second spell.")
    }
}
