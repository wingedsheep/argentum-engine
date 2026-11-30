package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.combat.MustAttackGroupExecutor
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain

/**
 * [MustAttackGroupEffect] naming its source as the defender ([MustAttackDefender.Source]) for
 * [Duration.DuringAffectedPlayersNextTurn] — Gideon Jura's "+2: During target opponent's next turn,
 * creatures that player controls attack Gideon Jura if able."
 *
 * Pinned from Gideon Jura's rulings and CR 508.1d / 611.2c:
 *  - dormant for the rest of the turn it resolves on; binds every combat of that player's next
 *    turn, and is gone once that turn ends;
 *  - reaches creatures that player gains after it resolved;
 *  - only an attack on the source obeys it; with the source gone, a creature is under no
 *    requirement at all.
 */
class MustAttackSourceNextTurnTest : FunSpec({

    val bear = card("Test Jura Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    val walker = card("Test Jura Walker") {
        manaCost = "{3}{W}{W}"
        typeLine = "Legendary Planeswalker — Gideon"
        startingLoyalty = 6
    }

    fun effectOn(player: EntityId) = MustAttackGroupEffect(
        GroupFilter(Filters.Creature.withControllerPredicate(
            ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.SpecificEntity(player))
        )),
        MustAttackDefender.Source,
        Duration.DuringAffectedPlayersNextTurn
    )

    /** Two players; P1 takes the first turn and resolves the effect during it. */
    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(bear, walker))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.readyBear(owner: EntityId): EntityId =
        putCreatureOnBattlefield(owner, "Test Jura Bear").also { removeSummoningSickness(it) }

    fun GameTestDriver.putWalker(): EntityId = putPermanentOnBattlefield(player1, "Test Jura Walker").also { id ->
        replaceState(state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 6)) })
    }

    fun GameTestDriver.apply(source: EntityId) {
        val result = MustAttackGroupExecutor(PredicateEvaluator(cardRegistry = null).amounts)
            .execute(state, effectOn(player2), EffectContext(sourceId = source, controllerId = player1))
        replaceState(result.state)
    }

    test("dormant on the turn it resolves, then binds that player's creatures — including later ones — to the source") {
        val d = driver()
        val gideon = d.putWalker()
        val early = d.readyBear(d.player2)
        val mine = d.readyBear(d.player1)
        d.apply(gideon)

        d.state.projectedState.mustAttackDefenders(early).shouldBeEmpty()
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, mapOf(mine to d.player2)).error shouldBe null

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        val later = d.readyBear(d.player2)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)

        d.declareAttackers(d.player2, emptyMap()).error shouldNotBe null
        d.declareAttackers(d.player2, mapOf(early to gideon, later to d.player1)).error shouldNotBe null
        d.declareAttackers(d.player2, mapOf(early to gideon, later to gideon)).error shouldBe null
    }

    test("ends with that player's turn") {
        val d = driver()
        val gideon = d.putWalker()
        val theirs = d.readyBear(d.player2)
        d.apply(gideon)

        d.passPriorityUntil(Step.UPKEEP, d.player2)
        d.state.floatingEffects.size shouldBe 1
        d.state.projectedState.mustAttackDefenders(theirs).size shouldBe 1
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)
        d.declareAttackers(d.player2, mapOf(theirs to gideon)).error shouldBe null
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.state.floatingEffects.shouldBeEmpty()
        d.state.projectedState.mustAttackDefenders(theirs).shouldBeEmpty()
    }

    test("with the source gone, a creature is under no requirement at all") {
        val d = driver()
        val gideon = d.putWalker()
        val theirs = d.readyBear(d.player2)
        d.apply(gideon)
        d.moveToGraveyard(gideon)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)
        d.declareAttackers(d.player2, emptyMap()).error shouldBe null
    }

    test("a source already off the battlefield creates no effect") {
        val d = driver()
        val gideon = d.putWalker()
        d.moveToGraveyard(gideon)
        d.apply(gideon)
        d.state.floatingEffects.shouldBeEmpty()
    }

    test("each bound creature shows a badge naming the source") {
        val d = driver()
        val gideon = d.putWalker()
        val theirs = d.readyBear(d.player2)
        d.apply(gideon)
        d.passPriorityUntil(Step.UPKEEP, d.player2)

        val view = ClientStateTransformer(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = d.cardRegistry))
            .transform(d.state, d.player2)
        val badge = view.cards.getValue(theirs).activeEffects.single { it.effectId.startsWith("must_attack_group") }
        badge.description shouldBe "This creature attacks Test Jura Walker if able (until end of turn)"

        d.moveToGraveyard(gideon)
        val after = ClientStateTransformer(d.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = d.cardRegistry))
            .transform(d.state, d.player2)
        after.cards.getValue(theirs).activeEffects.none { it.effectId.startsWith("must_attack_group") } shouldBe true
    }

    test("the window needs a filter naming one player, and the printed static can't name its source") {
        shouldThrow<IllegalArgumentException> {
            MustAttackGroupEffect(GroupFilter.AllCreaturesOpponentsControl, MustAttackDefender.Source, Duration.DuringAffectedPlayersNextTurn)
        }
        shouldThrow<IllegalArgumentException> {
            MustAttackGroupEffect(
                GroupFilter(Filters.Creature.withControllerPredicate(
                    ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.PlayerRef(Player.You))
                )),
                MustAttackDefender.Source,
                Duration.DuringAffectedPlayersNextTurn
            )
        }
        shouldThrow<IllegalArgumentException> { MustAttack(GroupFilter.AllCreatures, MustAttackDefender.Source) }
    }
})
