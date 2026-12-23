package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Prevent the next 5 damage … to any number of targets, divided as you choose" (Angel of
 * Salvation): the AI shields its own side, and gives each target what it needs to survive the
 * combat on the board. Left to the board search the trigger was
 * declined, since a shield changes nothing it can see.
 */
class DividedPreventionShieldAiTest : ScenarioTestBase() {

    private fun ai(game: TestGame) = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)

    /**
     * The board the Angel's trigger asks for targets on, flashed in after [attackers] attacked at
     * [life] life and the Bears blocked [blocked].
     */
    private fun angelAfterBlocks(
        attackers: List<String> = listOf("Hill Giant", "Craw Wurm"), blocked: String = "Hill Giant", life: Int = 5,
    ): TestGame {
        val game = attackers.fold(
            scenario().withPlayers()
                .withCardInHand(1, "Angel of Salvation")
                .withLandsOnBattlefield(1, "Plains", 8)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLifeTotal(1, life)
        ) { board, attacker -> board.withCardOnBattlefield(2, attacker) }
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(attackers.associateWith { 1 }).error shouldBe null
        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        game.declareBlockers(mapOf("Grizzly Bears" to listOf(blocked))).error shouldBe null
        game.passPriority() // the active player passes first (CR 509.2)
        game.castSpell(1, "Angel of Salvation").error shouldBe null
        game.resolveStack()
        return game
    }

    private fun aimed(game: TestGame): List<EntityId> {
        val choose = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        return ai(game).respondToDecision(game.state, choose)
            .shouldBeInstanceOf<TargetsResponse>().selectedTargets.getValue(0)
    }

    private fun divide(game: TestGame, targets: List<EntityId>): Map<EntityId, Int> {
        val choose = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
        game.submitDecision(TargetsResponse(choose.id, mapOf(0 to targets))).error shouldBe null
        val divide = game.getPendingDecision().shouldBeInstanceOf<DistributeDecision>()
        return ai(game).respondToDecision(game.state, divide)
            .shouldBeInstanceOf<DistributionResponse>().distribution
    }

    init {
        test("the AI aims the shields at its own side: itself under lethal damage and the creature in combat") {
            val game = angelAfterBlocks()
            aimed(game) shouldContainExactlyInAnyOrder listOf(game.player1Id, game.findPermanent("Grizzly Bears")!!)
        }

        test("trample through the block counts against our life") {
            cardRegistry.register(CardDefinition.creature("Test Trampler", ManaCost.parse("{5}{G}"), setOf(Subtype("Beast")), 6, 6, keywords = setOf(Keyword.TRAMPLE)))
            val game = angelAfterBlocks(listOf("Test Trampler"), blocked = "Test Trampler", life = 3)
            val bears = game.findPermanent("Grizzly Bears")!!
            aimed(game) shouldContainExactlyInAnyOrder listOf(game.player1Id, bears)
            // 4 tramples over against 3 life (needs 2), and the Bears take a lethal 2 (need 1).
            divide(game, listOf(bears, game.player1Id)) shouldBe mapOf(bears to 1, game.player1Id to 4)
        }

        test("double strike counts twice") {
            cardRegistry.register(CardDefinition.creature("Test Double Striker", ManaCost.parse("{3}{W}"), setOf(Subtype("Soldier")), 3, 3, keywords = setOf(Keyword.DOUBLE_STRIKE)))
            val game = angelAfterBlocks(listOf("Hill Giant", "Test Double Striker"), life = 3)
            val bears = game.findPermanent("Grizzly Bears")!!
            // 6 against 3 life needs 4, which leaves the Bears only the 1 they must get.
            divide(game, listOf(bears, game.player1Id)) shouldBe mapOf(bears to 1, game.player1Id to 4)
        }

        test("burn on the stack is answered on the creature it targets, and with nothing to save the shield is ours") {
            val board = {
                scenario().withPlayers()
                    .withCardInHand(1, "Angel of Salvation")
                    .withLandsOnBattlefield(1, "Plains", 8)
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            val bolted = board().withActivePlayer(2).build()
            val giant = bolted.findPermanent("Hill Giant")!!
            bolted.castSpell(2, "Lightning Bolt", giant).error shouldBe null
            bolted.passPriority()
            bolted.castSpell(1, "Angel of Salvation").error shouldBe null
            bolted.passPriority()
            bolted.passPriority()
            aimed(bolted) shouldBe listOf(giant)

            val quiet = board().withActivePlayer(1).build()
            quiet.castSpell(1, "Angel of Salvation").error shouldBe null
            quiet.resolveStack()
            aimed(quiet) shouldBe listOf(quiet.player1Id)
        }

        test("Two-Headed Giant: the shared life total is saved from both heads' damage together") {
            val d = GameTestDriver()
            d.registerCards(TestCards.all)
            val seats = d.initMultiplayer(
                decks = List(4) { Deck.of("Plains" to 40) },
                format = Format.TwoHeadedGiant(),
                teams = listOf(listOf(0, 1), listOf(2, 3)),
            )
            val team = d.state.teamOf(seats[0])
            val (me, mate) = team
            val foe = seats.first { it !in team }
            for (head in team) {
                d.addComponent(d.putCreatureOnBattlefield(foe, "Hill Giant"), AttackingComponent(head))
            }
            // 3 damage at each head against a shared 5: neither is lethal alone, together they need 2.
            d.replaceState(d.state.withLifeTotal(me, 5))
            val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")

            val legal = listOf(mine, me, mate, foe)
            val aimed = PreventionDivision.targets(d.state, legal, me, pool = 2, maxTargets = 5) { 1.0 }
            aimed shouldBe listOf(me)

            val decision = DistributeDecision(
                id = "split", playerId = me, prompt = "", context = DecisionContext(phase = DecisionPhase.CASTING),
                totalAmount = 5, targets = listOf(me, mate), minPerTarget = 1, preventsDamage = true,
            )
            PreventionDivision.shares(d.state, decision, me) { 1.0 } shouldBe mapOf(me to 3, mate to 2)
        }

        test("the AI saves both itself and its blocker, and soaks up its own damage with the rest") {
            val game = angelAfterBlocks()
            val bears = game.findPermanent("Grizzly Bears")!!
            // Craw Wurm's 6 against 5 life needs 2 prevented, Hill Giant's 3 against the Bears needs 2.
            divide(game, listOf(bears, game.player1Id)) shouldBe mapOf(bears to 2, game.player1Id to 3)
        }

        test("an opponent's target gets no more than the 1 it must be given") {
            val game = angelAfterBlocks()
            val wurm = game.findPermanent("Craw Wurm")!!
            divide(game, listOf(wurm, game.player1Id)) shouldBe mapOf(wurm to 1, game.player1Id to 4)
        }
    }
}
