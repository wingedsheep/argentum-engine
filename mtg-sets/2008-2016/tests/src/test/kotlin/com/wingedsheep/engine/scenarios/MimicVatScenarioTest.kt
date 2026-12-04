package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Mimic Vat (SOM #175) — {3} Artifact.
 *
 *   Imprint — Whenever a nontoken creature dies, you may exile that card. If you do, return each
 *   other card exiled with this artifact to its owner's graveyard.
 *   {3}, {T}: Create a token that's a copy of a card exiled with this artifact. It gains haste.
 *   Exile it at the beginning of the next end step.
 *
 * Pins that any player's creature triggers it, that a new imprint sends the old one to its
 * owner's graveyard while declining keeps it, that token deaths don't trigger, and that the
 * activation mints a hasty copy of the imprint that is exiled at the next end step.
 */
class MimicVatScenarioTest : ScenarioTestBase() {

    private val vatAbility get() = cardRegistry.getCard("Mimic Vat")!!.activatedAbilities.single().id

    private fun board() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, "Mimic Vat")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInHand(1, "Lightning Bolt")
        .withCardInHand(1, "Lightning Bolt")
        .withLandsOnBattlefield(1, "Mountain", 5)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.bolt(name: String) {
        val victim = findPermanent(name) ?: error("$name not on the battlefield")
        castSpell(1, "Lightning Bolt", victim).error shouldBe null
        resolveStack()
    }

    private fun TestGame.answerImprint(exile: Boolean) {
        getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
        answerYesNo(exile).error shouldBe null
        resolveStack()
    }

    private fun TestGame.tokens(name: String): List<EntityId> =
        findAllPermanents(name).filter { state.getEntity(it)?.has<TokenComponent>() == true }

    init {
        test("an opponent's creature is imprinted; a later imprint sends it to its owner's graveyard") {
            val game = board().build()

            game.bolt("Hill Giant")
            game.answerImprint(exile = true)
            withClue("the opponent's Giant is exiled, not in their graveyard") {
                game.isInExile(2, "Hill Giant") shouldBe true
                game.isInGraveyard(2, "Hill Giant") shouldBe false
            }

            game.bolt("Grizzly Bears")
            game.answerImprint(exile = true)
            withClue("the Bears replace the Giant, which goes to its owner's graveyard") {
                game.isInExile(1, "Grizzly Bears") shouldBe true
                game.isInExile(2, "Hill Giant") shouldBe false
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }

        test("declining the exile leaves the card in the graveyard and keeps the old imprint") {
            val game = board().build()

            game.bolt("Hill Giant")
            game.answerImprint(exile = true)
            game.bolt("Grizzly Bears")
            game.answerImprint(exile = false)

            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInExile(2, "Hill Giant") shouldBe true
        }

        test("a token creature dying does not trigger it") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Mimic Vat")
                .withCardOnBattlefield(2, "Hill Giant", isToken = true)
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.bolt("Hill Giant")

            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
        }

        test("{3}, {T} mints a hasty token copy of the imprint, exiled at the next end step") {
            val game = board().build()
            val vat = game.findPermanent("Mimic Vat")!!

            game.bolt("Hill Giant")
            game.answerImprint(exile = true)

            game.execute(ActivateAbility(game.player1Id, vat, vatAbility)).error shouldBe null
            game.resolveStack()

            val token = game.tokens("Hill Giant").single()
            withClue("the copy is under the Vat's controller, a 3/3 Giant with haste") {
                game.state.projectedState.getController(token) shouldBe game.player1Id
                game.state.projectedState.getPower(token) shouldBe 3
                game.state.projectedState.getToughness(token) shouldBe 3
                game.state.projectedState.hasKeyword(token, Keyword.HASTE) shouldBe true
            }
            withClue("the imprinted card stays exiled") { game.isInExile(2, "Hill Giant") shouldBe true }

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.tokens("Hill Giant") shouldHaveSize 0
        }

        test("with nothing imprinted the ability can still be activated and creates no token") {
            val game = board().build()
            val vat = game.findPermanent("Mimic Vat")!!

            game.execute(ActivateAbility(game.player1Id, vat, vatAbility)).error shouldBe null
            game.resolveStack()

            game.findAllPermanents("Hill Giant") shouldHaveSize 1
            game.tokens("Hill Giant") shouldHaveSize 0
            game.tokens("Grizzly Bears") shouldHaveSize 0
        }
    }
}
