package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m10.cards.HiveMind
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hive Mind (M10 #54) — {5}{U} Enchantment.
 *
 * "Whenever a player casts an instant or sorcery spell, each other player copies that spell. Each of
 * those players may choose new targets for their copy."
 *
 * The copy is mandatory (no yes/no prompt), it fires for *any* player's spell — including the Hive
 * Mind's controller's — and each copy belongs to, and is retargeted by, a player other than the caster.
 */
class HiveMindScenarioTest : ScenarioTestBase() {

    init {
        cardRegistry.register(listOf(HiveMind))

        /** Hive Mind on player 1's battlefield; each player holds a Bolt. */
        fun hive(activePlayer: Int): TestGame = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Hive Mind")
            .withCardInHand(1, "Lightning Bolt")
            .withCardInHand(2, "Lightning Bolt")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withLandsOnBattlefield(2, "Mountain", 1)
            .withActivePlayer(activePlayer)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.cast(playerNumber: Int, target: Int) {
            castSpellTargetingPlayer(playerNumber, "Lightning Bolt", target).error shouldBe null
            val pending = getPendingDecision()
            if (pending != null && pending !is ChooseTargetsDecision && pending !is YesNoDecision) {
                submitManaSourcesAutoPay()
            }
            resolveStack()
        }

        test("the opponent's spell is copied by the Hive Mind's controller, who may retarget it") {
            val game = hive(activePlayer = 2)
            game.cast(2, target = 1)

            val retarget = game.getPendingDecision()
            withClue("no may: the copier goes straight to choosing the copy's targets") {
                (retarget is ChooseTargetsDecision) shouldBe true
                retarget!!.playerId shouldBe game.player1Id
            }
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()

            withClue("the copy hit the caster and the original hit the Hive Mind's controller") {
                game.getLifeTotal(2) shouldBe 17
                game.getLifeTotal(1) shouldBe 17
            }
        }

        test("the Hive Mind's controller's own spell is copied by the opponent") {
            val game = hive(activePlayer = 1)
            game.cast(1, target = 2)

            val retarget = game.getPendingDecision()
            withClue("the other player copies it and chooses the copy's targets") {
                (retarget is ChooseTargetsDecision) shouldBe true
                retarget!!.playerId shouldBe game.player2Id
            }
            game.selectTargets(listOf(game.player1Id)).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 17
        }

        test("three players: each other player copies in turn order from the active player, and the copies resolve first") {
            val d = GameTestDriver()
            fun GameTestDriver.topSpellController() =
                state.getEntity(getTopOfStack()!!)?.get<SpellOnStackComponent>()?.casterId
            d.registerCards(TestCards.all + listOf(HiveMind))
            // p[1] is the caster and the active player; p[0] controls Hive Mind.
            val p = d.initMultiplayer(List(3) { Deck.of("Mountain" to 40) }, startingPlayer = 1)
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            d.activePlayer shouldBe p[1]
            d.putPermanentOnBattlefield(p[0], "Hive Mind")

            val bolt = d.putCardInHand(p[1], "Lightning Bolt")
            d.giveMana(p[1], Color.RED, 1)
            d.castSpell(p[1], bolt, targets = listOf(p[0])).error shouldBe null
            var guard = 0
            while (d.pendingDecision == null && d.state.stack.size > 1 && guard++ < 20) {
                d.passPriority(d.state.priorityPlayerId!!)
            }

            // From the active player p[1], skipping the caster: p[2] first, then p[0].
            for (copier in listOf(p[2], p[0])) {
                val retarget = d.pendingDecision
                withClue("the next copy (no may) belongs to ${'$'}copier, who picks its targets") {
                    (retarget is ChooseTargetsDecision) shouldBe true
                    retarget!!.playerId shouldBe copier
                }
                d.submitTargetSelection(copier, listOf(p[1])).error shouldBe null
            }
            d.pendingDecision shouldBe null

            withClue("two copies above the original; the last copier's copy is on top") {
                d.state.stack.size shouldBe 3
                d.topSpellController() shouldBe p[0]
            }

            fun resolveTop() {
                val size = d.state.stack.size
                var g = 0
                while (d.state.stack.size == size && g++ < 10) d.passPriority(d.state.priorityPlayerId!!)
            }

            resolveTop()
            withClue("copies are not cast, so they do not trigger Hive Mind again") {
                d.pendingDecision shouldBe null
                d.getLifeTotal(p[1]) shouldBe 17
                d.topSpellController() shouldBe p[2]
            }
            resolveTop()
            d.getLifeTotal(p[1]) shouldBe 14
            d.topSpellController() shouldBe p[1]
            resolveTop()
            withClue("the original resolves last") {
                d.state.stack.size shouldBe 0
                d.getLifeTotal(p[0]) shouldBe 17
                d.getLifeTotal(p[2]) shouldBe 20
            }
        }
    }
}
