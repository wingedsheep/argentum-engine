package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AutumnWillowScenarioTest : ScenarioTestBase() {
    init {
        test("only the named player can target Willow, and shroud stays on it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Autumn Willow")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Island")
                .withCardInHand(1, "Giant Growth")
                .withCardInHand(2, "Unsummon")
                .build()
            val willow = game.findPermanent("Autumn Willow")!!
            (game.castSpell(1, "Giant Growth", willow).error != null) shouldBe true
            game.execute(ActivateAbility(
                game.player1Id, willow, cardRegistry.getCard("Autumn Willow")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(willow, Keyword.SHROUD) shouldBe true
            game.castSpell(1, "Giant Growth", willow).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(willow) shouldBe 7
            game.passPriority()
            (game.castSpell(2, "Unsummon", willow).error != null) shouldBe true
        }

        test("an opponent can be granted permission but the grant expires at cleanup") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Autumn Willow")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withCardInHand(2, "Unsummon")
                .withCardInLibrary(2, "Island")
                .build()
            val willow = game.findPermanent("Autumn Willow")!!
            game.execute(ActivateAbility(
                game.player1Id, willow, cardRegistry.getCard("Autumn Willow")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player2Id))
            )).error shouldBe null
            game.resolveStack()
            game.passPriority()
            val before = game.state
            game.castSpell(2, "Unsummon", willow).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Autumn Willow") shouldBe true
            game.state = before
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            (game.castSpell(2, "Unsummon", willow).error != null) shouldBe true
        }

        test("permission names only the Willow that granted it, not the card once it returns") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Autumn Willow")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardInHand(1, "Cloudshift")
                .withCardInHand(1, "Giant Growth")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            val willow = game.findPermanent("Autumn Willow")!!
            game.execute(ActivateAbility(
                game.player1Id, willow, cardRegistry.getCard("Autumn Willow")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Player(game.player1Id))
            )).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Cloudshift", willow).error shouldBe null
            game.resolveStack()
            val returned = game.findPermanent("Autumn Willow")!!
            (game.castSpell(1, "Giant Growth", returned).error != null) shouldBe true
            game.state.grantedStaticAbilities shouldBe emptyList()
        }
    }
}
