package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "When this dies, create a token that's a copy of it" and "whenever another creature dies, create
 * a token that's a copy of that creature" copy the creature as it last existed on the battlefield
 * (CR 603.10a, 608.2h, 707.2), never the card it has become: a token that has ceased to exist is
 * still copied, and a creature that died as a copy is copied as what it was copying.
 */
class DiesTriggerTokenCopyLkiTest : FunSpec({
    val selfCopier = card("Dies Copy Wisp") {
        manaCost = "{U}"; typeLine = "Creature — Illusion"; power = 3; toughness = 3
        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.CreateTokenCopyOfSelf(count = 2)
        }
    }
    val targetedSelfCopier = card("Dies Copy Shade") {
        manaCost = "{U}"; typeLine = "Creature — Illusion"; power = 3; toughness = 3
        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.Self, count = 2)
        }
    }
    val watcher = card("Dies Copy Watcher") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity)
        }
    }
    val exilingWatcher = card("Dies Copy Exiler") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
            effect = Effects.IfYouDo(
                action = Effects.Pipeline { exile(gather(CardSource.Entity(EffectTarget.TriggeringEntity))) },
                then = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity),
            )
        }
    }
    val copier = card("Dies Copy Mimic") {
        manaCost = "{U}"; typeLine = "Creature — Shapeshifter"; power = 0; toughness = 1
        replacementEffect(EntersAsCopy(optional = true))
    }
    val bear = card("Dies Copy Bear") {
        manaCost = "{G}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }
    val kill = card("Dies Copy Kill") {
        manaCost = "{B}"; typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }
    val mint = card("Dies Copy Mint") {
        manaCost = "{U}"; typeLine = "Sorcery"
        spell { effect = Effects.CreateTokenCopyOfTarget(target(TargetFilter.Creature)) }
    }
    val raise = card("Dies Copy Raise") {
        manaCost = "{B}"; typeLine = "Instant"
        spell { effect = Effects.Move(target(TargetFilter.CreatureInYourGraveyard), Zone.BATTLEFIELD) }
    }

    fun driver(vararg permanents: CardDefinition) = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                selfCopier, targetedSelfCopier, watcher, exilingWatcher, copier, bear, kill, mint, raise
            )
        )
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        permanents.forEach { putPermanentOnBattlefield(player1, it.name) }
    }

    fun GameTestDriver.tokens(): List<EntityId> =
        getPermanents(player1).filter { state.getEntity(it)?.has<TokenComponent>() == true }

    fun GameTestDriver.tokenNames() = tokens().map { getCardName(it) }

    fun GameTestDriver.settle() { while (stackSize > 0 && state.pendingDecision == null) bothPass() }

    fun GameTestDriver.cast(card: CardDefinition, color: Color, target: EntityId? = null): EntityId {
        giveMana(player1, color, 1)
        val id = putCardInHand(player1, card.name)
        castSpell(player1, id, listOfNotNull(target)).error shouldBe null
        return id
    }

    /** Kill [victim] and stop with its dies trigger on the stack. */
    fun GameTestDriver.killAndHoldTrigger(victim: EntityId) {
        cast(kill, Color.BLACK, victim)
        bothPass()
        stackSize shouldBe 1
    }

    fun GameTestDriver.raiseFromGraveyard(card: EntityId) {
        giveMana(player1, Color.BLACK, 1)
        castSpellWithTargets(
            player1, putCardInHand(player1, raise.name), listOf(ChosenTarget.Card(card, player1, Zone.GRAVEYARD))
        ).error shouldBe null
        bothPass()
    }

    /** A Mimic of player 1's that entered as a copy of [original]. */
    fun GameTestDriver.mimicOf(original: EntityId): EntityId {
        val mimic = cast(copier, Color.BLUE)
        bothPass()
        state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        submitCardSelection(player1, listOf(original)).error shouldBe null
        getCardName(mimic) shouldBe getCardName(original)
        return mimic
    }

    listOf(selfCopier, targetedSelfCopier).forEach { source ->
        test("${source.name}: the card dying makes two copies of it") {
            val d = driver()
            d.killAndHoldTrigger(d.putCreatureOnBattlefield(d.player1, source.name))
            d.settle()
            d.tokenNames() shouldBe listOf(source.name, source.name)
        }

        test("${source.name}: a token copy dying makes two more, though it has ceased to exist") {
            val d = driver()
            d.killAndHoldTrigger(d.putCreatureOnBattlefield(d.player1, source.name))
            d.settle()
            val (first, second) = d.tokens()

            d.killAndHoldTrigger(first)
            d.state.getEntity(first) shouldBe null
            d.settle()

            d.tokens().contains(second) shouldBe true
            d.tokenNames() shouldBe List(3) { source.name }
        }

        test("${source.name}: a creature that died as a copy of it makes copies of it, not of itself") {
            val d = driver()
            val original = d.putCreatureOnBattlefield(d.player2, source.name)
            val mimic = d.mimicOf(original)
            d.killAndHoldTrigger(mimic)
            withClue("the card in the graveyard is the Mimic again") { d.getCardName(mimic) shouldBe copier.name }
            d.settle()
            d.tokenNames() shouldBe listOf(source.name, source.name)
        }

        test("${source.name}: it is still copied as it died after the card has returned as itself") {
            val d = driver()
            val mimic = d.mimicOf(d.putCreatureOnBattlefield(d.player2, source.name))
            val bearId = d.putCreatureOnBattlefield(d.player2, bear.name)
            d.killAndHoldTrigger(mimic)
            d.raiseFromGraveyard(mimic)
            d.submitCardSelection(d.player1, listOf(bearId)).error shouldBe null
            d.getCardName(mimic) shouldBe bear.name

            d.settle()
            d.tokenNames() shouldBe listOf(source.name, source.name)
        }
    }

    listOf(watcher, exilingWatcher).forEach { payoff ->
        test("${payoff.name}: another creature that died as a copy is copied as what it was copying") {
            val d = driver(payoff)
            val mimic = d.mimicOf(d.putCreatureOnBattlefield(d.player2, bear.name))
            d.killAndHoldTrigger(mimic)
            d.settle()
            d.tokenNames() shouldBe listOf(bear.name)
            d.state.projectedState.getPower(d.tokens().single()) shouldBe 2
        }
    }

    test("a watcher still copies the creature as it died after the card has returned as something else") {
        val d = driver(watcher)
        val mimic = d.mimicOf(d.putCreatureOnBattlefield(d.player2, bear.name))
        val wisp = d.putCreatureOnBattlefield(d.player2, selfCopier.name)
        d.killAndHoldTrigger(mimic)
        d.raiseFromGraveyard(mimic)
        d.submitCardSelection(d.player1, listOf(wisp)).error shouldBe null
        d.getCardName(mimic) shouldBe selfCopier.name

        d.settle()
        d.tokenNames() shouldBe listOf(bear.name)
    }

    test("a watcher copies a token that has ceased to exist") {
        val d = driver(watcher)
        d.killAndHoldTrigger(d.putCreatureOnBattlefield(d.player1, bear.name))
        d.settle()
        val first = d.tokens().single()

        d.killAndHoldTrigger(first)
        d.state.getEntity(first) shouldBe null
        d.settle()
        d.tokenNames() shouldBe listOf(bear.name)
    }

    test("an exile-if-you-do watcher makes nothing of a token, which can't be exiled any more") {
        val d = driver(exilingWatcher)
        d.cast(mint, Color.BLUE, d.putCreatureOnBattlefield(d.player2, bear.name))
        d.settle()

        d.killAndHoldTrigger(d.tokens().single())
        d.settle()
        d.tokens().shouldBeEmpty()
    }
})
