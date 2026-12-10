package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.GrimoireThief
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Grimoire Thief (MOR #35) — "Whenever this creature becomes tapped, exile the top three cards of
 * target opponent's library face down. … {U}, Sacrifice this creature: Turn all cards exiled with
 * this creature face up. Counter all spells with those names."
 *
 * Pins the tap trigger's face-down exile, the sacrifice reading the pile from the graveyard, the
 * untargeted counter reaching every same-named spell whoever controls it (ruling), leaving the
 * others, and a face-down spell — which has no name — surviving.
 */
class GrimoireThiefScenarioTest : FunSpec({

    val sacId = GrimoireThief.script.activatedAbilities.single().id

    /** Thief attacks; its tap trigger exiles the opponent's top three: Bolt, Morph Test Creature, Island. */
    fun attackWithThief(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + GrimoireThief)
        d.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        val me = d.player1
        val opp = d.player2
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val thief = d.putPermanentOnBattlefield(me, "Grimoire Thief")
        d.removeSummoningSickness(thief)
        d.putCardOnTopOfLibrary(opp, "Island")
        d.putCardOnTopOfLibrary(opp, "Morph Test Creature")
        d.putCardOnTopOfLibrary(opp, "Lightning Bolt")
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(thief), opp).error shouldBe null
        if (d.pendingDecision is ChooseTargetsDecision) d.submitTargetSelection(me, listOf(opp))
        d.bothPass() // tap trigger resolves
        return d to thief
    }

    test("becoming tapped exiles the opponent's top three cards face down") {
        val (d, _) = attackWithThief()
        val exiled = d.getExile(d.player2)
        exiled.size shouldBe 3
        withClue("every exiled card is face down") {
            exiled.all { d.state.getEntity(it)!!.has<FaceDownComponent>() } shouldBe true
        }
    }

    test("sacrificing it turns the pile face up and counters every spell with those names, whoever cast it") {
        val (d, thief) = attackWithThief()
        val me = d.player1
        val opp = d.player2

        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, d.putCardInHand(me, "Lightning Bolt"), listOf(opp)).error shouldBe null
        val myBolt = d.state.stack.last()
        d.giveMana(me, Color.GREEN, 1)
        d.castSpell(me, d.putCardInHand(me, "Giant Growth"), listOf(thief)).error shouldBe null
        val growth = d.state.stack.last()
        d.passPriority(me)

        d.giveMana(opp, Color.RED, 1)
        d.submit(
            CastSpell(opp, d.putCardInHand(opp, "Lightning Bolt"), listOf(ChosenTarget.Player(me)), paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        val oppBolt = d.state.stack.last()
        d.passPriority(opp)

        d.giveMana(me, Color.BLUE, 1)
        d.submit(ActivateAbility(me, thief, sacId)).error shouldBe null
        d.findPermanent(me, "Grimoire Thief") shouldBe null
        d.bothPass() // the sacrifice ability resolves

        withClue("both Lightning Bolts were countered; Giant Growth wasn't") {
            d.state.stack shouldContainExactly listOf(growth)
            d.state.stack shouldNotContain myBolt
            d.state.stack shouldNotContain oppBolt
            d.getGraveyardCardNames(me) shouldContain "Lightning Bolt"
            d.getGraveyardCardNames(opp) shouldContain "Lightning Bolt"
        }
        withClue("the pile is turned face up in exile") {
            val exiled = d.getExile(opp)
            exiled.size shouldBe 3
            exiled.none { d.state.getEntity(it)!!.has<FaceDownComponent>() } shouldBe true
        }
    }

    test("a face-down spell has no name, so it isn't countered") {
        val (d, thief) = attackWithThief()
        val me = d.player1
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        d.giveMana(me, Color.BLUE, 3)
        d.submit(
            CastSpell(me, d.putCardInHand(me, "Morph Test Creature"), castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        val morph = d.state.stack.last()

        d.giveMana(me, Color.BLUE, 1)
        d.submit(ActivateAbility(me, thief, sacId)).error shouldBe null
        d.bothPass()

        withClue("the face-down Morph Test Creature spell is still on the stack") {
            d.state.stack shouldContainExactly listOf(morph)
        }
    }
})
