package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Swans of Bryn Argoll (SHM #151) — {2}{W/U}{W/U} 4/3 Flying.
 * "If a source would deal damage to this creature, prevent that damage. The source's controller
 * draws cards equal to the damage prevented this way."
 */
class SwansOfBrynArgollScenarioTest : ScenarioTestBase() {
    init {
        fun base(active: Int = 2) = scenario().withPlayers("P1", "P2")
            .withCardOnBattlefield(1, "Swans of Bryn Argoll")
            .apply { repeat(5) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Mountain") } }
            .withActivePlayer(active).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.swansDamage(): Int =
            state.getEntity(findPermanent("Swans of Bryn Argoll")!!)?.get<DamageComponent>()?.amount ?: 0

        test("an opponent's burn is prevented and that opponent draws that many cards") {
            val game = base().withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Swans of Bryn Argoll")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Swans of Bryn Argoll") shouldBe true
            game.swansDamage() shouldBe 0
            withClue("the Bolt's controller draws 3; the Swans' controller draws nothing") {
                game.handSize(2) shouldBe 3
                game.handSize(1) shouldBe 0
            }
        }

        test("damaging your own Swans draws you the cards") {
            val game = base(active = 1).withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1).build()
            game.castSpell(1, "Lightning Bolt", game.findPermanent("Swans of Bryn Argoll")!!).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 3
            game.handSize(2) shouldBe 0
        }

        test("combat damage from a creature it blocks is prevented and that creature's controller draws") {
            val game = base().withCardOnBattlefield(2, "Hill Giant").build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Swans of Bryn Argoll" to listOf("Hill Giant"))).error shouldBe null
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            game.isOnBattlefield("Swans of Bryn Argoll") shouldBe true
            game.swansDamage() shouldBe 0
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.handSize(2) shouldBe 3
        }

        test("damage that can't be prevented is dealt and draws nothing") {
            val game = base().withCardOnBattlefield(2, "Sunspine Lynx")
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1).build()
            game.castSpell(2, "Lightning Bolt", game.findPermanent("Swans of Bryn Argoll")!!).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Swans of Bryn Argoll") shouldBe true
            game.handSize(2) shouldBe 0
        }
    }
}
