package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DarkMaze = card("Dark Maze") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Wall"
    power = 4
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "{0}: This creature can attack this turn as though it didn't have defender. Exile it at the " +
        "beginning of the next end step."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.CanAttackDespiteDefenderThisTurn(EffectTarget.Self) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Exile(EffectTarget.Self))
        description = "{0}: This creature can attack this turn as though it didn't have defender. " +
            "Exile it at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25a"
        artist = "Rob Alexander"
        flavorText = "\"The path of faith is fortunately fraught with failure.\"\n—Irini Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c20a8ed9-db1e-4ce8-bfb3-92604a577df7.jpg?1783947298"
    }
}
