package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SecondChance = card("Second Chance") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you have 5 or less life, sacrifice this enchantment and take " +
        "an extra turn after this one."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.LifeAtMost(5)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.TakeExtraTurn()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Mark Tedin"
        flavorText = "The greatest gift is the opportunity to right one's wrongs."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62d1a0da-40b9-4e79-bace-b93f98ae4695.jpg?1783946245"
        ruling("2022-12-08", "If multiple \"extra turn\" effects resolve in the same turn, take them in the reverse of the order that the effects resolved. In other words, the most recently created extra turn is taken first.")
        ruling("2010-06-15", "On resolution of the trigger you have to sacrifice this card if you have 5 life or less. If you can't (because it is not on the battlefield, for example), then you still take an extra turn after this one.")
        ruling("2004-10-04", "It is not optional.")
        ruling("2004-10-04", "The ability will only trigger if you have 5 or less life at the beginning of upkeep. This is checked again at the start of resolution and nothing happens if you do not still have 5 or less life.")
    }
}
