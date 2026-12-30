package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.KeywordAbility

val AbbyMercilessSoldier = card("Abby, Merciless Soldier") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Survivor"
    power = 4
    toughness = 4
    oracleText = "When you cast this spell, create a number of 1/1 black Fungus Zombie creature tokens named Cordyceps Infected equal to the amount of mana spent to cast it.\n" +
        "Abby enters under the control of an opponent of your choice.\n" +
        "Partner—Survivors (You can have two commanders if both have this ability.)"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CreateToken(
            count = DynamicAmounts.manaSpentOnTriggeringSpell(),
            power = 1,
            toughness = 1,
            name = "Cordyceps Infected",
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Fungus", "Zombie")
        )
    }

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT, chosenOpponentControls = true))
    keywordAbility(KeywordAbility.partnerNamed("Survivors"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2202"
        artist = "Wayne Wu"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28e11b59-c677-4235-a377-18921c5131f0.jpg?1783905138"
    }
}
