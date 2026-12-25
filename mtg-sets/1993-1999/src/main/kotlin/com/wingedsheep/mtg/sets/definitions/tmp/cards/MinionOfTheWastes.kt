package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val MinionOfTheWastes = card("Minion of the Wastes") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Minion"
    oracleText = "Trample\n" +
        "As this creature enters, pay any amount of life.\n" +
        "Minion of the Wastes's power and toughness are each equal to the life paid as it entered."

    keywords(Keyword.TRAMPLE)

    dynamicStats(DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.ValueChosenAsEntered))

    replacementEffect(
        OnEnterRun(Effects.PayAnyAmountOfLifeAsEnters(maxAmount = DynamicAmounts.lifeTotal(Player.You)))
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9f120fc-c681-47b6-827e-1cc7ead47a0f.jpg?1783946637"
        ruling("2011-01-25", "The life is paid as Minion of the Wastes enters. If Minion of the Wastes is countered, you don't get the opportunity to pay any life.")
    }
}
