package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Whenever a [source] deals damage to this creature" (Tephraderm, Archfiend of Spite) judges a
 * source that has left its zone as it last existed there (CR 603.10, 608.2h), and the trigger
 * belongs to whoever controlled the damaged creature (CR 603.3a), not to its owner.
 */
class DamagedBySourceLastKnownTest : FunSpec({

    // Each trigger gains a different power of ten, so a life total spells out which ones fired.
    fun ledger(name: String, toughness: Int) = card(name) {
        manaCost = "{0}"
        typeLine = "Creature — Wall"
        power = 2
        this.toughness = toughness
        triggeredAbility {
            trigger = Triggers.self.isDealtDamage()
            effect = Effects.GainLife(ANY)
        }
        triggeredAbility {
            trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Creature)
            effect = Effects.GainLife(CREATURE)
        }
        triggeredAbility {
            trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.InstantOrSorcery)
            effect = Effects.GainLife(SPELL)
        }
        triggeredAbility {
            trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Any.opponentControls())
            effect = Effects.GainLife(OPPONENT)
        }
    }
    val sturdy = ledger("Sturdy Ledger", 8)
    val brittle = ledger("Brittle Ledger", 1)
    val bear = card("Plain Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }
    val animate = card("Animate Ground") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.AnimateLand(target(TargetFilter.Land), power = 2, toughness = 2) }
    }
    val makeToken = card("Make Soldier") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            effect = Effects.CreateToken(2, 2, setOf(Color.WHITE), setOf("Soldier"), keywords = setOf(Keyword.HASTE))
        }
    }
    val steal = card("Steal Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t) then Effects.GrantKeyword(Keyword.HASTE, t)
        }
    }
    val copyToken = card("Copy As Token") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.CreateTokenCopyOfTarget(target(TargetFilter.Creature)) }
    }
    val mimic = card("Plain Mimic") {
        manaCost = "{0}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 1
        replacementEffect(EntersAsCopy(optional = false))
    }
    val silence = card("Strip Abilities") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.RemoveAllAbilities(target(TargetFilter.Creature)) }
    }
    val fanatic = card("Plain Fanatic") {
        manaCost = "{0}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.SacrificeSelf
            effect = Effects.DealDamage(1, target(Targets.Any))
        }
    }
    val storyBear = card("Story Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        adventure("Bear Bite") {
            manaCost = "{0}"
            typeLine = "Instant — Adventure"
            oracleText = "Bear Bite deals 1 damage to any target."
            spell { effect = Effects.DealDamage(1, target(Targets.Any)) }
        }
    }

    fun driver() = GameTestDriver().also { d ->
        d.registerCards(
            TestCards.all + listOf(sturdy, brittle, bear, animate, makeToken, steal, copyToken, mimic, silence, fanatic, storyBear)
        )
        d.initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (stackSize > 0 && pendingDecision == null && guard++ < 20) bothPass()
        pendingDecision shouldBe null
        stackSize shouldBe 0
    }

    fun GameTestDriver.cast(name: String, target: EntityId? = null) {
        castSpell(player1, putCardInHand(player1, name), listOfNotNull(target)).error shouldBe null
        resolveAll()
    }

    /** player1's [attacker] fights player2's [blocker]; [dies] is the one that must not survive. */
    fun GameTestDriver.fight(attacker: EntityId, blocker: EntityId, dies: EntityId?) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), player2).error shouldBe null
        bothPass()
        declareBlockers(player2, mapOf(blocker to listOf(attacker))).error shouldBe null
        passPriorityUntil(Step.POSTCOMBAT_MAIN)
        for (id in listOf(attacker, blocker)) (id in state.getBattlefield()) shouldBe (id != dies)
    }

    test("an animated land that died in the same combat was still a creature") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player2, sturdy.name)
        val land = d.putLandOnBattlefield(d.player1, "Plains")
        d.removeSummoningSickness(land)
        d.cast(animate.name, land)
        d.fight(land, ledger, dies = land)
        d.getLifeTotal(d.player2) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a token that has ceased to exist still counts as a creature an opponent controlled") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player2, sturdy.name)
        d.cast(makeToken.name)
        val token = d.getCreatures(d.player1).single()
        d.fight(token, ledger, dies = token)
        d.getLifeTotal(d.player2) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a stolen attacker that died is judged by its controller, not its owner") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player2, sturdy.name)
        val stolen = d.putCreatureOnBattlefield(d.player2, bear.name)
        d.cast(steal.name, stolen)
        d.fight(stolen, ledger, dies = stolen)
        d.getLifeTotal(d.player2) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a creature its own controller sacrificed for the damage is a creature, but not an opponent's") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player1, sturdy.name)
        val source = d.putCreatureOnBattlefield(d.player1, fanatic.name)
        d.submit(ActivateAbility(d.player1, source, fanatic.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Permanent(ledger)))).error shouldBe null
        d.resolveAll()
        d.getLifeTotal(d.player1) shouldBe 20 + ANY + CREATURE
    }

    test("an Adventure that dealt the damage was a spell, though its card in exile is a creature card") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player2, sturdy.name)
        d.submit(CastSpell(d.player1, d.putCardInHand(d.player1, storyBear.name), faceIndex = 0,
            targets = listOf(ChosenTarget.Permanent(ledger)))).error shouldBe null
        d.resolveAll()
        d.getLifeTotal(d.player2) shouldBe 20 + ANY + SPELL + OPPONENT
    }

    test("a source still on the battlefield is read live") {
        val d = driver()
        val ledger = d.putCreatureOnBattlefield(d.player2, brittle.name)
        val attacker = d.putCreatureOnBattlefield(d.player1, sturdy.name)
        d.removeSummoningSickness(attacker)
        d.fight(attacker, ledger, dies = ledger)
        d.getLifeTotal(d.player2) shouldBe 20 + ANY + CREATURE + OPPONENT
        d.getLifeTotal(d.player1) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a token copy killed by the damage still triggers, though it has ceased to exist") {
        val d = driver()
        val original = d.putCreatureOnBattlefield(d.player1, brittle.name)
        d.cast(copyToken.name, original)
        val token = d.getCreatures(d.player1).single { it != original }
        d.removeSummoningSickness(token)
        d.fight(token, d.putCreatureOnBattlefield(d.player2, "Centaur Courser"), dies = token)
        d.getLifeTotal(d.player1) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a card that was a copy as it died triggers with the copied abilities") {
        val d = driver()
        val original = d.putCreatureOnBattlefield(d.player1, brittle.name)
        val copy = d.putCardInHand(d.player1, mimic.name)
        d.castSpell(d.player1, copy).error shouldBe null
        d.bothPass()
        d.submitCardSelection(d.player1, listOf(original)).error shouldBe null
        d.resolveAll()
        d.removeSummoningSickness(copy)
        d.fight(copy, d.putCreatureOnBattlefield(d.player2, "Centaur Courser"), dies = copy)
        d.getLifeTotal(d.player1) shouldBe 20 + ANY + CREATURE + OPPONENT
    }

    test("a creature that had lost its abilities doesn't trigger as it dies") {
        val d = driver()
        val attacker = d.putCreatureOnBattlefield(d.player1, brittle.name)
        d.removeSummoningSickness(attacker)
        d.cast(silence.name, attacker)
        d.fight(attacker, d.putCreatureOnBattlefield(d.player2, "Centaur Courser"), dies = attacker)
        d.getLifeTotal(d.player1) shouldBe 20
    }

    for (stolenLedger in listOf(sturdy, brittle)) {
        test("a stolen ${stolenLedger.name} triggers for the player who controls it") {
            val d = driver()
            val ledger = d.putCreatureOnBattlefield(d.player2, stolenLedger.name)
            val blocker = d.putCreatureOnBattlefield(d.player2, bear.name)
            d.cast(steal.name, ledger)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(d.player1, listOf(ledger), d.player2).error shouldBe null
            d.bothPass()
            d.declareBlockers(d.player2, mapOf(blocker to listOf(ledger))).error shouldBe null
            d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
            (ledger in d.state.getBattlefield()) shouldBe (stolenLedger == sturdy)
            d.getLifeTotal(d.player1) shouldBe 20 + ANY + CREATURE + OPPONENT
            d.getLifeTotal(d.player2) shouldBe 20
        }
    }
})

private const val ANY = 1
private const val CREATURE = 100
private const val SPELL = 1000
private const val OPPONENT = 10000
