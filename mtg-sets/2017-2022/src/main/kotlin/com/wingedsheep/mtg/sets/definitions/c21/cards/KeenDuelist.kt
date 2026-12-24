package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KeenDuelist = card("Keen Duelist") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, you and target opponent each reveal the top card of your " +
        "library. You each lose life equal to the mana value of the card revealed by the other player. You " +
        "each put the card you revealed into your hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val yours = gather(CardSource.TopOfLibrary(1))
            val theirs = gather(CardSource.TopOfLibrary(1, t.asPlayer))
            reveal(yours)
            reveal(theirs)
            run(Effects.LoseLife(DynamicAmounts.manaValueOf(theirs), EffectTarget.Controller))
            run(Effects.LoseLife(DynamicAmounts.manaValueOf(yours), t))
            toHand(yours)
            toHand(theirs, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Lindsey Look"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04f9eb05-7c1d-49f5-a9dc-c44e1a1add89.jpg?1783927597"
    }
}
