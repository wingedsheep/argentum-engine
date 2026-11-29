package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val VillageIronsmithFront = card("Village Ironsmith") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Werewolf"
    power = 1
    toughness = 1
    oracleText = "First strike\nAt the beginning of each upkeep, if no spells were cast last turn, transform this creature."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastLastTurn(), ComparisonOperator.EQ, 0
        )
        effect = Effects.Transform(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "168"
        artist = "Christopher Moeller"
        flavorText = "Each night, he abandons the trappings of civilization."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd5435d0-789f-4c42-8efc-165c072404a2.jpg?1783940932"
    }
}

private val Ironfang = card("Ironfang") {
    manaCost = ""
    colorIdentity = "R"
    colorIndicator = "R"
    typeLine = "Creature — Werewolf"
    power = 3
    toughness = 1
    oracleText = "First strike\nAt the beginning of each upkeep, if a player cast two or more spells last turn, transform this creature."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.mostSpellsCastLastTurnByAPlayer(), ComparisonOperator.GTE, 2
        )
        effect = Effects.Transform(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "168"
        artist = "Christopher Moeller"
        flavorText = "Each morning, he repairs the front door."
        imageUri = "https://cards.scryfall.io/normal/back/c/d/cd5435d0-789f-4c42-8efc-165c072404a2.jpg?1783940932"
    }
}

val VillageIronsmith: CardDefinition = CardDefinition.doubleFacedCreature(VillageIronsmithFront, Ironfang)
