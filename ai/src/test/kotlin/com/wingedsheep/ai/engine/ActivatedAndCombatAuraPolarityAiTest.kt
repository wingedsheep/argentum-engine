package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class ActivatedAndCombatAuraPolarityAiTest : ScenarioTestBase() {
    init {
        test("the land's controller gets the creature with or without a granted ability") {
            for (name in listOf(
                "Genju of the Fields", "Genju of the Falls", "Genju of the Fens",
                "Genju of the Spires", "Genju of the Cedars", "Genju of the Realm",
            )) {
                withClue(name) {
                    TargetPolarityAnalyzer.forSpell(cardRegistry.getCard(name)!!) shouldBe listOf(TargetPolarity.BENEFICIAL)
                }
            }
        }

        for ((name, land) in listOf(
            "Genju of the Falls" to "Island",
            "Ward of Piety" to "Plains",
            "Kumano's Blessing" to "Mountain",
            "Mark of Sakiko" to "Forest",
        )) test("$name goes on our side when both players have eligible hosts") {
            TargetPolarityAnalyzer.forSpell(cardRegistry.getCard(name)!!) shouldBe listOf(TargetPolarity.BENEFICIAL)
            val game = scenario()
                .withPlayers()
                .withTurnNumber(4)
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, land, 4)
                .withLandsOnBattlefield(2, land, 4)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, name)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Forest")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)

            val auraId = game.state.getZone(game.player1Id, Zone.HAND)
                .single { game.state.getEntity(it)?.get<CardComponent>()?.name == name }
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? CastSpell)?.cardId == auraId }
            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as CastSpell
            val host = (filled.targets.single() as ChosenTarget.Permanent).entityId
            game.state.projectedState.getController(host) shouldBe game.player1Id
        }
    }
}
