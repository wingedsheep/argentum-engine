package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.DamageCantBePrevented
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * [ReplaceDamageWith] — "if [damage] would be dealt, [effect] instead" (CR 614.1a). The damage
 * is never dealt and the effect runs as the rest of the same replacement, reading "that many" from
 * [DynamicAmounts.wouldBeDamage]. Two shapes:
 *
 * - Undead Alchemist's: the damaged player mills that many (`Player.TriggeringPlayer`).
 * - Dralnu, Lich Lord's: damage to the host makes its controller sacrifice that many permanents —
 *   a rest that asks a question, from both the spell path and the combat damage step.
 */
class ReplaceDamageWithTest : FunSpec({

    val millInstead = ReplaceDamageWith(
        replacementEffect = Patterns.Library.mill(DynamicAmounts.wouldBeDamage(), EffectTarget.PlayerRef(Player.TriggeringPlayer)),
        appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer),
    )
    val millHost = card("Test Mill Instead") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        replacementEffect(millInstead)
    }
    val leyline = card("Test Unpreventable") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        replacementEffect(DamageCantBePrevented())
    }
    val lich = card("Test Lich") {
        manaCost = "{0}"
        typeLine = "Creature — Zombie Wizard"
        power = 3
        toughness = 3
        replacementEffect(ReplaceDamageWith(
            Effects.Sacrifice(GameObjectFilter.Permanent, DynamicAmounts.wouldBeDamage(), EffectTarget.Controller)
        ))
    }
    val fangs = card("Test Lifelink Deathtouch") {
        manaCost = "{0}"
        typeLine = "Creature — Snake"
        power = 2
        toughness = 2
        keywords(Keyword.LIFELINK, Keyword.DEATHTOUCH)
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(millHost, leyline, lich, fangs))
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.bolt(target: EntityId) {
        giveMana(player1, Color.RED)
        castSpell(player1, putCardInHand(player1, "Lightning Bolt"), listOf(target)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.damageOn(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    test("description reads as an instead effect") {
        millInstead.description.contains(", instead ") shouldBe true
    }

    test("damage to a player is replaced: no life lost, the damaged player mills that many, not the controller") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Test Mill Instead")
        val ownLibrary = d.state.getLibrary(d.player1).size
        d.bolt(d.player2)

        d.assertLifeTotal(d.player2, 20)
        d.getGraveyard(d.player2).size shouldBe 3
        d.state.getLibrary(d.player1).size shouldBe ownLibrary
    }

    test("not prevention: damage that can't be prevented is still replaced") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Test Mill Instead")
        d.putPermanentOnBattlefield(d.player1, "Test Unpreventable")
        d.bolt(d.player2)

        d.assertLifeTotal(d.player2, 20)
        d.getGraveyard(d.player2).size shouldBe 3
    }

    test("damage the pattern doesn't match is dealt normally") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Test Mill Instead")
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        d.bolt(bears)

        d.findPermanent(d.player2, "Grizzly Bears") shouldBe null
        d.getGraveyardCardNames(d.player2) shouldBe listOf("Grizzly Bears")
    }

    test("damage to the host makes its controller sacrifice that many permanents instead; the host takes none") {
        val d = driver()
        val host = d.putPermanentOnBattlefield(d.player2, "Test Lich")
        val bears = List(2) { d.putPermanentOnBattlefield(d.player2, "Grizzly Bears") }
        val lands = List(2) { d.putPermanentOnBattlefield(d.player2, "Mountain") }
        d.bolt(host)

        val decision = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe d.player2
        decision.options shouldContainExactlyInAnyOrder listOf(host) + bears + lands
        d.submitCardSelection(d.player2, bears + lands.first()).error shouldBe null

        d.pendingDecision shouldBe null
        d.findPermanent(d.player2, "Test Lich") shouldBe host
        d.damageOn(host) shouldBe 0
        d.findPermanent(d.player2, "Grizzly Bears") shouldBe null
        d.getGraveyardCardNames(d.player2) shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Grizzly Bears", "Mountain")
        d.assertLifeTotal(d.player2, 20)
    }

    test("the host may be one of the permanents sacrificed") {
        val d = driver()
        val host = d.putPermanentOnBattlefield(d.player2, "Test Lich")
        val lands = List(3) { d.putPermanentOnBattlefield(d.player2, "Mountain") }
        d.bolt(host)

        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.submitCardSelection(d.player2, listOf(host) + lands.take(2)).error shouldBe null

        d.findPermanent(d.player2, "Test Lich") shouldBe null
        d.getGraveyardCardNames(d.player2) shouldContainExactlyInAnyOrder listOf("Test Lich", "Mountain", "Mountain")
    }

    test("more damage than permanents: every permanent is sacrificed, with no question") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, "Test Lich")
        d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        d.bolt(d.findPermanent(d.player2, "Test Lich")!!)

        d.pendingDecision shouldBe null
        d.getGraveyardCardNames(d.player2) shouldContainExactlyInAnyOrder listOf("Test Lich", "Grizzly Bears")
    }

    test("combat damage: no lifelink gain and no deathtouch kill, and the sacrifice is asked in the damage step") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, "Test Lifelink Deathtouch")
        d.removeSummoningSickness(attacker)
        val host = d.putPermanentOnBattlefield(d.player2, "Test Lich")
        val lands = List(3) { d.putPermanentOnBattlefield(d.player2, "Mountain") }

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(host to listOf(attacker))).error shouldBe null
        d.bothPass()
        d.autoSubmitCombatDeclarationIfNeeded()

        val decision = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe d.player2
        d.submitCardSelection(d.player2, lands.take(2)).error shouldBe null

        d.findPermanent(d.player2, "Test Lich") shouldBe host
        d.damageOn(host) shouldBe 0
        d.findPermanent(d.player1, "Test Lifelink Deathtouch") shouldBe null
        d.assertLifeTotal(d.player1, 20)
        d.getGraveyardCardNames(d.player2) shouldContainExactlyInAnyOrder listOf("Mountain", "Mountain")
        d.findPermanent(d.player2, "Mountain") shouldNotBe null
    }

    test("double-blocked: each blocker's damage is its own sacrifice, asked even after the host is gone") {
        val d = driver()
        val host = d.putCreatureOnBattlefield(d.player1, "Test Lich")
        d.removeSummoningSickness(host)
        val lands = List(5) { d.putPermanentOnBattlefield(d.player1, "Mountain") }
        val blockers = List(2) { d.putCreatureOnBattlefield(d.player2, "Grizzly Bears") }

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(host), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, blockers.associateWith { listOf(host) }).error shouldBe null
        d.bothPass()
        d.autoSubmitCombatDeclarationIfNeeded()
        if (d.pendingDecision is CombatResolutionDecision) d.confirmCombatDamage().error shouldBe null

        // First Bears' 2 damage: sacrifice two, the host among them.
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe d.player1
        d.submitCardSelection(d.player1, listOf(host, lands[0])).error shouldBe null
        // Second Bears' 2 damage is still replaced: two more, though the host has left.
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe d.player1
        d.submitCardSelection(d.player1, lands.subList(1, 3)).error shouldBe null

        d.pendingDecision shouldBe null
        d.findPermanent(d.player1, "Test Lich") shouldBe null
        d.getGraveyardCardNames(d.player1) shouldContainExactlyInAnyOrder listOf("Test Lich", "Mountain", "Mountain", "Mountain")
        d.state.getBattlefield().count { it in lands } shouldBe 2
    }
})
