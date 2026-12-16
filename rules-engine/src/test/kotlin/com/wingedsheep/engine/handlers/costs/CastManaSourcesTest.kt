package com.wingedsheep.engine.handlers.costs

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * [com.wingedsheep.sdk.model.CardScript.castManaSources] — "Spend only mana produced by creatures to
 * cast this spell" (Myr Superion). Unlike Security Rhox's alternative-cost restriction it binds the
 * normal cast: only creatures' mana abilities may be activated for the payment, and floating mana
 * counts only when a creature produced it.
 */
class CastManaSourcesTest : FunSpec({

    val superion = card("Creature-Fed Golem") {
        manaCost = "{2}"
        typeLine = "Artifact Creature — Golem"
        power = 5
        toughness = 6
        castManaSources = GameObjectFilter.Creature
    }
    val dork = card("Source Test Dork") {
        manaCost = "{G}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 1); manaAbility = true }
    }
    val land = card("Source Test Land") {
        typeLine = "Land"
        activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 1); manaAbility = true }
    }
    val rock = card("Source Test Rock") {
        typeLine = "Artifact"
        activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 1); manaAbility = true }
    }

    val basic = card("Source Test Basic") {
        typeLine = "Basic Land"
        activatedAbility { cost = Costs.Tap; effect = Effects.AddMana(Color.GREEN, 1); manaAbility = true }
    }
    val basicFed = card("Basic-Fed Saurian") {
        manaCost = "{1}"
        typeLine = "Creature — Dinosaur"
        power = 5
        toughness = 5
        castManaSources = GameObjectFilter.BasicLand
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(superion, dork, land, rock, basic, basicFed))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun offer(d: GameTestDriver, player: EntityId, card: EntityId) = d.legalActions(player).firstOrNull {
        val a = it.action
        a is CastSpell && a.cardId == card && !a.useAlternativeCost
    }

    fun pool(d: GameTestDriver, player: EntityId): ManaPoolComponent =
        d.state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    fun tap(d: GameTestDriver, player: EntityId, source: EntityId, def: CardDefinition) {
        d.submit(ActivateAbility(player, source, def.activatedAbilities.single().id)).error shouldBe null
    }

    test("two creatures pay it: offered affordable, auto-pay taps only the creatures") {
        val d = driver()
        val you = d.activePlayer!!
        val spell = d.putCardInHand(you, "Creature-Fed Golem")
        val elves = List(2) { d.putPermanentOnBattlefield(you, "Source Test Dork") }
        elves.forEach { d.removeSummoningSickness(it) }
        val lands = List(2) { d.putPermanentOnBattlefield(you, "Source Test Land") }

        offer(d, you, spell)?.affordable shouldBe true
        offer(d, you, spell)?.autoTapPreview?.toSet() shouldBe elves.toSet()
        d.submit(CastSpell(you, spell)).error shouldBe null
        d.stackSize shouldBe 1
        lands.forEach { d.isTapped(it) shouldBe false }
    }

    test("lands and artifacts alone never pay it, live or floating") {
        val d = driver()
        val you = d.activePlayer!!
        val spell = d.putCardInHand(you, "Creature-Fed Golem")
        val l = d.putPermanentOnBattlefield(you, "Source Test Land")
        val r = d.putPermanentOnBattlefield(you, "Source Test Rock")
        repeat(2) { d.putPermanentOnBattlefield(you, "Source Test Land") }

        (offer(d, you, spell)?.affordable ?: false) shouldBe false
        d.submit(CastSpell(you, spell)).error shouldNotBe null

        tap(d, you, l, land)
        tap(d, you, r, rock)
        d.submit(CastSpell(you, spell, paymentStrategy = PaymentStrategy.FromPool)).error shouldNotBe null
        d.stackSize shouldBe 0
        pool(d, you).green shouldBe 2
    }

    test("floating creature mana pays it and the land mana stays in the pool") {
        val d = driver()
        val you = d.activePlayer!!
        val spell = d.putCardInHand(you, "Creature-Fed Golem")
        val elves = List(2) { d.putPermanentOnBattlefield(you, "Source Test Dork") }
        elves.forEach { d.removeSummoningSickness(it) }
        val l = d.putPermanentOnBattlefield(you, "Source Test Land")
        tap(d, you, l, land)
        elves.forEach { tap(d, you, it, dork) }

        d.submit(CastSpell(you, spell, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.stackSize shouldBe 1
        pool(d, you).green shouldBe 1
        pool(d, you).manaUnits.map { it.source.sourceId } shouldBe listOf(l)
    }

    test("one creature plus a land can't pay it") {
        val d = driver()
        val you = d.activePlayer!!
        val spell = d.putCardInHand(you, "Creature-Fed Golem")
        d.removeSummoningSickness(d.putPermanentOnBattlefield(you, "Source Test Dork"))
        d.putPermanentOnBattlefield(you, "Source Test Land")

        (offer(d, you, spell)?.affordable ?: false) shouldBe false
        d.submit(CastSpell(you, spell)).error shouldNotBe null
        d.stackSize shouldBe 0
    }

    // Imperiosaur: the floating pool is judged by the supertypes its source had as it made the mana,
    // so a tapped basic land's mana pays and a nonbasic land's stays behind.
    test("basic lands only: floating basic mana pays it, a nonbasic land's mana stays in the pool") {
        val d = driver()
        val you = d.activePlayer!!
        val spell = d.putCardInHand(you, "Basic-Fed Saurian")
        val b = d.putPermanentOnBattlefield(you, "Source Test Basic")
        val l = d.putPermanentOnBattlefield(you, "Source Test Land")
        tap(d, you, l, land)
        d.submit(CastSpell(you, spell, paymentStrategy = PaymentStrategy.FromPool)).error shouldNotBe null
        d.stackSize shouldBe 0

        tap(d, you, b, basic)
        d.submit(CastSpell(you, spell, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.stackSize shouldBe 1
        pool(d, you).green shouldBe 1
        pool(d, you).manaUnits.map { it.source.sourceId } shouldBe listOf(l)
    }
})
