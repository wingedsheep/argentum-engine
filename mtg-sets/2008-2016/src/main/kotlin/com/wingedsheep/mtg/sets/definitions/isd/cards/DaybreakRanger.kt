package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Daybreak Ranger // Nightfall Predator
 * {2}{G}
 * Creature — Human Archer Ranger Werewolf (Oracle errata added Ranger)
 * 2/2
 * {T}: This creature deals 2 damage to target creature with flying.
 * At the beginning of each upkeep, if no spells were cast last turn, transform this creature.
 *
 * Nightfall Predator — 4/4 green Werewolf
 * {R}, {T}: This creature fights target creature.
 * At the beginning of each upkeep, if a player cast two or more spells last turn, transform this creature.
 */
private val DaybreakRangerFront = card("Daybreak Ranger") {
    manaCost = "{2}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Human Archer Ranger Werewolf"
    power = 2
    toughness = 2
    oracleText = "{T}: This creature deals 2 damage to target creature with flying.\n" +
        "At the beginning of each upkeep, if no spells were cast last turn, transform this creature."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(2, t)
    }
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.spellsCastLastTurn(), ComparisonOperator.EQ, 0
        )
        effect = Effects.Transform(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25b54a1d-e201-453b-9173-b04e06ee6fb7.jpg?1783940927"
    }
}

private val NightfallPredator = card("Nightfall Predator") {
    manaCost = ""
    colorIdentity = "RG"
    colorIndicator = "G"
    typeLine = "Creature — Werewolf"
    power = 4
    toughness = 4
    oracleText = "{R}, {T}: This creature fights target creature. (Each deals damage equal to its power to the other.)\n" +
        "At the beginning of each upkeep, if a player cast two or more spells last turn, transform this creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.Fight(EffectTarget.Self, t)
    }
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.mostSpellsCastLastTurnByAPlayer(), ComparisonOperator.GTE, 2
        )
        effect = Effects.Transform(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/back/2/5/25b54a1d-e201-453b-9173-b04e06ee6fb7.jpg?1783940927"
    }
}

val DaybreakRanger: CardDefinition = CardDefinition.doubleFacedCreature(DaybreakRangerFront, NightfallPredator)
