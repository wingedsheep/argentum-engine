package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.csp.cards.VoidMaw
import com.wingedsheep.mtg.sets.definitions.gpt.cards.LeylineOfTheVoid
import com.wingedsheep.mtg.sets.definitions.plc.cards.Damnation
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Void Maw: exiles other dying creatures, and only the cards exiled with it pay for the pump. */
class VoidMawScenarioTest : FunSpec({

    val abilityId = VoidMaw.activatedAbilities.first().id

    val blink = card("Test Blink") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Exile(creature) then Effects.PutOntoBattlefieldUnderYourControl(creature)
        }
    }

    val quake = card("Test Quake") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(5, EffectTarget.IterationEntity))
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(VoidMaw, LeylineOfTheVoid, Damnation, blink, quake))
        initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.offer(maw: EntityId): LegalAction? =
        legalActions(player1).firstOrNull { (it.action as? ActivateAbility)?.sourceId == maw && it.affordable }

    fun GameTestDriver.payable(maw: EntityId): List<EntityId> = offer(maw)?.additionalCostInfo?.validExileTargets.orEmpty()

    fun GameTestDriver.pump(maw: EntityId, card: EntityId): ExecutionResult = submit(
        ActivateAbility(player1, maw, abilityId, costPayment = AdditionalCostPayment(exiledCards = listOf(card)))
    )

    fun GameTestDriver.cast(name: String, target: EntityId? = null) {
        val spell = putCardInHand(player1, name)
        giveMana(player1, Color.RED, 1)
        giveMana(player1, Color.BLACK, 4)
        castSpell(player1, spell, listOfNotNull(target)).error shouldBe null
        bothPass()
    }

    test("only a card exiled with this Void Maw pays, and it goes to its owner's graveyard") {
        val d = driver()
        val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val stray = d.putCardInExile(d.player2, "Grizzly Bears")
        d.offer(maw).shouldBeNull()
        d.pump(maw, stray).error shouldNotBe null

        d.cast("Lightning Bolt", bears)
        d.getExile(d.player2) shouldContain bears
        d.getGraveyard(d.player2) shouldNotContain bears
        d.payable(maw) shouldBe listOf(bears)
        d.pump(maw, stray).error shouldNotBe null

        d.pump(maw, bears).error shouldBe null
        d.getGraveyard(d.player2) shouldContain bears
        d.offer(maw).shouldBeNull()
        d.bothPass()
        d.state.projectedState.getPower(maw) shouldBe 6
        d.state.projectedState.getToughness(maw) shouldBe 7
        d.passPriorityUntil(Step.UPKEEP, d.player2)
        d.state.projectedState.getPower(maw) shouldBe 4
    }

    test("with two exiled cards, yours included, the activation asks which one") {
        val d = driver()
        val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.cast("Lightning Bolt", mine)
        d.cast("Lightning Bolt", theirs)

        d.submit(ActivateAbility(d.player1, maw, abilityId)).error shouldBe null
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactlyInAnyOrder listOf(mine, theirs)
        d.submitCardSelection(d.player1, listOf(mine)).error shouldBe null
        d.getGraveyard(d.player1) shouldContain mine
        d.payable(maw) shouldBe listOf(theirs)
    }

    test("a second Void Maw can't use the first one's cards") {
        val d = driver()
        val first = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.cast("Lightning Bolt", bears)
        val second = d.putCreatureOnBattlefield(d.player1, "Void Maw")

        d.payable(first) shouldBe listOf(bears)
        d.offer(second).shouldBeNull()
        d.pump(second, bears).error shouldNotBe null
    }

    test("a token leaves nothing to pay with") {
        val d = driver()
        val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val token = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.addComponent(token, TokenComponent)
        d.cast("Lightning Bolt", token)
        d.getExile(d.player2) shouldNotContain token
        d.getGraveyard(d.player2) shouldNotContain token
        d.offer(maw).shouldBeNull()
    }

    listOf("Damnation", "Test Quake").forEach { sweeper ->
        listOf(true, false).forEach { mawFirst ->
            test("$sweeper: Void Maw dies and the others are exiled (Void Maw entered first: $mawFirst)") {
                val d = driver()
                val before = if (mawFirst) null else d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
                val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
                val mine = before ?: d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
                val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
                d.cast(sweeper)
                d.getGraveyard(d.player1) shouldContain maw
                d.getExile(d.player1) shouldBe listOf(mine)
                d.getExile(d.player2) shouldBe listOf(theirs)
            }
        }
    }

    test("a card Leyline of the Void keeps in exile is a new object and can't pay again") {
        val d = driver()
        val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.cast("Lightning Bolt", bears)
        d.putPermanentOnBattlefield(d.player1, "Leyline of the Void")

        d.pump(maw, bears).error shouldBe null
        d.getGraveyard(d.player2).shouldBeEmpty()
        d.getExileCardNames(d.player2) shouldBe listOf("Grizzly Bears")
        d.offer(maw).shouldBeNull()
        d.pump(maw, d.getExile(d.player2).single()).error shouldNotBe null
        d.bothPass()
        d.state.projectedState.getPower(maw) shouldBe 6
    }

    test("a Void Maw that left and came back has no claim on the old cards") {
        val d = driver()
        val maw = d.putCreatureOnBattlefield(d.player1, "Void Maw")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.cast("Lightning Bolt", bears)
        d.payable(maw) shouldBe listOf(bears)
        d.cast("Test Blink", maw)

        val returned = d.findPermanent(d.player1, "Void Maw")!!
        d.getExile(d.player2) shouldContain bears
        d.offer(returned).shouldBeNull()
        d.pump(returned, bears).error shouldNotBe null
    }
})
