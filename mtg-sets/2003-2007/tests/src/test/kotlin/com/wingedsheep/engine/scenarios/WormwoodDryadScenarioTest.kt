package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.WormwoodDryad
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Wormwood Dryad (TSP #233) — {G}: forestwalk, {B}: swampwalk, each until end of turn and each
 * dealing 1 damage to its controller.
 */
class WormwoodDryadScenarioTest : ScenarioTestBase() {

    private val forestwalkAbility = WormwoodDryad.activatedAbilities[0].id
    private val swampwalkAbility = WormwoodDryad.activatedAbilities[1].id

    init {
        fun board(defenderLand: String) = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Wormwood Dryad")
            .withCardOnBattlefield(2, "Grizzly Bears")
            .withCardOnBattlefield(2, defenderLand)
            .withCardInHand(1, "Shock")
            .withCardInLibrary(1, "Island")
            .withCardInLibrary(2, "Island")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
            .apply {
                state = state.updateEntity(player1Id) { it.with(ManaPoolComponent(green = 1, black = 1, red = 1)) }
            }

        fun TestGame.activate(ability: AbilityId): ExecutionResult = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Wormwood Dryad")!!,
                abilityId = ability,
            )
        )

        fun TestGame.attackAndBlock(): ExecutionResult {
            passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            declareAttackers(mapOf("Wormwood Dryad" to 2)).error shouldBe null
            passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            return declareBlockers(mapOf("Grizzly Bears" to listOf("Wormwood Dryad")))
        }

        listOf(
            Triple(forestwalkAbility, Keyword.FORESTWALK, "Forest" to "Swamp"),
            Triple(swampwalkAbility, Keyword.SWAMPWALK, "Swamp" to "Forest"),
        ).forEach { (ability, keyword, lands) ->
            val (walkedLand, otherLand) = lands

            test("${keyword.displayName} stops blocks by a defender with a $walkedLand and costs its controller 1 life") {
                val game = board(walkedLand)
                val dryad = game.findPermanent("Wormwood Dryad")!!

                game.activate(ability).error shouldBe null
                val damage = game.resolveStack().flatMap { it.events }.filterIsInstance<DamageDealtEvent>()

                withClue("the Dryad itself is the source of the damage") {
                    damage.map { Triple(it.sourceId, it.targetId, it.amount) } shouldBe
                        listOf(Triple(dryad, game.player1Id, 1))
                }
                game.getLifeTotal(1) shouldBe 19
                game.getLifeTotal(2) shouldBe 20
                game.attackAndBlock().error shouldNotBe null
            }

            test("${keyword.displayName} does not stop blocks by a defender with only a $otherLand") {
                val game = board(otherLand)

                game.activate(ability).error shouldBe null
                game.resolveStack()

                game.attackAndBlock().error shouldBe null
            }
        }

        test("without an activation it can be blocked") {
            board("Forest").attackAndBlock().error shouldBe null
        }

        test("the landwalk wears off at end of turn") {
            val game = board("Forest")
            val dryad = game.findPermanent("Wormwood Dryad")!!

            game.activate(forestwalkAbility).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(dryad, Keyword.FORESTWALK) shouldBe true

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.hasKeyword(dryad, Keyword.FORESTWALK) shouldBe false
        }

        test("the damage is still dealt when the Dryad died in response") {
            val game = board("Forest")
            val dryad = game.findPermanent("Wormwood Dryad")!!

            game.activate(forestwalkAbility).error shouldBe null
            game.castSpell(1, "Shock", dryad).error shouldBe null
            val damage = game.resolveStack().flatMap { it.events }.filterIsInstance<DamageDealtEvent>()

            game.isInGraveyard(1, "Wormwood Dryad") shouldBe true
            game.getLifeTotal(1) shouldBe 19
            damage.filter { it.targetId == game.player1Id }.map { it.sourceId } shouldBe listOf(dryad)
        }
    }
}
