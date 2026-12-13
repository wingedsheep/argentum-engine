package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Whenever a source of the chosen color deals damage to you": the source's colors are the ones it
 * had as it dealt the damage, also when it has left its zone before the trigger is checked
 * (CR 603.10, 608.2h).
 */
class ChosenColorDamageSourceTest : FunSpec({

    // Gains its controller 100 for each matching source, so the damage itself can't be confused with it.
    val circle = card("Chosen Color Circle") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.isDealtDamage(GameObjectFilter.Any.sharingChosenColorWithSource())
            effect = Effects.GainLife(100)
        }
    }
    val ownSources = card("Own Source Watcher") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(
                com.wingedsheep.sdk.scripting.events.Recipient.Opponent
            )
            effect = Effects.GainLife(1000)
        }
    }
    val trampler = card("Red Trampler") {
        manaCost = "{R}"
        typeLine = "Creature — Beast"
        power = 5
        toughness = 2
        keywords(Keyword.TRAMPLE)
    }
    val wall = card("Spiked Wall") {
        manaCost = "{2}"
        typeLine = "Creature — Wall"
        power = 2
        toughness = 2
    }
    val fanatic = card("Red Fanatic") {
        manaCost = "{R}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.SacrificeSelf
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }
    val soul = card("Red Soul") {
        manaCost = "{R}"
        typeLine = "Creature — Avatar"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.ExileSelf
            activateFromZone = Zone.GRAVEYARD
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }
    val paintBlack = card("Paint It Black") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.ChangeColor(target(TargetFilter.Creature), setOf(Color.BLACK)) }
    }
    val copier = card("Plain Copier") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.CopyTargetSpell(target(TargetFilter.SpellOnStack), mayChooseNewTargets = false) }
    }
    val split = card("Scorch // Sprout") {
        layout = CardLayout.SPLIT
        face("Scorch") {
            manaCost = "{R}"
            typeLine = "Sorcery"
            oracleText = "Scorch deals 2 damage to any target."
            spell { effect = Effects.DealDamage(2, target(Targets.Any)) }
        }
        face("Sprout") {
            manaCost = "{G}"
            typeLine = "Sorcery"
            oracleText = "You gain 1 life."
            spell { effect = Effects.GainLife(1) }
        }
    }

    /** player1 is active; player2 has the Circle, with [chosen] recorded as its color choice. */
    fun driver(vararg chosen: Color) = GameTestDriver().also { d ->
        d.registerCards(TestCards.all + listOf(circle, ownSources, trampler, wall, fanatic, soul, paintBlack, copier, split))
        d.initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val id = d.putPermanentOnBattlefield(d.player2, circle.name)
        d.addComponent(id, CastChoicesComponent(chosen = mapOf(
            ChoiceSlot.COLOR to (chosen.singleOrNull()?.let { ChoiceValue.ColorChoice(it) }
                ?: ChoiceValue.ColorsChoice(chosen.toList()))
        )))
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (stackSize > 0 && pendingDecision == null && guard++ < 20) bothPass()
        pendingDecision shouldBe null
    }

    fun GameTestDriver.paint(creature: EntityId) {
        castSpell(player1, putCardInHand(player1, paintBlack.name), listOf(creature)).error shouldBe null
        resolveAll()
    }

    /** The trampler trades with its blocker and tramples 3 over to player2. */
    fun GameTestDriver.trade(painted: Boolean = false) {
        val attacker = putCreatureOnBattlefield(player1, trampler.name)
        removeSummoningSickness(attacker)
        val blocker = putCreatureOnBattlefield(player2, wall.name)
        if (painted) paint(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), player2).error shouldBe null
        bothPass()
        declareBlockers(player2, mapOf(blocker to listOf(attacker))).error shouldBe null
        passPriorityUntil(Step.POSTCOMBAT_MAIN)
        (attacker in state.getBattlefield()) shouldBe false
    }

    fun GameTestDriver.sacrificeFanatic(painted: Boolean) {
        val source = putCreatureOnBattlefield(player1, fanatic.name)
        if (painted) paint(source)
        submit(ActivateAbility(player1, source, fanatic.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Player(player2)))).error shouldBe null
        resolveAll()
    }

    test("a source that died in the combat where it damaged you still counts") {
        val d = driver(Color.RED)
        d.trade()
        d.getLifeTotal(d.player2) shouldBe 20 - 3 + 100
    }

    test("a dead source of another color doesn't count") {
        val d = driver(Color.GREEN)
        d.trade()
        d.getLifeTotal(d.player2) shouldBe 20 - 3
    }

    test("a dead source is read with the color it had on the battlefield, not its card's") {
        val black = driver(Color.BLACK)
        black.trade(painted = true)
        black.getLifeTotal(black.player2) shouldBe 20 - 3 + 100

        val red = driver(Color.RED)
        red.trade(painted = true)
        red.getLifeTotal(red.player2) shouldBe 20 - 3
    }

    test("a creature sacrificed for its own damage ability is read as it last existed") {
        val red = driver(Color.RED)
        red.sacrificeFanatic(painted = false)
        red.getLifeTotal(red.player2) shouldBe 20 - 1 + 100

        val black = driver(Color.BLACK)
        black.sacrificeFanatic(painted = true)
        black.getLifeTotal(black.player2) shouldBe 20 - 1 + 100

        val paintedRed = driver(Color.RED)
        paintedRed.sacrificeFanatic(painted = true)
        paintedRed.getLifeTotal(paintedRed.player2) shouldBe 20 - 1
    }

    test("a card exiled from the graveyard for its own damage ability keeps its color and its owner as controller") {
        val d = driver(Color.RED)
        d.putPermanentOnBattlefield(d.player1, ownSources.name)
        val source = d.putCardInGraveyard(d.player1, soul.name)
        d.submit(ActivateAbility(d.player1, source, soul.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Player(d.player2)))).error shouldBe null
        d.resolveAll()
        d.getLifeTotal(d.player2) shouldBe 20 - 1 + 100
        d.getLifeTotal(d.player1) shouldBe 20 + 1000
    }

    test("a spell and its copy, which has ceased to exist, are both sources of their color and controller") {
        val d = driver(Color.RED)
        d.putPermanentOnBattlefield(d.player1, ownSources.name)
        d.giveMana(d.player1, Color.RED, 1)
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.castSpellWithTargets(d.player1, bolt, listOf(ChosenTarget.Player(d.player2))).error shouldBe null
        val copy = d.putCardInHand(d.player1, copier.name)
        d.castSpellWithTargets(d.player1, copy, listOf(ChosenTarget.Spell(bolt))).error shouldBe null
        d.resolveAll()
        d.getLifeTotal(d.player2) shouldBe 20 - 6 + 200
        d.getLifeTotal(d.player1) shouldBe 20 + 2000
    }

    test("one half of a split card has only that half's colors") {
        fun scorch(chosen: Color): Int {
            val d = driver(chosen)
            d.giveMana(d.player1, Color.RED, 1)
            d.submit(CastSpell(d.player1, d.putCardInHand(d.player1, split.name), faceIndex = 0,
                targets = listOf(ChosenTarget.Player(d.player2)))).error shouldBe null
            d.resolveAll()
            return d.getLifeTotal(d.player2)
        }
        scorch(Color.RED) shouldBe 20 - 2 + 100
        scorch(Color.GREEN) shouldBe 20 - 2
    }

    test("with two colors chosen, a dead source of either one counts once") {
        val d = driver(Color.RED, Color.BLUE)
        d.trade()
        d.getLifeTotal(d.player2) shouldBe 20 - 3 + 100
    }

    test("unrecorded colors stay unknown, so a negated predicate doesn't match either") {
        val d = driver(Color.RED)
        val snapshot = captureLastKnown(d.state, d.putCreatureOnBattlefield(d.player1, trampler.name))
        val context = PredicateContext(controllerId = d.player2, sourceId = d.findPermanent(d.player2, circle.name)!!)
        fun matches(predicate: CardPredicate, colors: Set<String>?) = d.zones.predicateEvaluator.matchesSnapshot(
            d.state, snapshot.copy(colors = colors), GameObjectFilter(cardPredicates = listOf(predicate)), context)
        val predicate = CardPredicate.SharesChosenColorWithSource
        matches(predicate, setOf("RED")) shouldBe true
        matches(predicate, emptySet()) shouldBe false
        matches(CardPredicate.Not(predicate), emptySet()) shouldBe true
        matches(predicate, null) shouldBe false
        matches(CardPredicate.Not(predicate), null) shouldBe false
    }
})
