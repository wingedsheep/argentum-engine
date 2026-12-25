package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val ElendaAndAzor = card("Elenda and Azor") {
    manaCost = "{3}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Vampire Knight Sphinx"
    power = 6
    toughness = 6
    oracleText = "Flying, ward {2}\n" +
        "Whenever Elenda and Azor attacks, you may pay {X}{W}{U}{B}. If you do, draw X cards.\n" +
        "At the beginning of each end step, you may pay 4 life. If you do, create a number of 1/1 black " +
        "Vampire Knight creature tokens with lifelink equal to the number of cards you've drawn this turn."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.MayPayX(Effects.DrawCards(DynamicAmounts.xValue()), additionalManaCost = ManaCost.parse("{W}{U}{B}"))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.MayPay(Effects.PayLife(4), Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.cardsDrawnThisTurn(),
            creatureTypes = setOf("Vampire", "Knight"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.LIFELINK),
            imageUri = "https://cards.scryfall.io/normal/front/b/7/b764da8e-8052-4910-b1d0-f6def8078bec.jpg?1783916649"
        ))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Randy Vargas"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35db4bfe-78e1-46b1-a70b-728ceede94b2.jpg?1783917293"
        ruling("2023-04-14", "You choose the value of X as the first triggered ability resolves.")
        ruling("2023-04-14", "As the last ability resolves, you choose whether to pay 4 life. You can’t pay it more than once to create additional Vampire Knight tokens.")
    }
}
