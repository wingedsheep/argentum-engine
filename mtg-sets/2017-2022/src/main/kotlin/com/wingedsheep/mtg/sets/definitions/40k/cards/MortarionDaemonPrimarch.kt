package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MortarionDaemonPrimarch = card("Mortarion, Daemon Primarch") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Demon Primarch"
    power = 5
    toughness = 6
    oracleText = "Flying\n" +
        "Primarch of the Death Guard — At the beginning of your end step, you may pay {X}. If you do, " +
        "create X 2/2 black Astartes Warrior creature tokens with menace. X can't be greater than the " +
        "amount of life you lost this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ChooseNumberThen(
            maxValue = DynamicAmounts.lifeLostThisTurn(),
            prompt = "How much mana would you like to pay?",
            then = Effects.MayPay(
                Effects.PayDynamicMana(DynamicAmounts.xValue()),
                Effects.CreateToken(
                    count = DynamicAmounts.xValue(), power = 2, toughness = 2,
                    colors = setOf(Color.BLACK), creatureTypes = setOf("Astartes", "Warrior"),
                    keywords = setOf(Keyword.MENACE),
                    imageUri = "https://cards.scryfall.io/normal/front/9/3/93bc9e79-88c8-436b-94f7-17b349baf306.jpg?1783920662"
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b6b1bcf-10a4-4643-9db0-b2a4fee340a2.jpg?1783920921"
        ruling("2022-10-07", "If a spell or ability sets a player's life total to a specified amount, that player gains or loses the appropriate amount of life. For example, if your life total is 20 and an effect sets your life total to 15, you lost 5 life.")
        ruling("2022-10-07", "Mortarion, Demon Primarch's ability looks only at the amount of life you've lost this turn, regardless of any life you may have gained. For example, if you lost 3 life due to combat damage, but gained 2 life later in the turn, X may be up to 3 for this ability.")
    }
}
