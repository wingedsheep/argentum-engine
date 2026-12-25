package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LordJyscalGuado = card("Lord Jyscal Guado") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit Cleric"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "At the beginning of each end step, if you put a counter on a creature this turn, investigate. " +
        "(Create a Clue token. It's an artifact with \"{2}, Sacrifice this token: Draw a card.\")"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.PutCounterOnCreatureThisTurn
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Takeuchi Moto"
        flavorText = "\"Listen to me very carefully, for I shall tell you the truth about my son, Seymour.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/3/134ef3cd-01ac-4d60-a277-df7ab7b8f88c.jpg?1783906367"
        ruling("2025-06-06", "Lord Jyscal Guado's last ability checks at the moment it would trigger to see if you put a counter on a creature this turn. If you didn't, the ability won't trigger at all. Once your end step begins, it's too late to put a counter on a creature in order to cause this ability to trigger.")
    }
}
