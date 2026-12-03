package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Omen Machine {6} — Artifact (NPH #148).
 * "Players can't draw cards.
 *  At the beginning of each player's draw step, that player exiles the top card of their library.
 *  If it's a land card, the player puts it onto the battlefield. Otherwise, the player casts it
 *  without paying its mana cost if able."
 *
 * Pins: the turn-based draw is prevented; the trigger acts for the *draw-step player*, not Omen
 * Machine's controller (their library, their battlefield, their cast and target choice); the cast is
 * mandatory (no yes/no) and ignores sorcery-speed timing; a split card is cast as the half the player
 * chooses among the halves that can be cast; and a spell with no legal target stays in exile (ruling).
 */
class OmenMachineScenarioTest : FunSpec({

    /** Player 1 controls Omen Machine; returns the driver and the opponent, whose draw step is next. */
    fun setup(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(d.player1, "Omen Machine")
        return d to d.player2
    }

    fun GameTestDriver.toOpponentsDrawStep(opponent: EntityId) {
        passPriorityUntil(Step.DRAW, opponent)
        currentStep shouldBe Step.DRAW
        withClue("Omen Machine's trigger is waiting on the stack") { stackSize shouldBe 1 }
    }

    test("the draw is prevented and a creature on top is cast for free by the draw-step player") {
        val (d, opponent) = setup()
        d.putCardOnTopOfLibrary(opponent, "Centaur Courser")
        val handBefore = d.getHandSize(opponent)

        d.toOpponentsDrawStep(opponent)
        withClue("players can't draw: the turn-based draw did nothing") {
            d.getHandSize(opponent) shouldBe handBefore
        }

        d.bothPass() // resolve the trigger: exile Courser, then cast it (no may prompt)
        withClue("the cast is not optional") { (d.state.pendingDecision is YesNoDecision) shouldBe false }
        withClue("the creature spell is on the stack during the draw step") { d.stackSize shouldBe 1 }

        d.bothPass() // resolve Courser
        val courser = d.findPermanent(opponent, "Centaur Courser")
        withClue("the draw-step player cast it, so they control it") { courser shouldNotBe null }
        d.findPermanent(d.player1, "Centaur Courser") shouldBe null
        d.getExileCardNames(opponent) shouldNotContain "Centaur Courser"
    }

    test("a land on top is put onto the battlefield under the draw-step player's control") {
        val (d, opponent) = setup()
        d.putCardOnTopOfLibrary(opponent, "Forest")

        d.toOpponentsDrawStep(opponent)
        d.bothPass()

        d.findPermanent(opponent, "Forest") shouldNotBe null
        d.getExileCardNames(opponent) shouldNotContain "Forest"
        d.stackSize shouldBe 0
    }

    test("the draw-step player chooses the free spell's targets") {
        val (d, opponent) = setup()
        d.putCardOnTopOfLibrary(opponent, "Lightning Bolt")

        d.toOpponentsDrawStep(opponent)
        d.bothPass()

        val decision = d.state.pendingDecision
        decision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.playerId shouldBe opponent
        d.submitTargetSelection(opponent, listOf(d.player1)).error shouldBe null
        d.bothPass()

        d.getLifeTotal(d.player1) shouldBe 17
    }

    test("a spell with no legal target can't be cast and stays in exile") {
        val (d, opponent) = setup()
        // No creature is on the battlefield, so Giant Growth has nothing to target.
        d.putCardOnTopOfLibrary(opponent, "Giant Growth")

        d.toOpponentsDrawStep(opponent)
        d.bothPass()

        d.stackSize shouldBe 0
        d.state.pendingDecision shouldBe null
        d.getExileCardNames(opponent) shouldContain "Giant Growth"
    }

    test("a split card is cast as the half the draw-step player chooses, among those that can be cast") {
        val (d, opponent) = setup()
        d.putCardOnTopOfLibrary(opponent, "Wear // Tear")
        d.putPermanentOnBattlefield(d.player1, "Glorious Anthem")

        d.toOpponentsDrawStep(opponent)
        d.bothPass()

        // Wear can destroy Omen Machine and Tear Glorious Anthem: the player picks the spell.
        val face = d.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        face.playerId shouldBe opponent
        face.options shouldBe listOf("Wear", "Tear")
        d.submitDecision(opponent, OptionChosenResponse(face.id, face.options.indexOf("Tear"))).error shouldBe null
        d.submitTargetSelection(opponent, listOf(d.findPermanent(d.player1, "Glorious Anthem")!!)).error shouldBe null
        d.bothPass()

        d.findPermanent(d.player1, "Glorious Anthem") shouldBe null
        d.findPermanent(d.player1, "Omen Machine") shouldNotBe null
    }

    test("if able: a half with no legal target isn't offered, so the other is cast without a question") {
        val (d, opponent) = setup()
        d.putCardOnTopOfLibrary(opponent, "Wear // Tear")

        d.toOpponentsDrawStep(opponent)
        d.bothPass()

        // No enchantment is on the battlefield, so only Wear (destroy target artifact) can be cast.
        withClue("no face question") { (d.state.pendingDecision is ChooseOptionDecision) shouldBe false }
        d.submitTargetSelection(opponent, listOf(d.findPermanent(d.player1, "Omen Machine")!!)).error shouldBe null
        d.bothPass()
        d.findPermanent(d.player1, "Omen Machine") shouldBe null
    }
})
