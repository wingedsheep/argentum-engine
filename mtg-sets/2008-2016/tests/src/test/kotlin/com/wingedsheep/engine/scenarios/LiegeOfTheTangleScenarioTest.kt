package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Liege of the Tangle (SOM #123) — {6}{G}{G} 8/8 Elemental with trample.
 *
 * "Whenever this creature deals combat damage to a player, you may choose any number of target
 * lands you control and put an awakening counter on each of them. Each of those lands is an 8/8
 * green Elemental creature for as long as it has an awakening counter on it. They're still lands."
 *
 * What the snapshot can't see is the duration: the animation is keyed to the counter
 * (`Duration.WhileAffectedHasCounter(AWAKENING)`), not to the Liege. So it must survive the Liege
 * leaving (ruling), end when the counter comes off, and never reach a land that merely acquires an
 * awakening counter later (ruling: a moved counter doesn't animate the recipient).
 */
class LiegeOfTheTangleScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Liege of the Tangle", summoningSickness = false)
        .withLandsOnBattlefield(1, "Forest", 3)
        .withLandsOnBattlefield(1, "Swamp", 2)
        .withCardInHand(1, "Doom Blade")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        .build()

    /** Attack with the Liege, choose [chosen] for its combat-damage trigger, and resolve it. */
    private fun TestGame.connect(chosen: List<EntityId>) {
        declareAttackers(mapOf("Liege of the Tangle" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
        var guard = 0
        while (guard++ < 40) {
            when (getPendingDecision()) {
                is ChooseTargetsDecision -> if (chosen.isEmpty()) skipTargets() else selectTargets(chosen)
                null -> if (state.stack.isNotEmpty()) resolveStack() else return
                else -> submitDefaultCombatDamage()
            }
        }
    }

    private fun TestGame.awakeningCounters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.AWAKENING) ?: 0

    private fun TestGame.isAwakened(id: EntityId): Boolean {
        val p = state.projectedState
        return p.isCreature(id) && p.getPower(id) == 8 && p.getToughness(id) == 8 &&
            p.getColors(id) == setOf("GREEN") && p.hasSubtype(id, "Elemental")
    }

    init {
        test("each chosen land gets an awakening counter and becomes an 8/8 green Elemental land creature") {
            val game = board()
            val (first, second, third) = game.findAllPermanents("Forest")

            game.connect(listOf(first, second))

            game.getLifeTotal(2) shouldBe 20 - 8
            listOf(first, second).forEach { land ->
                withClue("chosen land carries one awakening counter") { game.awakeningCounters(land) shouldBe 1 }
                withClue("chosen land is an 8/8 green Elemental creature") { game.isAwakened(land) shouldBe true }
                withClue("\"They're still lands\" — land type and Forest subtype kept") {
                    game.state.projectedState.hasType(land, "LAND") shouldBe true
                    game.state.projectedState.hasSubtype(land, "Forest") shouldBe true
                }
            }
            withClue("an unchosen land is untouched") {
                game.awakeningCounters(third) shouldBe 0
                game.state.projectedState.isCreature(third) shouldBe false
            }
        }

        test("choosing no lands is the \"may\" decline") {
            val game = board()

            game.connect(emptyList())

            game.getLifeTotal(2) shouldBe 20 - 8
            game.findAllPermanents("Forest").forEach { land ->
                game.awakeningCounters(land) shouldBe 0
                game.state.projectedState.isCreature(land) shouldBe false
            }
        }

        test("the animation outlives the Liege") {
            val game = board()
            val forest = game.findAllPermanents("Forest").first()
            game.connect(listOf(forest))
            val liege = game.findPermanent("Liege of the Tangle")!!

            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.castSpell(1, "Doom Blade", liege).error shouldBe null
            game.resolveStack()

            game.findPermanent("Liege of the Tangle") shouldBe null
            withClue("depends only on the awakening counter, not on the Liege being on the battlefield") {
                game.isAwakened(forest) shouldBe true
            }
        }

        test("removing the awakening counter ends the animation; a counter arriving elsewhere animates nothing") {
            val game = board()
            val (awakened, bystander) = game.findAllPermanents("Forest")
            game.connect(listOf(awakened))
            game.isAwakened(awakened) shouldBe true

            // "Moving" the counter, done bluntly: take it off the awakened land, put one on another.
            game.state = game.state
                .updateEntity(awakened) { it.with(CountersComponent()) }
                .updateEntity(bystander) {
                    it.with(CountersComponent().withAdded(CounterType.AWAKENING, 1))
                }

            withClue("no awakening counter, no 8/8 — the land is just a Forest again") {
                game.state.projectedState.isCreature(awakened) shouldBe false
                game.state.projectedState.hasSubtype(awakened, "Forest") shouldBe true
            }
            withClue("a land that was never chosen isn't animated by a counter it later gets") {
                game.state.projectedState.isCreature(bystander) shouldBe false
            }
        }
    }
}
