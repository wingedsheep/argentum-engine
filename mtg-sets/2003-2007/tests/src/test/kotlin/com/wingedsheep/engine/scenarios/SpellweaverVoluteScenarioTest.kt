package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Spellweaver Volute {3}{U}{U} — Enchant instant card in a graveyard. Whenever you cast a sorcery
 * spell, copy the enchanted instant card; you may cast the copy for free; if you do, exile the
 * enchanted card and attach this Aura to another instant card in a graveyard.
 */
class SpellweaverVoluteScenarioTest : ScenarioTestBase() {

    private val volute = "Spellweaver Volute"

    private fun board(
        mine: List<String> = emptyList(),
        theirs: List<String> = emptyList(),
        hand: List<String> = emptyList(),
        opponentHand: List<String> = emptyList(),
        creatures: List<String> = emptyList()
    ) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, volute)
        .withCardInHand(1, "Lava Spike")
        .apply {
            hand.forEach { withCardInHand(1, it) }
            opponentHand.forEach { withCardInHand(2, it) }
            mine.forEach { withCardInGraveyard(1, it) }
            creatures.forEach { withCardOnBattlefield(1, it) }
            theirs.forEach { withCardInGraveyard(2, it) }
            repeat(5) { withCardInLibrary(1, "Island"); withCardInLibrary(2, "Island") }
        }
        .withLandsOnBattlefield(1, "Island", 10)
        .withLandsOnBattlefield(1, "Mountain", 4)
        .withLandsOnBattlefield(2, "Plains", 4)
        .withLandsOnBattlefield(2, "Swamp", 4)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.host(): EntityId? =
        findPermanent(volute)?.let { state.getEntity(it)?.get<AttachedToComponent>()?.targetId }

    private fun TestGame.enchant(owner: Int, card: String): EntityId {
        val id = findCardsInGraveyard(owner, card).single()
        castSpellTargetingGraveyardCard(1, volute, owner, card).error shouldBe null
        resolveStack()
        host() shouldBe id
        return id
    }

    private fun TestGame.castSorcery() {
        castSpellTargetingPlayer(1, "Lava Spike", 2).error shouldBe null
    }

    init {
        test("stays attached to the instant card in the graveyard across state-based actions") {
            val game = board(theirs = listOf("Lightning Bolt"))
            game.enchant(2, "Lightning Bolt")
            game.checkStateBasedActions()
            game.isOnBattlefield(volute) shouldBe true
            game.isInGraveyard(2, "Lightning Bolt") shouldBe true
        }

        test("each side of the attachment is named to both players") {
            val game = board(theirs = listOf("Lightning Bolt"))
            val bolt = game.enchant(2, "Lightning Bolt")
            val aura = game.findPermanent(volute)!!
            for (viewer in 1..2) {
                val cards = game.getClientState(viewer).cards
                cards.getValue(aura).activeEffects.map { it.name to it.description } shouldBe
                    listOf("Enchants Lightning Bolt" to "Attached to Lightning Bolt in Opponent's graveyard")
                cards.getValue(bolt).activeEffects.map { it.name to it.description } shouldBe
                    listOf("Enchanted" to "Enchanted by Spellweaver Volute")
            }
        }

        test("casting the copy exiles the enchanted card and moves the Aura to another instant card in any graveyard") {
            val game = board(
                mine = listOf("Lightning Bolt", "Giant Growth", "Grizzly Bears"),
                theirs = listOf("Shock")
            )
            game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null

            withClue("the enchanted card is exiled once the copy is cast") {
                game.isInExile(1, "Lightning Bolt") shouldBe true
            }
            val choice = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            val growth = game.findCardsInGraveyard(1, "Giant Growth").single()
            val shock = game.findCardsInGraveyard(2, "Shock").single()
            choice.legalTargets.getValue(0) shouldContainExactlyInAnyOrder listOf(growth, shock)
            choice.targetRequirements.single().description shouldBe "another instant card in a graveyard"
            game.selectTargets(listOf(shock)).error shouldBe null

            game.host() shouldBe shock
            val aura = game.findPermanent(volute)!!
            game.state.getEntity(shock)?.get<AttachmentsComponent>()?.attachedIds shouldBe listOf(aura)
            game.resolveStack()
            withClue("Lightning Bolt copy (3) and Lava Spike (3)") { game.getLifeTotal(2) shouldBe 14 }
            withClue("the copy of the card ceases to exist") {
                game.findCardsInGraveyard(1, "Lightning Bolt") shouldBe emptyList()
            }
            game.isOnBattlefield(volute) shouldBe true
        }

        test("the next sorcery copies the new host") {
            val game = board(mine = listOf("Lightning Bolt"), theirs = listOf("Shock"), hand = listOf("Lava Spike"))
            game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.resolveStack()
            game.answerYesNo(true)
            game.selectTargets(listOf(game.player2Id))
            game.selectTargets(game.findCardsInGraveyard(2, "Shock"))
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14

            game.castSorcery()
            game.resolveStack()
            game.answerYesNo(true)
            game.selectTargets(listOf(game.player2Id))
            game.resolveStack()
            withClue("Shock copy (2) and Lava Spike (3)") { game.getLifeTotal(2) shouldBe 9 }
            withClue("no instant card is left, so the Aura goes to the graveyard") {
                game.isInExile(2, "Shock") shouldBe true
                game.isInGraveyard(1, volute) shouldBe true
            }
        }

        test("declining leaves the Aura where it is and the copy ceases to exist") {
            val game = board(mine = listOf("Lightning Bolt"), theirs = listOf("Shock"))
            val bolt = game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.resolveStack()
            game.answerYesNo(false)
            game.resolveStack()

            game.findCardsInGraveyard(1, "Lightning Bolt") shouldContainExactly listOf(bolt)
            game.host() shouldBe bolt
            game.getLifeTotal(2) shouldBe 17
        }

        test("a copy that can't be cast leaves the enchanted card and the Aura where they are") {
            val game = board(mine = listOf("Giant Growth"), theirs = listOf("Shock"))
            val growth = game.enchant(1, "Giant Growth")
            game.castSorcery()
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null
            withClue("no creature to target") { game.hasPendingDecision() shouldBe false }
            game.resolveStack()

            game.findCardsInGraveyard(1, "Giant Growth") shouldContainExactly listOf(growth)
            game.host() shouldBe growth
            game.getLifeTotal(2) shouldBe 17
        }

        test("a copy of a split card is cast as the half its caster chooses (CR 709.3)") {
            val game = board(
                mine = listOf("Wax // Wane"), theirs = listOf("Shock"), creatures = listOf("Grizzly Bears")
            )
            game.enchant(1, "Wax // Wane")
            game.castSorcery()
            game.resolveStack()
            game.answerYesNo(true).error shouldBe null

            val half = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
            half.options shouldContainExactly listOf("Wax", "Wane")
            game.submitDecision(OptionChosenResponse(half.id, half.options.indexOf("Wane"))).error shouldBe null
            game.selectTargets(listOf(game.findPermanent(volute)!!)).error shouldBe null
            game.isInExile(1, "Wax // Wane") shouldBe true
            game.selectTargets(game.findCardsInGraveyard(2, "Shock")).error shouldBe null
            game.resolveStack()
            withClue("Wane destroyed the enchantment it targeted") { game.isInGraveyard(1, volute) shouldBe true }
        }

        test("casting an instant doesn't trigger it") {
            val game = board(mine = listOf("Giant Growth"), hand = listOf("Lightning Bolt"))
            game.enchant(1, "Giant Growth")
            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            game.state.stack.size shouldBe 1
        }

        test("the enchanted card exiled in response: the Aura falls off and nothing is copied") {
            val game = board(mine = listOf("Lightning Bolt", "Giant Growth"), opponentHand = listOf("Cremate"))
            game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.passPriority()
            game.castSpellTargetingGraveyardCard(2, "Cremate", 1, "Lightning Bolt").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isInExile(1, "Lightning Bolt") shouldBe true
            game.isInGraveyard(1, volute) shouldBe true
            game.getLifeTotal(2) shouldBe 17
        }

        test("the Aura destroyed in response: the card it last enchanted is copied, then exiled") {
            val game = board(
                mine = listOf("Lightning Bolt"), theirs = listOf("Shock"), opponentHand = listOf("Disenchant")
            )
            game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.passPriority()
            game.castSpell(2, "Disenchant", game.findPermanent(volute)!!).error shouldBe null
            game.resolveStack()

            game.answerYesNo(true).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            withClue("the Aura is gone, so no new host is chosen") { game.hasPendingDecision() shouldBe false }
            game.resolveStack()
            game.isInExile(1, "Lightning Bolt") shouldBe true
            game.isInGraveyard(1, volute) shouldBe true
            game.getLifeTotal(2) shouldBe 14
        }

        test("the Aura destroyed, then the card exiled, both in response: the card is still copied") {
            val game = board(
                mine = listOf("Lightning Bolt"), opponentHand = listOf("Disenchant", "Cremate")
            )
            game.enchant(1, "Lightning Bolt")
            game.castSorcery()
            game.passPriority()
            // Cremate is cast first so Disenchant, on top of it, resolves first.
            game.castSpellTargetingGraveyardCard(2, "Cremate", 1, "Lightning Bolt").error shouldBe null
            game.castSpell(2, "Disenchant", game.findPermanent(volute)!!).error shouldBe null
            game.resolveStack()

            game.isInExile(1, "Lightning Bolt") shouldBe true
            withClue("the copy is made where the card last was enchanted, not in exile") {
                game.findCardsInGraveyard(1, "Lightning Bolt").size shouldBe 1
            }
            game.answerYesNo(true).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14
        }

        test("the enchanted card cast with flashback in response: the Aura falls off and nothing is copied") {
            val game = board(mine = listOf("Think Twice"), theirs = listOf("Shock"))
            game.enchant(1, "Think Twice")
            game.castSorcery()
            game.castSpellFromGraveyard(1, "Think Twice").error shouldBe null
            withClue("the Aura is put into the graveyard before anyone gets priority") {
                game.isOnBattlefield(volute) shouldBe false
            }
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isInExile(1, "Think Twice") shouldBe true
            game.isInGraveyard(1, volute) shouldBe true
            game.getLifeTotal(2) shouldBe 17
        }
    }
}
