package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val PhyrexianProcessor = card("Phyrexian Processor") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, pay any amount of life.\n" +
        "{4}, {T}: Create an X/X black Phyrexian Minion creature token, where X is the life paid as this " +
        "artifact entered."

    replacementEffect(OnEnterRun(Effects.PayAnyAmountOfLifeAsEnters(maxAmount = DynamicAmounts.lifeTotal(Player.You))))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.CreateDynamicToken(
            dynamicPower = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.ValueChosenAsEntered),
            dynamicToughness = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.ValueChosenAsEntered),
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Phyrexian", "Minion")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "306"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6875ce99-badd-44da-8e5d-509600efa1d0.jpg?1783946304"
        ruling("2004-10-04", "You can pay 0 life if you want, but it's not useful most of the time.")
    }
}
