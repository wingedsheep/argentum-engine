package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsRevealedEvent
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MagusOfTheScroll
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Magus of the Scroll (TSP #169): "{3}, {T}: Choose a card name, then reveal a card at random from
 * your hand. If that card has the chosen name, this creature deals 2 damage to any target."
 */
class MagusOfTheScrollScenarioTest : ScenarioTestBase() {

    private val abilityId = MagusOfTheScroll.activatedAbilities.single().id

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Magus of the Scroll")
        .withLandsOnBattlefield(1, "Mountain", 3)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun reveals(results: List<ExecutionResult>) =
        results.flatMap { it.events }.filterIsInstance<CardsRevealedEvent>()

    /** Activates at [target], names [cardName] on resolution, and returns the names revealed. */
    private fun TestGame.useScroll(target: ChosenTarget, cardName: String): List<String> {
        val magus = findPermanent("Magus of the Scroll")!!
        execute(ActivateAbility(player1Id, magus, abilityId, targets = listOf(target))).error shouldBe null
        withClue("the name isn't chosen until the ability resolves") { hasPendingDecision() shouldBe false }

        val beforeNaming = resolveStack()
        val decision = getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        decision.playerId shouldBe player1Id
        withClue("nothing is revealed before the name is chosen") { reveals(beforeNaming) shouldBe emptyList() }

        val named = submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(cardName)))
        named.error shouldBe null
        hasPendingDecision() shouldBe false
        state.stack.isEmpty() shouldBe true
        return reveals(listOf(named)).flatMap { it.cardNames }
    }

    init {
        test("naming the revealed card deals 2 damage to the target player and keeps the card in hand") {
            val game = board().withCardInHand(1, "Hill Giant").build()
            val life = game.getLifeTotal(2)

            game.useScroll(ChosenTarget.Player(game.player2Id), "Hill Giant") shouldBe listOf("Hill Giant")

            game.getLifeTotal(2) shouldBe life - 2
            game.isInHand(1, "Hill Giant") shouldBe true
        }

        test("it can damage a creature") {
            val game = board()
                .withCardInHand(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.useScroll(ChosenTarget.Permanent(bears), "Hill Giant")

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }

        test("a different name still reveals the card but deals no damage") {
            val game = board().withCardInHand(1, "Hill Giant").build()
            val life = game.getLifeTotal(2)

            game.useScroll(ChosenTarget.Player(game.player2Id), "Grizzly Bears") shouldBe listOf("Hill Giant")

            game.getLifeTotal(2) shouldBe life
        }

        test("with an empty hand a name is still chosen, but nothing is revealed and no damage is dealt") {
            val game = board().withCardInHand(2, "Hill Giant").build()
            val life = game.getLifeTotal(2)

            game.useScroll(ChosenTarget.Player(game.player2Id), "Hill Giant") shouldBe emptyList()

            game.getLifeTotal(2) shouldBe life
        }

        test("only one card is revealed, and only that card's name counts") {
            val game = board()
                .withCardInHand(1, "Hill Giant")
                .withCardInHand(1, "Grizzly Bears")
                .build()
            val life = game.getLifeTotal(2)

            val revealed = game.useScroll(ChosenTarget.Player(game.player2Id), "Hill Giant")

            revealed.size shouldBe 1
            game.getLifeTotal(2) shouldBe if (revealed.single() == "Hill Giant") life - 2 else life
        }
    }
}
