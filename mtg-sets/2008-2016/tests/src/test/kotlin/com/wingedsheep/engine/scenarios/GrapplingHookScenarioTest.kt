package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Grappling Hook — "Equipped creature has double strike. Whenever equipped creature attacks, you
 * may have target creature block it this turn if able. Equip {4}."
 *
 * The attack trigger lives on the Equipment, so the creature that must be blocked is the
 * triggering attacker, not the trigger's source; the "may" is answered on resolution.
 */
class GrapplingHookScenarioTest : ScenarioTestBase() {

    private val equipAbilityId by lazy {
        cardRegistry.requireCard("Grappling Hook").activatedAbilities[0].id
    }

    /** Player 1 equips the Hook to Grizzly Bears and attacks with the Bears and Savannah Lions. */
    private fun attackWithHookedBears(): TestGame {
        val game = scenario()
            .withPlayers()
            .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
            .withCardOnBattlefield(1, "Savannah Lions", summoningSickness = false)
            .withCardOnBattlefield(1, "Grappling Hook")
            .withLandsOnBattlefield(1, "Plains", 4)
            .withCardOnBattlefield(2, "Hill Giant")
            .withCardOnBattlefield(2, "Gray Ogre")
            .withCardInLibrary(1, "Plains")
            .withCardInLibrary(2, "Plains")
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        val bears = game.findPermanent("Grizzly Bears")!!
        val hook = game.findPermanent("Grappling Hook")!!
        game.execute(
            ActivateAbility(game.player1Id, hook, equipAbilityId, listOf(ChosenTarget.Permanent(bears)))
        ).error shouldBe null
        game.resolveStack()
        game.state.projectedState.hasKeyword(bears, Keyword.DOUBLE_STRIKE) shouldBe true

        game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        game.declareAttackers(mapOf("Grizzly Bears" to 2, "Savannah Lions" to 2)).error shouldBe null
        game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
        game.resolveStack()
        game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        return game
    }

    init {
        test("choosing yes makes the target block the equipped attacker") {
            val game = attackWithHookedBears()
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            // Not blocking, or blocking the un-hooked Lions, violates the requirement.
            game.declareNoBlockers().outcome shouldNotBe Outcome.Done
            game.declareBlockers(mapOf("Hill Giant" to listOf("Savannah Lions"))).outcome shouldNotBe Outcome.Done
            // Blocking the Bears satisfies it; the untargeted Ogre stays free.
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
        }

        test("choosing no leaves the target free to stay home") {
            val game = attackWithHookedBears()
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

            game.declareNoBlockers().error shouldBe null
        }
    }
}
