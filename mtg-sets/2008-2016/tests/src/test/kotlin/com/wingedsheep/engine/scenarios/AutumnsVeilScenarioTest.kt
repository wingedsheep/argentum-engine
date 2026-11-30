package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Autumn's Veil — {G} Instant (M11 #162, reprinted M12 #164).
 *
 * "Spells you control can't be countered by blue or black spells this turn, and creatures you
 * control can't be the targets of blue or black spells this turn."
 *
 * Per the rulings: a blue counterspell still resolves but its counter does nothing; a counter of
 * another colour, or an ability from a blue source, still counters; the targeting half binds every
 * player's blue or black spells, reaches creatures you get later that turn, and leaves other
 * colours alone.
 */
class AutumnsVeilScenarioTest : ScenarioTestBase() {

    private fun TestGame.stackObject(name: String): EntityId =
        state.stack.first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    private fun TestGame.cardInHand(playerId: EntityId, name: String): EntityId =
        state.getHand(playerId).first { state.getEntity(it)?.get<CardComponent>()?.name == name }

    /** Player 1 resolves Autumn's Veil, casts Giant Growth on the Bears and passes priority to player 2. */
    private fun TestGame.veilThenGrowth() {
        castSpell(1, "Autumn's Veil").error shouldBe null
        resolveStack()
        castSpell(1, "Giant Growth", findPermanent("Grizzly Bears")!!).error shouldBe null
        execute(PassPriority(player1Id))
    }

    private fun counterGame(vararg answers: String) = scenario()
        .withPlayers("Veiled", "Opponent")
        .withCardInHand(1, "Autumn's Veil")
        .withCardInHand(1, "Giant Growth")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Forest", 2)
        .apply { answers.forEach { withCardInHand(2, it) } }
        .withLandsOnBattlefield(2, "Island", 3)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.bearsPower(): Int =
        state.projectedState.getPower(findPermanent("Grizzly Bears")!!)!!

    init {
        test("a blue counterspell resolves but doesn't counter your spell") {
            val game = counterGame("Counterspell")
            game.veilThenGrowth()
            val growth = game.stackObject("Giant Growth")
            withClue("Counterspell may still target the spell (ruling)") {
                game.execute(CastSpell(game.player2Id, game.cardInHand(game.player2Id, "Counterspell"),
                    listOf(ChosenTarget.Spell(growth)))).error shouldBe null
            }
            game.resolveStack()
            game.isInGraveyard(2, "Counterspell") shouldBe true
            game.bearsPower() shouldBe 5
        }

        test("a declined Mana Leak doesn't counter your spell either") {
            val game = scenario()
                .withPlayers("Veiled", "Opponent")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Giant Growth")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 5)
                .withCardInHand(2, "Mana Leak")
                .withLandsOnBattlefield(2, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.veilThenGrowth()
            val growth = game.stackObject("Giant Growth")
            game.execute(CastSpell(game.player2Id, game.cardInHand(game.player2Id, "Mana Leak"),
                listOf(ChosenTarget.Spell(growth)))).error shouldBe null
            game.execute(PassPriority(game.player2Id))
            game.execute(PassPriority(game.player1Id))
            withClue("with three Forests spare, Mana Leak asks whether to pay") {
                game.hasPendingDecision() shouldBe true
            }
            game.answerYesNo(false).error shouldBe null
            game.resolveStack()
            game.bearsPower() shouldBe 5
        }

        test("a red counterspell still counters your blue spell") {
            val game = scenario()
                .withPlayers("Veiled", "Opponent")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Divination")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Forest")
                .withCardInHand(2, "Red Elemental Blast")
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Autumn's Veil").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Divination").error shouldBe null
            game.execute(PassPriority(game.player1Id))
            val divination = game.stackObject("Divination")
            val blastTargets = listOf(ChosenTarget.Spell(divination))
            game.execute(CastSpell(game.player2Id, game.cardInHand(game.player2Id, "Red Elemental Blast"),
                blastTargets, chosenModes = listOf(0), modeTargetsOrdered = listOf(blastTargets))).error shouldBe null
            game.resolveStack()
            withClue("Divination was countered, so nothing was drawn") {
                game.isInGraveyard(1, "Divination") shouldBe true
                game.handSize(1) shouldBe 0
            }
        }

        test("an ability from a blue source still counters your spell") {
            val game = scenario()
                .withPlayers("Veiled", "Opponent")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Giant Growth")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Voidmage Prodigy")
                .withLandsOnBattlefield(2, "Island", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.veilThenGrowth()
            val growth = game.stackObject("Giant Growth")
            val prodigy = game.findPermanent("Voidmage Prodigy")!!
            val abilityId = cardRegistry.getCard("Voidmage Prodigy")!!.script.activatedAbilities[0].id
            game.execute(
                ActivateAbility(
                    playerId = game.player2Id,
                    sourceId = prodigy,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Spell(growth)),
                    costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(prodigy))
                )
            ).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Giant Growth") shouldBe true
            game.bearsPower() shouldBe 2
        }

        test("blue and black spells — yours too — can't target your creatures; red ones can") {
            val game = scenario()
                .withPlayers("Veiled", "Opponent")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Unsummon")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInHand(2, "Doom Blade")
                .withCardInHand(2, "Shock")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withLandsOnBattlefield(2, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Autumn's Veil").error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            withClue("your own blue Unsummon can't target your creature") {
                game.castSpell(1, "Unsummon", bears).error shouldNotBe null
            }
            game.passPriority()
            withClue("an opponent's black Doom Blade can't target it") {
                game.castSpell(2, "Doom Blade", bears).error shouldNotBe null
            }
            withClue("a red Shock still can") {
                game.castSpell(2, "Shock", bears).error shouldBe null
            }
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("it covers a creature that comes under your control later that turn") {
            val game = scenario()
                .withPlayers("Veiled", "Opponent")
                .withCardInHand(1, "Autumn's Veil")
                .withCardInHand(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withCardInHand(2, "Doom Blade")
                .withLandsOnBattlefield(2, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Autumn's Veil").error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears").shouldNotBeNull()
            game.castSpell(2, "Doom Blade", bears).error shouldNotBe null
        }
    }
}
