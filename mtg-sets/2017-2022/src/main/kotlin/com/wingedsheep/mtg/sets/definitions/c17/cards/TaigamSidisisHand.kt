package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TurnPart
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SkipStepOrPhase
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TaigamSidisisHand = card("Taigam, Sidisi's Hand") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 4
    oracleText = "Skip your draw step.\n" +
        "At the beginning of your upkeep, look at the top three cards of your library. Put one of them " +
        "into your hand and the rest into your graveyard.\n" +
        "{B}, {T}, Exile X cards from your graveyard: Target creature gets -X/-X until end of turn."

    staticAbility {
        ability = SkipStepOrPhase(TurnPart.DRAW_STEP)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Library.lookAtTopAndKeep(count = 3, keepCount = 1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap, Costs.ExileXFromGraveyard())
        val t = target(TargetFilter.Creature)
        val negX = -DynamicAmounts.xValue()
        effect = Effects.ModifyStats(negX, negX, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bb846f1-9857-418d-abc9-03dfd3c10d32.jpg?1783935934"
        ruling("2017-08-25", "The “legend rule” cares about legendary permanents with the exact same English name. You can control Taigam, Sidisi’s Hand and Taigam, Ojutai Master at the same time.")
    }
}
