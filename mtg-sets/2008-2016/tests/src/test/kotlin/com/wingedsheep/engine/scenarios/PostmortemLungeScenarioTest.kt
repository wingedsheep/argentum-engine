package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.PostmortemLunge
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Postmortem Lunge (NPH #70) — {X}{B/P} Sorcery. Return target creature card with mana value X from
 * your graveyard to the battlefield. It gains haste. Exile it at the beginning of the next end step.
 */
class PostmortemLungeScenarioTest : FunSpec({
    val three = card("Three Drop") { manaCost = "{2}{G}"; typeLine = "Creature — Bear"; power = 3; toughness = 3 }

    val blink = card("Test Blink") {
        manaCost = "{0}"; typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Move(creature, Zone.EXILE) then Effects.Move(creature, Zone.BATTLEFIELD)
        }
    }

    fun setup() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCards(listOf(PostmortemLunge, three, blink))
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(3) { putPermanentOnBattlefield(player1, "Forest") }
    }
    fun GameTestDriver.lunge(target: EntityId, x: Int, owner: EntityId = player1) = submit(
        CastSpell(
            player1, findCardInHand(player1, "Postmortem Lunge") ?: putCardInHand(player1, "Postmortem Lunge"),
            targets = listOf(ChosenTarget.Card(target, owner, Zone.GRAVEYARD)),
            xValue = x, paymentStrategy = PaymentStrategy.AutoPay
        )
    )

    test("three Forests and 2 life return a three-drop with haste, exiled at the end step") {
        val d = setup()
        val bear = d.putCardInGraveyard(d.player1, "Three Drop")
        d.lunge(bear, 3).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 18
        d.bothPass()

        d.findPermanent(d.player1, "Three Drop") shouldBe bear
        d.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe true
        d.passPriorityUntil(Step.END)
        d.bothPass()
        d.findPermanent(d.player1, "Three Drop") shouldBe null
        d.getExileCardNames(d.player1) shouldBe listOf("Three Drop")
    }

    test("a creature that left and came back is neither exiled nor still hasty") {
        val d = setup()
        val bear = d.putCardInGraveyard(d.player1, "Three Drop")
        d.lunge(bear, 3).error shouldBe null
        d.bothPass()
        val blink = d.putCardInHand(d.player1, "Test Blink")
        d.submit(
            CastSpell(
                d.player1, blink, targets = listOf(ChosenTarget.Permanent(bear)),
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).error shouldBe null
        d.bothPass()

        d.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe false
        d.passPriorityUntil(Step.END)
        d.bothPass()
        d.findPermanent(d.player1, "Three Drop") shouldBe bear
    }

    test("the target's mana value must be exactly X") {
        val d = setup()
        val bear = d.putCardInGraveyard(d.player1, "Three Drop")
        d.lunge(bear, 2).error shouldNotBe null
    }

    test("an opponent's graveyard is not a legal place to target") {
        val d = setup()
        val bear = d.putCardInGraveyard(d.player2, "Three Drop")
        d.lunge(bear, 3, owner = d.player2).error shouldNotBe null
    }
})
