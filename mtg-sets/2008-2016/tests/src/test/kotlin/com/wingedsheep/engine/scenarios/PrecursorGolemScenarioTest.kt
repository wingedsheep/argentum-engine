package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Precursor Golem — "When this creature enters, create two 3/3 colorless Golem artifact creature
 * tokens. Whenever a player casts an instant or sorcery spell that targets only a single Golem, that
 * player copies that spell for each other Golem that spell could target. Each copy targets a
 * different one of those Golems."
 *
 * Unlike Mirrorwing Dragon, the targeted Golem need not be this one and the copies go to every Golem
 * the spell could target, whoever controls it — while the caster controls every copy.
 */
class PrecursorGolemScenarioTest : ScenarioTestBase() {

    init {
        test("entering creates two 3/3 Golem artifact tokens") {
            val game = scenario()
                .withPlayers()
                .withCardInHand(1, "Precursor Golem")
                .withLandsOnBattlefield(1, "Plains", 5)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Precursor Golem").error shouldBe null
            game.resolveStack()

            val tokens = game.findPermanents("Golem Token")
            tokens shouldHaveSize 2
            val projected = game.state.projectedState
            tokens.forEach { token ->
                projected.getPower(token) shouldBe 3
                projected.getToughness(token) shouldBe 3
                projected.isCreature(token) shouldBe true
            }
        }

        test("a spell on any single Golem is copied onto every other Golem, controlled by its caster") {
            // Player 2 controls Precursor Golem; player 1 targets a Golem player 2 controls. Golems on
            // both sides get a copy, the non-Golem does not, and player 1 controls all the copies.
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(2, "Precursor Golem")
                .withCardOnBattlefield(2, "Golem Artisan")
                .withCardOnBattlefield(1, "Darksteel Sentinel")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val artisan = game.findPermanent("Golem Artisan")!!
            game.castSpell(1, "Giant Growth", artisan).error shouldBe null

            // Resolve only the trigger: the original plus one copy per other Golem, all player 1's.
            game.passPriority()
            game.passPriority()
            // The caster orders the two copies (CR 707.10d).
            val order = game.getPendingDecision() as OrderObjectsDecision
            order.playerId shouldBe game.player1Id
            game.submitDecision(OrderedResponse(order.id, order.objects)).error shouldBe null
            val growths = game.state.stack.filter { id ->
                game.state.getEntity(id)?.get<CardComponent>()?.name == "Giant Growth"
            }
            growths shouldHaveSize 3
            growths.forEach { id ->
                game.state.getEntity(id)?.get<SpellOnStackComponent>()?.casterId shouldBe game.player1Id
            }

            game.resolveStack()
            val projected = game.state.projectedState
            projected.getPower(artisan) shouldBe 6
            projected.getPower(game.findPermanent("Precursor Golem")!!) shouldBe 6
            projected.getPower(game.findPermanent("Darksteel Sentinel")!!) shouldBe 6
            projected.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }

        test("does not trigger on a spell that targets a non-Golem") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Precursor Golem")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Giant Growth", bears).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 5
            projected.getPower(game.findPermanent("Precursor Golem")!!) shouldBe 3
        }
    }
}
