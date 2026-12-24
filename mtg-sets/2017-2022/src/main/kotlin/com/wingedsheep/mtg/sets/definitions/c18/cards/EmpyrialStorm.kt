package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmpyrialStorm = card("Empyrial Storm") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell, copy it for each time you've cast your commander from the command zone " +
        "this game.\n" +
        "Create a 4/4 white Angel creature token with flying."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.TriggeringEntity,
            copies = DynamicAmounts.commanderCastCount(),
            mayChooseNewTargets = false,
        )
    }

    spell {
        effect = Effects.CreateToken(
            power = 4, toughness = 4,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Angel"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/6/a/6ac609aa-49d1-4330-b718-a90b0560da52.jpg?1783934357",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Mark Poole"
        flavorText = "An inspiring and glorious ascent."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbfb7f01-87bf-4eb6-8a8f-3401f37c3ebf.jpg?1783934345"
        ruling("2018-07-13", "Each Storm’s triggered ability counts only how many times you’ve cast your commander from the command zone before that triggered ability resolves. If you cast your commander again later, you won’t get another copy.")
        ruling("2018-07-13", "Each Storm’s triggered ability can copy the Storm spell even if that spell is countered before that ability resolves.")
        ruling("2018-07-13", "The copies are created on the stack, so they’re not “cast.” Abilities that trigger when a player casts a spell (such as the Storm’s ability itself) won’t trigger.")
        ruling("2018-07-13", "If your commander was countered, that time you cast it still counts.")
        ruling("2018-10-05", "If you have multiple commanders, you’ll copy this spell for each time you’ve cast either of them. For example, if you’ve cast one commander once and one twice, you’ll copy this spell three times.")
    }
}
