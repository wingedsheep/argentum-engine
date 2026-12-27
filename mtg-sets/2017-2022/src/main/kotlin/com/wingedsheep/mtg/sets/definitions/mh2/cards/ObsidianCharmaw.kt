package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ObsidianCharmaw = card("Obsidian Charmaw") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "This spell costs {1} less to cast for each land your opponents control that could produce {C}.\n" +
        "Flying\n" +
        "When this creature enters, destroy target nonbasic land an opponent controls."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(
                DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Land.couldProduceColorlessMana()).count()
            ))
        )
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        val x = target(TargetFilter(GameObjectFilter.Land.nonbasic().opponentControls()))
        effect = Effects.Destroy(x)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Lucas Graciano"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee6d08be-a6fc-44a5-932d-b6a8705534c0.jpg?1783926840"
        ruling("2021-06-18", "Obsidian Charmaw's first ability counts each land your opponents control that would produce {C} if one of that land's abilities resolved. It doesn't matter whether that land's controller could currently activate the ability or not.")
    }
}
