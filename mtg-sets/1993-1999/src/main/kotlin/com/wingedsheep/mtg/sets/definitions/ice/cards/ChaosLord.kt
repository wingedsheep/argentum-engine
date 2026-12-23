package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanAttackAsThoughHasty
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaosLord = card("Chaos Lord") {
    manaCost = "{4}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human"
    power = 7
    toughness = 7
    oracleText = "First strike\n" +
        "At the beginning of your upkeep, target opponent gains control of this creature if the number of " +
        "permanents is even.\n" +
        "This creature can attack as though it had haste unless it entered this turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val opponent = target(Targets.Opponent)
        effect = Effects.If(
            Conditions.AmountIsEven(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent).count()),
            Effects.GiveControl(EffectTarget.Self, opponent)
        )
    }

    staticAbility {
        ability = CanAttackAsThoughHasty()
        condition = Conditions.Not(Conditions.SourceEnteredThisTurn)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "178"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee245922-b380-4b2e-a43f-ab1ba8078943.jpg?1783947491"
        ruling("2004-10-04", "This creature's changing of controllers is a new effect each upkeep so it will take precedence over any other control effects. This means that using another control-changing effect won't guarantee that you keep it.")
    }
}
