package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DisorientingChoice = card("Disorienting Choice") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "For each opponent, choose up to one target artifact or enchantment that player controls. For each " +
        "permanent chosen this way, its controller may exile it. Then if one or more of the chosen " +
        "permanents are still on the battlefield, you search your library for up to that many land cards, " +
        "put them onto the battlefield tapped, then shuffle."

    spell {
        targets(
            TargetFilter(GameObjectFilter.ArtifactOrEnchantment.opponentControls()),
            optional = true, dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true
        )
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            exile(forEachInCollectionAccumulating(chosen) {
                runCollecting({ store ->
                    Effects.May(
                        store,
                        decisionMaker = EffectTarget.PlayerRef(Player.ControllerOfIterationEntity),
                        prompt = "Exile this permanent to prevent a land search?"
                    )
                }) { storeEntity() }
            })
            val remaining = filter(chosen, GameObjectFilter.Any.onBattlefield())
            run(Effects.If(whenMatches(remaining), Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Land, count = remaining.count,
                destination = SearchDestination.BATTLEFIELD, entersTapped = true
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Mirko Failoni"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a756a35d-a630-41a2-8b3d-6f1bafd7409a.jpg?1783909656"
        ruling("2024-09-20", "When Disorienting Choice resolves, the next opponent in turn order that controls a permanent chosen with Disorienting Choice decides whether or not to exile that permanent. Then each other opponent in turn order does the same. Then all appropriate permanents are exiled simultaneously. Opponents will know what choices opponents earlier in the turn order made.")
    }
}
