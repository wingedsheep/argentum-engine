package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Declaration of Naught ({U}{U}, Enchantment):
 *   As this enchantment enters, choose a card name.
 *   {U}: Counter target spell with the chosen name.
 *
 * Pins the source-relative spell target: the chosen name is read off the enchantment both when the
 * ability's targets are offered and when they are checked again on activation. A spell with another
 * name, or the named card cast face down (nameless, CR 708.2a), is never a legal target. The name
 * still holds at resolution if the enchantment has left by then.
 */
class DeclarationOfNaughtScenarioTest : ScenarioTestBase() {

    private fun TestGame.castDeclarationNaming(name: String) {
        castSpell(1, "Declaration of Naught")
        resolveStack()
        val decision = getPendingDecision()
        withClue("Declaration of Naught must present an as-enters card-name choice") {
            (decision is ChooseOptionDecision) shouldBe true
        }
        decision as ChooseOptionDecision
        submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(name)))
    }

    private fun TestGame.declarationTargets(): List<EntityId> {
        val declaration = findPermanent("Declaration of Naught")!!
        return getLegalActions(1)
            .filter { (it.action as? ActivateAbility)?.sourceId == declaration }
            .flatMap { it.targetRequirements?.firstOrNull()?.validTargets ?: it.validTargets.orEmpty() }
    }

    private fun TestGame.activateDeclaration(spell: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = findPermanent("Declaration of Naught")!!,
            abilityId = cardRegistry.getCard("Declaration of Naught")!!.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Spell(spell)),
        )
    )

    init {
        test("counters a spell with the chosen name; a differently named spell is no target") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Declaration of Naught")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInHand(2, "Lightning Bolt")
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castDeclarationNaming("Lightning Bolt")
            game.passPriority()

            game.castSpellTargetingPlayer(2, "Shock", 1).error shouldBe null
            val shock = game.state.stack.last()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority()

            val targets = game.declarationTargets()
            withClue("Only the spell with the chosen name is offered") {
                targets shouldContain bolt
                targets shouldNotContain shock
            }
            withClue("Shock doesn't carry the chosen name") {
                game.activateDeclaration(shock).error shouldNotBe null
            }
            game.activateDeclaration(bolt).error shouldBe null
            game.resolveStack()

            withClue("Lightning Bolt was countered; Shock still resolved") {
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
                game.getLifeTotal(1) shouldBe 18
            }
        }

        test("still counters the named spell if the enchantment leaves in response") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Declaration of Naught")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInHand(2, "Lightning Bolt")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castDeclarationNaming("Lightning Bolt")
            game.passPriority()
            game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
            val bolt = game.state.stack.last()
            game.passPriority()
            game.activateDeclaration(bolt).error shouldBe null
            game.state = game.zones
                .moveToZone(game.state, game.findPermanent("Declaration of Naught")!!, Zone.HAND).state
            game.resolveStack()

            withClue("the name it last had chosen is used (CR 608.2b, 113.7a)") {
                game.isInGraveyard(2, "Lightning Bolt") shouldBe true
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("the named card cast face down has no name and can't be targeted") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Declaration of Naught")
                .withCardInHand(1, "Titanic Bulvox")
                // Islands only: whatever pays the {3} face-down cost, {U} is still left for the ability,
                // so an empty target list can only mean the spell isn't a legal target.
                .withLandsOnBattlefield(1, "Island", 7)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castDeclarationNaming("Titanic Bulvox")

            val bulvox = game.findCardsInHand(1, "Titanic Bulvox").first()
            game.execute(
                CastSpell(playerId = game.player1Id, cardId = bulvox, castFaceDown = true)
            ).error shouldBe null

            withClue("A face-down spell is nameless, so the ability has no legal target") {
                game.declarationTargets().shouldBeEmpty()
                game.activateDeclaration(game.state.stack.last()).error shouldNotBe null
            }
        }
    }
}
