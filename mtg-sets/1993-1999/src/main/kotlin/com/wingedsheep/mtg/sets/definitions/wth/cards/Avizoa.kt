package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Avizoa = card("Avizoa") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Jellyfish"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{0}: This creature gets +2/+2 until end of turn. You skip your next untap step. Activate only " +
        "once each turn."

    keywords(Keyword.FLYING)
    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self) then Effects.SkipNextStepOrPhase(TurnPart.UNTAP_STEP)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{0}: This creature gets +2/+2 until end of turn. You skip your next untap step. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Paolo Parente"
        flavorText = "\"Maybe we can trap them with bait,\" thought Tahngarth, eyeing Squee."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a993986c-e8f1-41b1-86e6-c72021c53b87.jpg?1783946742"
        ruling("2004-10-04", "You skip the next untap step that you are not skipping for any other reason. In other words, the skips save up until you skip as many as required.")
    }
}
