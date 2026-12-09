package com.wingedsheep.engine.mechanics.choice

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * `ChooseColorThenEffect.chooser` — who picks the color. The default is the resolving spell's
 * controller ("of your choice"); `ControllerOfTarget` hands the pick to the targeted permanent's
 * controller ("of its controller's choice"), and `Opponent` to an opponent. Whoever picks, the
 * inner effect still resolves as the spell's, reading the chosen color from context.
 */
class ChooseColorThenChooserTest : ScenarioTestBase() {

    private fun ward(name: String, chooser: Chooser) = card(name) {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.ChooseColorThen(Effects.GrantProtectionFromChosenColor(t), chooser = chooser)
        }
    }

    private val yours = ward("Test Your Ward", Chooser.Controller)
    private val theirs = ward("Test Their Ward", Chooser.ControllerOfTarget)
    private val opponents = ward("Test Opponent Ward", Chooser.Opponent)

    private fun board(spell: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, spell)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Cast [spell] on [creature]; return who was asked for the color after answering [color]. */
    private fun TestGame.castAndChoose(spell: String, creature: String, color: Color): com.wingedsheep.sdk.model.EntityId {
        castSpell(1, spell, findPermanent(creature)!!).error shouldBe null
        resolveStack()
        val decision = getPendingDecision()
        decision.shouldBeInstanceOf<ChooseColorDecision>()
        submitDecision(ColorChosenResponse(decision.id, color)).error shouldBe null
        return decision.playerId
    }

    init {
        cardRegistry.register(listOf(yours, theirs, opponents))

        test("the default chooser is the spell's controller, even for an opponent's creature") {
            val game = board("Test Your Ward")
            game.castAndChoose("Test Your Ward", "Hill Giant", Color.RED) shouldBe game.player1Id
            game.state.projectedState.hasKeyword(game.findPermanent("Hill Giant")!!, "PROTECTION_FROM_RED") shouldBe true
        }

        test("ControllerOfTarget asks the opponent who controls the targeted creature") {
            val game = board("Test Their Ward")
            withClue("the Hill Giant's controller picks the color") {
                game.castAndChoose("Test Their Ward", "Hill Giant", Color.GREEN) shouldBe game.player2Id
            }
            withClue("and the creature gains protection from the color they picked") {
                val projected = game.state.projectedState
                projected.hasKeyword(game.findPermanent("Hill Giant")!!, "PROTECTION_FROM_GREEN") shouldBe true
                projected.hasKeyword(game.findPermanent("Hill Giant")!!, "PROTECTION_FROM_RED") shouldBe false
            }
        }

        test("ControllerOfTarget on your own creature asks you") {
            val game = board("Test Their Ward")
            game.castAndChoose("Test Their Ward", "Grizzly Bears", Color.BLACK) shouldBe game.player1Id
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, "PROTECTION_FROM_BLACK") shouldBe true
        }

        test("Opponent with a sole opponent asks that opponent without an extra prompt") {
            val game = board("Test Opponent Ward")
            game.castAndChoose("Test Opponent Ward", "Grizzly Bears", Color.BLUE) shouldBe game.player2Id
            game.state.projectedState.hasKeyword(game.findPermanent("Grizzly Bears")!!, "PROTECTION_FROM_BLUE") shouldBe true
        }

        test("the protection ends at end of turn") {
            val game = board("Test Their Ward")
            game.castAndChoose("Test Their Ward", "Hill Giant", Color.GREEN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.hasKeyword(game.findPermanent("Hill Giant")!!, "PROTECTION_FROM_GREEN") shouldBe false
        }
    }
}
