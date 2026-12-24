package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreatUncleanOne = card("Great Unclean One") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 4
    toughness = 5
    oracleText = "Reverberating Summons — At the beginning of your end step, each opponent loses 2 life. Then for " +
        "each opponent who has less life than you, create a 1/3 black Demon creature token named " +
        "Plaguebearer of Nurgle."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.Pipeline {
            val opponents = filter(Player.EachOpponent, Conditions.CompareAmounts(
                DynamicAmounts.lifeTotal(Player.You), ComparisonOperator.LT, DynamicAmounts.lifeTotal(Player.ControllerOfSource)
            ))
            run(Effects.CreateToken(
                    power = 1, toughness = 3, count = opponents.count,
                    creatureTypes = setOf("Demon"),
                    colors = setOf(Color.BLACK),
                    name = "Plaguebearer of Nurgle",
                imageUri = "https://cards.scryfall.io/normal/front/9/e/9e458d71-3b76-4088-93f6-b87649615f3c.jpg?1783920660"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/757e79f2-23dc-44de-8531-6eb3e2f015f3.jpg?1783920925"
    }
}
