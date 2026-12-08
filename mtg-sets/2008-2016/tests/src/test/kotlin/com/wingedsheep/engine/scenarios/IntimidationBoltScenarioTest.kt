package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Intimidation Bolt — "Intimidation Bolt deals 3 damage to target creature. Other creatures can't
 * attack this turn."
 *
 * "Other" means other than the target, and it covers the caster's own creatures and any creature
 * that enters later in the turn (2009-05-01 ruling).
 */
class IntimidationBoltScenarioTest : ScenarioTestBase() {

    init {
        test("a surviving target can still attack; every other creature, the caster's included, can't") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Intimidation Bolt")
                .withCardInHand(1, "Raging Goblin")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wurm = game.findPermanent("Craw Wurm")!!
            game.castSpell(1, "Intimidation Bolt", wurm).error shouldBe null
            game.resolveStack()

            withClue("the 6/4 target survives 3 damage") {
                game.findPermanent("Craw Wurm") shouldBe wurm
            }
            val projected = game.state.projectedState
            withClue("only the target is free to attack") {
                projected.cantAttack(wurm) shouldBe false
                projected.cantAttack(game.findPermanent("Grizzly Bears")!!) shouldBe true
                projected.cantAttack(game.findPermanent("Hill Giant")!!) shouldBe true
            }

            game.castSpell(1, "Raging Goblin").error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            withClue("the caster's own other creature can't attack") {
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldNotBe null
            }
            withClue("a hasty creature that entered after the bolt resolved can't attack either") {
                game.declareAttackers(mapOf("Raging Goblin" to 2)).error shouldNotBe null
            }
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
        }

        test("when the bolt kills its target, no creature can attack") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Intimidation Bolt")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Intimidation Bolt", giant).error shouldBe null
            game.resolveStack()

            withClue("the 3/3 target died") {
                game.findPermanent("Hill Giant") shouldBe null
            }
            withClue("no creature on the battlefield can attack") {
                game.state.projectedState.cantAttack(game.findPermanent("Grizzly Bears")!!) shouldBe true
            }
        }
    }
}
