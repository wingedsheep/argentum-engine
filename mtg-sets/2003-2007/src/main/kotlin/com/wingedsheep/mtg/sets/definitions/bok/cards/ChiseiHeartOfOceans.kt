package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion

val ChiseiHeartOfOceans = card("Chisei, Heart of Oceans") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, sacrifice Chisei unless you remove a counter from a permanent you control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        description = "At the beginning of your upkeep, sacrifice Chisei unless you remove a counter from a permanent you control."
        effect = Effects.IfYouDo(
            action = Effects.Pipeline {
                val permanents = gather(GameObjectFilter.Permanent.youControl().withAnyCounter())
                val chosen = chooseUpTo(
                    1, from = permanents, useTargetingUI = true,
                    prompt = "Choose a permanent to remove a counter from, or sacrifice Chisei"
                )
                run(Effects.RemoveCounterOfAnyKind(chosen.asTarget))
            },
            then = Effects.Nothing,
            otherwise = SacrificeSelfEffect,
            successCriterion = SuccessCriterion.CountersRemoved
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c359b1a-d441-4763-96c7-e5c010eae53f.jpg?1783944209"
    }
}
