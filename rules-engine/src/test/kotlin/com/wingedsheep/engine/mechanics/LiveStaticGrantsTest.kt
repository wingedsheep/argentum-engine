package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * A static ability a resolved effect gave a permanent is lost to a later "loses all abilities" and
 * kept after an earlier one (CR 613.7). What an effect only states about the permanent ("can't be
 * blocked by more than one creature this turn") is no ability of it (CR 113.12), so no removal ends
 * it. Every point-of-use reader asks `ProjectedState.liveStaticGrants`.
 */
class LiveStaticGrantsTest : FunSpec({
    val mute = card("Live Mute") {
        typeLine = "Enchantment"
        oracleText = "All creatures lose all abilities."
        staticAbility { ability = LoseAllAbilities(GroupFilter(Filters.Creature)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + mute)
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.run(effect: Effect, on: EntityId? = null) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = on, controllerId = activePlayer!!, targets = listOfNotNull(on).map { ChosenTarget.Permanent(it) })
        )
        result.error shouldBe null
        replaceState(result.state)
    }
    val it0 = EffectTarget.ContextTarget(0)
    fun GameTestDriver.mine(name: String) = putPermanentOnBattlefield(activePlayer!!, name)
    fun GameTestDriver.bears() = mine("Grizzly Bears").also(::removeSummoningSickness)
    fun GameTestDriver.give(ability: StaticAbility, to: EntityId, gains: Boolean = true) =
        run(Effects.GrantStaticAbility(ability, it0, Duration.EndOfTurn, gainsAbility = gains), to)

    /** Grants [ability] to a fresh Bears, with the removal arriving [removal]: "before", "after" or "never". */
    fun GameTestDriver.arranged(ability: StaticAbility, gains: Boolean, removal: String): EntityId {
        val bears = bears()
        if (removal == "before") mine(mute.name)
        give(ability, bears, gains)
        if (removal == "after") mine(mute.name)
        return bears
    }

    fun forEachCase(check: (gains: Boolean, removal: String, works: Boolean) -> Unit) {
        for (gains in listOf(true, false)) for (removal in listOf("never", "before", "after")) {
            withClue("gains the ability: $gains, removal: $removal") {
                check(gains, removal, !(gains && removal == "after"))
            }
        }
    }

    test("can't be blocked by more than one creature") {
        forEachCase { gains, removal, works ->
            val d = driver(); val me = d.activePlayer!!; val opponent = d.getOpponent(me)
            val attacker = d.arranged(CantBeBlockedByMoreThan(1), gains, removal)
            val blockers = List(2) { d.putCreatureOnBattlefield(opponent, "Grizzly Bears") }
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            (d.declareBlockers(opponent, blockers.associateWith { listOf(attacker) }).error != null) shouldBe works
        }
    }

    test("can't be blocked by creatures matching a filter") {
        forEachCase { gains, removal, works ->
            val d = driver(); val me = d.activePlayer!!; val opponent = d.getOpponent(me)
            val attacker = d.arranged(CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2)), gains, removal)
            val blocker = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            d.declareAttackers(me, listOf(attacker), opponent).error shouldBe null
            d.passPriorityUntil(Step.DECLARE_BLOCKERS)
            (d.declareBlockers(opponent, mapOf(blocker to listOf(attacker))).error != null) shouldBe works
        }
    }

    test("attacks each combat if able") {
        forEachCase { gains, removal, works ->
            val d = driver(); val me = d.activePlayer!!
            d.arranged(MustAttack(), gains, removal)
            d.passPriorityUntil(Step.DECLARE_ATTACKERS)
            (d.declareAttackers(me, emptyList(), d.getOpponent(me)).error != null) shouldBe works
        }
    }

    test("can't block, which the layers carry") {
        forEachCase { gains, removal, works ->
            val d = driver()
            val bears = d.arranged(CantBlock(), gains, removal)
            d.state.projectedState.cantBlock(bears) shouldBe works
        }
    }

    test("a printed combat rule is gone with the creature's abilities, whichever came first") {
        val rules = listOf(
            MustAttack() to { p: ProjectedState, id: EntityId -> p.mustAttack(id) },
            CanBlockAdditionalForCreatureGroup(1, GroupFilter.source()) to { p: ProjectedState, id: EntityId -> p.getAdditionalBlockCount(id) > 0 },
        )
        for ((rule, reads) in rules) for (removal in listOf("never", "before", "after")) {
            val holder = card("Live Holder") {
                manaCost = "{1}"; typeLine = "Creature — Human"; power = 2; toughness = 2
                staticAbility { ability = rule }
            }
            val d = driver().apply { registerCard(holder) }
            if (removal == "before") d.mine(mute.name)
            val creature = d.mine(holder.name)
            if (removal == "after") d.mine(mute.name)
            withClue("$rule, removal: $removal") {
                reads(d.state.projectedState, creature) shouldBe (removal == "never")
            }
        }
    }

    test("a grant only the store carries follows the same rule") {
        forEachCase { gains, removal, works ->
            val d = driver()
            val bears = d.arranged(CanBlockAnyNumber(), gains, removal)
            (d.state.projectedState.liveStaticGrantsOn(bears).size) shouldBe if (works) 1 else 0
        }
    }

    test("the ability is back once the removal ends") {
        val d = driver()
        val bears = d.arranged(CantBeBlockedByMoreThan(1), gains = true, removal = "never")
        val muted = d.mine(mute.name)
        d.state.projectedState.liveStaticGrantsOn(bears) shouldBe emptyList()
        d.moveToGraveyard(muted)
        d.state.projectedState.liveStaticGrantsOn(bears) shouldBe listOf(CantBeBlockedByMoreThan(1))
    }

    test("a token's own static goes with any removal and while it is face down, a gained one stays face down") {
        val own = CantBeBlockedByMoreThan(1)
        val gained = CantBeBlockedBy(GameObjectFilter.Creature.powerAtMost(2))
        val d = driver()
        val before = d.state.getBattlefield().toSet()
        d.run(Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Rogue"), staticAbilities = listOf(own)))
        val token = (d.state.getBattlefield() - before).single()
        d.give(gained, token)
        d.state.projectedState.liveStaticGrantsOn(token) shouldBe listOf(own, gained)
        val faceUp = d.state
        d.replaceState(faceUp.updateEntity(token) { it.with(FaceDownComponent) })
        d.state.projectedState.liveStaticGrantsOn(token) shouldBe listOf(gained)
        d.replaceState(faceUp)
        d.run(Effects.RemoveAllAbilities(it0, Duration.EndOfTurn), token)
        d.state.projectedState.liveStaticGrantsOn(token) shouldBe emptyList()
    }

    test("a grant whose duration has just failed is not live, before state-based actions prune it") {
        val d = driver()
        val bears = d.bears()
        d.tapPermanent(bears)
        d.run(Effects.GrantStaticAbility(CantBeBlockedByMoreThan(1), it0, Duration.WhileAffectedTapped), bears)
        d.state.projectedState.liveStaticGrantsOn(bears).size shouldBe 1
        d.untapPermanent(bears)
        d.state.grantedStaticAbilities.size shouldBe 1
        d.state.projectedState.liveStaticGrantsOn(bears) shouldBe emptyList()
    }

    test("a mana bonus a permanent gained is counted once by the auto-payer, and is lost with its abilities") {
        val bonus = AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.Land.youControl(), color = Color.RED)
        for (removal in listOf("never", "after")) {
            val d = driver(); val me = d.activePlayer!!
            d.mine("Forest")
            d.arranged(bonus, gains = true, removal = removal)
            val red = com.wingedsheep.sdk.core.ManaCost.parse("{R}{R}")
            withClue(removal) {
                d.services.manaSolver.canPay(d.state, me, com.wingedsheep.sdk.core.ManaCost.parse("{R}{G}")) shouldBe (removal == "never")
                d.services.manaSolver.canPay(d.state, me, red) shouldBe false
                d.services.manaSolver.canPay(d.state, me, com.wingedsheep.sdk.core.ManaCost.parse("{2}{G}")) shouldBe false
            }
        }
    }

    test("a rule a player holds is nobody's ability") {
        val d = driver(); val me = d.activePlayer!!
        d.run(Effects.GrantStaticAbility(CanBlockAnyNumber(), EffectTarget.Controller))
        d.mine(mute.name)
        d.state.projectedState.liveStaticGrantsOn(me).size shouldNotBe 0
    }
})
