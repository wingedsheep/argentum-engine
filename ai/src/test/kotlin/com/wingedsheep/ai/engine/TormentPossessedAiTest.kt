package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * How the AI reads and plays Torment's Possessed creatures, whose threshold grants them
 * "{2}{B}, {T}: Destroy target [colour] creature", and [AiProfile.vigilantTapRemovalAttacksFirst].
 */
class TormentPossessedAiTest : ScenarioTestBase() {

    /** A Possessed creature with a big and a small creature its ability can destroy. */
    private data class Possessed(val name: String, val big: String, val small: String)

    private val cycle = listOf(
        Possessed("Possessed Nomad", "Serra Angel", "Glory Seeker"),
        Possessed("Possessed Aven", "Air Elemental", "Wind Drake"),
        Possessed("Possessed Barbarian", "Hill Giant", "Goblin Piker"),
        Possessed("Possessed Centaur", "Craw Wurm", "Grizzly Bears"),
    )

    private fun board(name: String, graveyard: Int = 7, setup: ScenarioBuilder.() -> Unit): TestGame {
        val builder = scenario().withPlayers()
            .withCardOnBattlefield(1, name)
            .withLandsOnBattlefield(1, "Swamp", 3)
        repeat(graveyard) { builder.withCardInGraveyard(1, "Swamp") }
        repeat(10) { builder.withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Swamp") }
        builder.setup()
        return builder.build().advanceToPriority(1, Step.PRECOMBAT_MAIN)
    }

    private fun TestGame.choice(profile: AiProfile = AiProfile.LIVE) =
        AIPlayer.create(cardRegistry, player1Id, profile).chooseAction(state)

    /** The creature the AI destroys now, or null when it doesn't activate the ability. */
    private fun TestGame.destroys(profile: AiProfile = AiProfile.LIVE): EntityId? =
        ((choice(profile) as? ActivateAbility)?.targets?.single() as? ChosenTarget.Permanent)?.entityId

    private fun TestGame.name(id: EntityId?): String? = id?.let { state.getEntity(it)!!.get<CardComponent>()!!.name }

    init {
        test("the ability threshold grants reads as removal aimed at an opponent's creature") {
            for (card in cycle) withClue(card.name) {
                CardIntentAnalyzer.analyze(cardRegistry.requireCard(card.name)).tags shouldContain IntentTag.REMOVAL
                val game = board(card.name) { withCardOnBattlefield(2, card.big) }
                val source = game.findPermanent(card.name)!!
                val activation = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                    .map { it.action }.filterIsInstance<ActivateAbility>().single { it.sourceId == source }
                val ability = IntentCatalog.of(cardRegistry).activatedAbility(game.state, source, activation.abilityId)!!
                TargetPolarityAnalyzer.forRequirements(ability.effect, ability.targetRequirements) shouldBe
                    listOf(TargetPolarity.HARMFUL)
            }
        }

        test("it destroys the opponent's best creature of the colour, never our own or one of another colour") {
            for (card in cycle) withClue(card.name) {
                val game = board(card.name) {
                    withCardOnBattlefield(1, card.big)
                    withCardOnBattlefield(2, card.small)
                    withCardOnBattlefield(2, card.big)
                    withCardOnBattlefield(2, "Gravedigger")
                }
                val target = game.destroys()
                game.name(target) shouldBe card.big
                game.state.projectedState.getController(target!!) shouldBe game.player2Id

                board(card.name) {
                    withCardOnBattlefield(1, card.big)
                    withCardOnBattlefield(2, "Gravedigger")
                }.destroys() shouldBe null
            }
        }

        test("below threshold there is no ability to use") {
            for (card in cycle) withClue(card.name) {
                board(card.name, graveyard = 6) { withCardOnBattlefield(2, card.big) }.destroys() shouldBe null
            }
        }

        test("Possessed Nomad's vigilance: it attacks first, then destroys the creature") {
            val withoutFlag = AiProfile.LIVE.copy(id = "live-taps-first", vigilantTapRemovalAttacksFirst = false)
            val game = board("Possessed Nomad") { withCardOnBattlefield(2, "Glory Seeker") }
            game.name(game.destroys(withoutFlag)) shouldBe "Glory Seeker"
            game.destroys() shouldBe null

            game.advanceToDeclaration(1, Step.DECLARE_ATTACKERS)
            val attack = game.choice() as DeclareAttackers
            attack.attackers.keys shouldBe setOf(game.findPermanent("Possessed Nomad"))
            game.execute(attack).error shouldBe null
            game.advanceToPriority(1, Step.DECLARE_ATTACKERS)
            game.name(game.destroys()) shouldBe "Glory Seeker"
        }

        test("Possessed Nomad destroys at once when waiting could cost something") {
            fun destroysNow(setup: ScenarioBuilder.() -> Unit) = board("Possessed Nomad", setup = setup).let { it.name(it.destroys()) }
            withClue("the Angel blocks and trades with it") {
                destroysNow { withCardOnBattlefield(2, "Serra Angel") } shouldBe "Serra Angel"
            }
            withClue("another attacker wants the blocker gone") {
                destroysNow {
                    withCardOnBattlefield(1, "Craw Wurm")
                    withCardOnBattlefield(2, "Glory Seeker")
                } shouldBe "Glory Seeker"
            }
            withClue("the attack would cost the mana the ability needs") {
                destroysNow {
                    withCardOnBattlefield(2, "Glory Seeker")
                    withCardOnBattlefield(2, "Ghostly Prison")
                } shouldBe "Glory Seeker"
            }
            withClue("the blocker's deathtouch would kill it") {
                destroysNow { withCardOnBattlefield(2, "Triumphant Adventurer") } shouldBe "Triumphant Adventurer"
            }
            withClue("the damage already on it makes a small blocker deadly") {
                val game = board("Possessed Nomad") { withCardOnBattlefield(2, "Glory Seeker") }
                val nomad = game.findPermanent("Possessed Nomad")!!
                game.state = game.state.updateEntity(nomad) { it.with(DamageComponent(2)) }
                game.name(game.destroys()) shouldBe "Glory Seeker"
            }
            withClue("a spell could take the mana first") {
                destroysNow {
                    withCardOnBattlefield(2, "Glory Seeker")
                    withCardInHand(1, "Dark Ritual")
                } shouldBe "Glory Seeker"
            }
            withClue("so could another ability of its own") {
                destroysNow {
                    withCardOnBattlefield(2, "Glory Seeker")
                    withCardAttachedTo(1, "Midnight Covenant", "Possessed Nomad")
                } shouldBe "Glory Seeker"
            }
        }
    }
}
