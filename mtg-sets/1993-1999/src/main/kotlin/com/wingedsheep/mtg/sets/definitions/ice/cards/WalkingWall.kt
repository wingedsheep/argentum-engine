package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WalkingWall = card("Walking Wall") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 6
    oracleText = "Defender\n" +
        "{3}: This creature gets +3/-1 until end of turn and can attack this turn as though it didn't have " +
        "defender. Activate only once each turn."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.ModifyStats(3, -1, EffectTarget.Self) then
            Effects.CanAttackDespiteDefenderThisTurn()
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "346"
        artist = "Anthony S. Waters"
        flavorText = "\"The fortress is not what it seems.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cba1238c-1969-452d-8112-124cbbd49417.jpg?1783947454"
    }
}
