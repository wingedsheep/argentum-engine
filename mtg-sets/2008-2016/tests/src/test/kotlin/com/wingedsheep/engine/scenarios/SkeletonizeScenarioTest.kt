package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Skeletonize (ALA #114).
 *
 * "Skeletonize deals 3 damage to target creature. When a creature dealt damage this way dies this
 * turn, create a 1/1 black Skeleton creature token with "{B}: Regenerate this token.""
 *
 * The caster gets the Skeleton when the damaged creature dies — straight away, or later in the turn
 * to something else — and gets nothing when the creature survives the turn's damage or when
 * Skeletonize's damage was prevented, even if the creature then dies to another source.
 */
class SkeletonizeScenarioTest : ScenarioTestBase() {

    init {
        test("a creature killed by the damage gives the caster a Skeleton that can regenerate") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Skeletonize")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Skeletonize", game.findPermanent("Grizzly Bears")).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            val skeletons = game.findPermanents("Skeleton Token")
            skeletons shouldHaveSize 1
            game.state.getBattlefield(game.player1Id).contains(skeletons.single()) shouldBe true
        }

        test("a creature that survives the damage and dies later this turn still gives the Skeleton") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Skeletonize")
                .withCardInHand(1, "Lightning Bolt")
                .withCardOnBattlefield(2, "Giant Spider")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Skeletonize", game.findPermanent("Giant Spider")).error shouldBe null
            game.resolveStack()

            // The 2/4 Spider survives 3 damage: no token yet.
            game.findPermanents("Giant Spider") shouldHaveSize 1
            game.findPermanents("Skeleton Token").shouldBeEmpty()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Giant Spider")).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Giant Spider") shouldBe true
            game.findPermanents("Skeleton Token") shouldHaveSize 1
        }

        test("prevented damage was not dealt this way, so the creature's later death gives no Skeleton") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Skeletonize")
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Healing Salve")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 6)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            // Prevent the next 3 damage to the Bears.
            game.castSpellWithMode(1, "Healing Salve", 1, bears).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Skeletonize", bears).error shouldBe null
            game.resolveStack()
            game.findPermanents("Grizzly Bears") shouldHaveSize 1

            // The shield is spent; the Bolt kills the Bears, but Skeletonize dealt them no damage.
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            game.findPermanents("Skeleton Token").shouldBeEmpty()
        }
    }
}
