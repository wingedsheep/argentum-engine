package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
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

val TallymanOfNurgle = card("Tallyman of Nurgle") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Astartes Warrior"
    power = 2
    toughness = 3
    oracleText = "Lifelink\n" +
        "The Seven-fold Chant — At the beginning of your end step, if a creature died this turn, you draw " +
        "a card and you lose 1 life. If seven or more creatures died this turn, instead you draw seven " +
        "cards and you lose 7 life."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.creaturesDiedThisTurn(Player.Each), ComparisonOperator.GTE, 1)
        effect = Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.creaturesDiedThisTurn(Player.Each), ComparisonOperator.GTE, 7),
            Effects.DrawCards(7) then Effects.LoseLife(7, EffectTarget.Controller),
            Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b842bc9-6fbe-479f-85c9-0fcec8c98379.jpg?1783920905"
    }
}
