package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.SpikeTiller
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Spike Tiller (TSP #218) — enters with three +1/+1 counters; {2} and a counter either puts a
 * +1/+1 counter on target creature, or permanently animates target land as a 2/2 and puts one on it.
 */
class SpikeTillerScenarioTest : ScenarioTestBase() {

    private val growAbility = SpikeTiller.activatedAbilities[0].id
    private val animateAbility = SpikeTiller.activatedAbilities[1].id

    init {
        fun board() = scenario().withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Spike Tiller")
            .withCardInLibrary(1, "Swamp")
            .withCardInLibrary(2, "Swamp")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.plusOnes(id: EntityId) =
            state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

        fun TestGame.statsOf(id: EntityId) =
            state.projectedState.getPower(id) to state.projectedState.getToughness(id)

        /** Seeds the counters a directly placed Tiller lacks, plus floating mana so no land gets tapped. */
        fun TestGame.prepare(counters: Int, mana: Int = 2): TestGame {
            state = state
                .updateEntity(findPermanent("Spike Tiller")!!) {
                    it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to counters)))
                }
                .updateEntity(player1Id) { it.with(ManaPoolComponent(colorless = mana)) }
            return this
        }

        fun TestGame.activate(ability: AbilityId, target: EntityId): ExecutionResult = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Spike Tiller")!!,
                abilityId = ability,
                targets = listOf(entityIdToChosenTarget(state, target)),
            )
        )

        test("enters with three +1/+1 counters") {
            val game = scenario().withPlayers("Player1", "Player2")
                .withCardInHand(1, "Spike Tiller")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Spike Tiller").error shouldBe null
            game.resolveStack()

            val tiller = game.findPermanent("Spike Tiller")!!
            game.plusOnes(tiller) shouldBe 3
            game.statsOf(tiller) shouldBe (3 to 3)
        }

        test("the first ability moves a counter's worth of growth to target creature") {
            val game = board().withCardOnBattlefield(1, "Grizzly Bears").build().prepare(counters = 3)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.activate(growAbility, bears).error shouldBe null
            game.resolveStack()

            game.statsOf(bears) shouldBe (3 to 3)
            game.statsOf(game.findPermanent("Spike Tiller")!!) shouldBe (2 to 2)
        }

        test("the animated land is a colorless 3/3 that keeps its land types, and stays a creature") {
            val game = board().withCardOnBattlefield(1, "Forest").build().prepare(counters = 3)
            val forest = game.findPermanent("Forest")!!

            game.activate(animateAbility, forest).error shouldBe null
            game.resolveStack()

            fun check() {
                val projected = game.state.projectedState
                projected.isCreature(forest) shouldBe true
                projected.hasType(forest, "LAND") shouldBe true
                projected.hasSubtype(forest, "Forest") shouldBe true
                projected.getColors(forest) shouldBe emptySet<String>()
                game.plusOnes(forest) shouldBe 1
                game.statsOf(forest) shouldBe (3 to 3)
            }
            check()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            withClue("no duration: still a creature on the next turn") { check() }
        }

        test("spending the last counter kills the Tiller but the land is still animated for good") {
            val game = board().withCardOnBattlefield(1, "Forest").build().prepare(counters = 1)
            val forest = game.findPermanent("Forest")!!

            game.activate(animateAbility, forest).error shouldBe null
            withClue("a 0/0 Tiller dies before the ability resolves") {
                game.isInGraveyard(1, "Spike Tiller") shouldBe true
            }
            game.state.stack.size shouldBe 1

            game.resolveStack()
            game.statsOf(forest) shouldBe (3 to 3)

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.isCreature(forest) shouldBe true
            game.statsOf(forest) shouldBe (3 to 3)
        }

        test("animating the same land again adds a second counter to the 2/2 base") {
            val game = board().withCardOnBattlefield(1, "Forest").build().prepare(counters = 3, mana = 4)
            val forest = game.findPermanent("Forest")!!

            repeat(2) {
                game.activate(animateAbility, forest).error shouldBe null
                game.resolveStack()
            }

            game.statsOf(forest) shouldBe (4 to 4)
        }

        test("an opponent's land can be animated") {
            val game = board().withCardOnBattlefield(2, "Island").build().prepare(counters = 2)
            val island = game.findPermanent("Island")!!

            game.activate(animateAbility, island).error shouldBe null
            game.resolveStack()

            game.statsOf(island) shouldBe (3 to 3)
        }

        test("only a land controlled since the turn began can attack") {
            val game = board()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Island", summoningSickness = true)
                .build().prepare(counters = 3, mana = 4)

            listOf("Forest", "Island").forEach { land ->
                game.activate(animateAbility, game.findPermanent(land)!!).error shouldBe null
                game.resolveStack()
            }
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)

            withClue("the Island came under its controller's control this turn") {
                game.declareAttackers(mapOf("Island" to 2)).error shouldNotBe null
            }
            game.declareAttackers(mapOf("Forest" to 2)).error shouldBe null
        }

        test("neither ability can be activated without a +1/+1 counter to remove") {
            val game = board()
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(1, "Glorious Anthem")
                .build().prepare(counters = 0)

            game.activate(animateAbility, game.findPermanent("Forest")!!).error shouldNotBe null
            game.activate(growAbility, game.findPermanent("Spike Tiller")!!).error shouldNotBe null
        }
    }
}
