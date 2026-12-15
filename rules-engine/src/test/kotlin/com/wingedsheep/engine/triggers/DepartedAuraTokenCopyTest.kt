package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A token that's a copy of an Aura which has left the battlefield is still made: it copies the
 * Aura as it last existed there (CR 608.2h, 707.2), so its controller chooses what it enchants from
 * what that Aura could enchant (CR 303.4f) — even when the Aura was a token that has since ceased
 * to exist (CR 704.5d) and left nothing behind but its departure snapshot. Only when nothing could
 * legally be enchanted is no token made (CR 303.4g).
 */
class DepartedAuraTokenCopyTest : FunSpec({
    val ward = card("Departed Copy Ward") {
        manaCost = "{W}"; typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
    }
    val phoenixWard = card("Departed Copy Phoenix Ward") {
        manaCost = "{W}"; typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.Self)
        }
    }
    val watcher = card("Departed Copy Aura Watcher") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Enchantment.withSubtype("Aura").youControl()).dies()
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity)
        }
    }
    val twinWatcher = card("Departed Copy Twin Watcher") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Enchantment.withSubtype("Aura").youControl()).dies()
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, count = 2)
        }
    }
    val bear = card("Departed Copy Bear") {
        manaCost = "{G}"; typeLine = "Creature — Bear"; power = 2; toughness = 2
    }
    val kill = card("Departed Copy Kill") {
        manaCost = "{B}"; typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }
    val mint = card("Departed Copy Mint") {
        manaCost = "{U}"; typeLine = "Sorcery"
        spell { effect = Effects.CreateTokenCopyOfTarget(target(TargetFilter.Enchantment)) }
    }

    fun driver(vararg permanents: CardDefinition) = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(ward, phoenixWard, watcher, twinWatcher, bear, kill, mint))
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        permanents.forEach { putPermanentOnBattlefield(player1, it.name) }
    }

    fun GameTestDriver.settle() { while (stackSize > 0 && state.pendingDecision == null) bothPass() }

    fun GameTestDriver.cast(card: CardDefinition, color: Color, target: EntityId): EntityId {
        giveMana(player1, color, 1)
        val id = putCardInHand(player1, card.name)
        castSpell(player1, id, listOf(target)).error shouldBe null
        return id
    }

    fun GameTestDriver.auraTokens(name: String): List<EntityId> =
        getPermanents(player1).filter { getCardName(it) == name && state.getEntity(it)?.has<TokenComponent>() == true }

    fun GameTestDriver.hostOf(aura: EntityId): EntityId? = state.getEntity(aura)?.get<AttachedToComponent>()?.targetId

    /** Answer the pending "what does the Aura token enchant?" prompt with [host]. */
    fun GameTestDriver.chooseHost(host: EntityId, legal: List<EntityId>) {
        val decision = state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        decision.legalTargets[0].orEmpty() shouldContainExactlyInAnyOrder legal
        submitTargetSelection(player1, listOf(host)).error shouldBe null
        settle()
    }

    /**
     * Cast [aura] on [first], copy it with the Mint onto [second], and return the token copy.
     */
    fun GameTestDriver.auraTokenOn(aura: CardDefinition, first: EntityId, second: EntityId, legal: List<EntityId>): EntityId {
        val card = cast(aura, Color.WHITE, first)
        settle()
        hostOf(card) shouldBe first
        cast(mint, Color.BLUE, card)
        settle()
        chooseHost(second, legal)
        val token = auraTokens(aura.name).single()
        hostOf(token) shouldBe second
        return token
    }

    fun GameTestDriver.killHost(host: EntityId) {
        cast(kill, Color.BLACK, host)
        settle()
    }

    test("a watcher copies an Aura token that went to the graveyard and ceased to exist") {
        val d = driver(watcher)
        val (bearA, bearB) = List(2) { d.putCreatureOnBattlefield(d.player1, bear.name) }
        val token = d.auraTokenOn(ward, bearA, bearB, listOf(bearA, bearB))

        d.killHost(bearB)
        withClue("the Aura token went to the graveyard with its host and ceased to exist") {
            d.state.getEntity(token) shouldBe null
        }
        d.chooseHost(bearA, listOf(bearA))

        val copy = d.auraTokens(ward.name).single()
        d.hostOf(copy) shouldBe bearA
    }

    test("an Aura token's own dies trigger copies it after it has ceased to exist") {
        val d = driver()
        val (bearA, bearB) = List(2) { d.putCreatureOnBattlefield(d.player1, bear.name) }
        val token = d.auraTokenOn(phoenixWard, bearA, bearB, listOf(bearA, bearB))

        d.killHost(bearB)
        d.state.getEntity(token) shouldBe null
        d.chooseHost(bearA, listOf(bearA))

        val copy = d.auraTokens(phoenixWard.name).single()
        d.hostOf(copy) shouldBe bearA
    }

    test("two copies of a departed Aura token each get their own host choice") {
        val d = driver(twinWatcher)
        val (bearA, bearB, bearC) = List(3) { d.putCreatureOnBattlefield(d.player1, bear.name) }
        d.auraTokenOn(ward, bearA, bearB, listOf(bearA, bearB, bearC))

        d.killHost(bearB)
        d.chooseHost(bearA, listOf(bearA, bearC))
        withClue("the second copy is asked for after the first is made, from the same departed Aura") {
            d.chooseHost(bearC, listOf(bearA, bearC))
        }

        d.auraTokens(ward.name).map { d.hostOf(it) } shouldContainExactlyInAnyOrder listOf(bearA, bearC)
    }

    test("with nothing left to enchant, the copy of a departed Aura token is not made") {
        val d = driver(watcher)
        val (bearA, bearB) = List(2) { d.putCreatureOnBattlefield(d.player1, bear.name) }
        d.auraTokenOn(ward, bearA, bearB, listOf(bearA, bearB))

        d.killHost(bearA)
        withClue("the card Aura's own death makes a copy, which takes the only creature left") {
            d.chooseHost(bearB, listOf(bearB))
        }
        d.killHost(bearB)
        withClue("both Aura tokens went down with the last creature; their copies have nothing to enchant") {
            d.state.pendingDecision shouldBe null
            d.auraTokens(ward.name).shouldBeEmpty()
        }
    }
})
