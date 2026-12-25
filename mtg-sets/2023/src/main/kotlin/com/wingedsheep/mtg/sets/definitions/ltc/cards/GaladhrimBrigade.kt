package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GaladhrimBrigade = card("Galadhrim Brigade") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Soldier"
    power = 2
    toughness = 2
    oracleText = "Squad {1}{G} (As an additional cost to cast this spell, you may pay {1}{G} any number of times. " +
        "When this creature enters, create that many tokens that are copies of it.)\n" +
        "Other Elves you control get +1/+1."

    squad("{1}{G}")

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Elf"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "502"
        artist = "Alexander Mokhov"
        flavorText = "\"They have no need to ride to war; war already marches on their own lands.\"\n—Legolas"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1ac1534-ce78-467d-abf4-67a2e11cfac5.jpg?1783914198"
        ruling("2023-11-03", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
        ruling("2023-11-03", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
        ruling("2023-11-03", "If, for some reason, the creature doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
        ruling("2023-11-03", "You may pay the squad cost any number of times. You will get a token that is a copy of that permanent for each time you paid the squad cost. If you paid the squad cost multiple times, the tokens will all enter the battlefield simultaneously.")
    }
}
