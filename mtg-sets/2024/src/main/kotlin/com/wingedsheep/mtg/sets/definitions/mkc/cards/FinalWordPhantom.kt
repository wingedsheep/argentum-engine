package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val FinalWordPhantom = card("Final-Word Phantom") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit Detective"
    power = 1
    toughness = 4
    oracleText = "Flash\n" +
        "Flying\n" +
        "During each opponent's end step, you may cast spells as though they had flash."

    keywords(Keyword.FLASH, Keyword.FLYING)

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any, controllerOnly = true)
        condition = Conditions.All(Conditions.IsOpponentsTurn, Conditions.IsInStep(Step.END, yoursOnly = false))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Anthony Devine"
        flavorText = "\"Just one more thing . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a51d392-58dc-483e-81f7-2d51e64e54ff.jpg?1783913049"
        ruling("2024-02-02", "Final-Word Phantom’s last ability applies only to casting spells. It does not, for example, change when you may activate abilities that can be activated “only as a sorcery.”")
    }
}
