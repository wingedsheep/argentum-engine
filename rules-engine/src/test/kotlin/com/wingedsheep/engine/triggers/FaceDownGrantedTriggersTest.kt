package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.FACE_DOWN_DISPLAY_NAME
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Being face down takes a permanent's printed abilities (CR 708.2), not the ones an effect gave it:
 * a granted "whenever this creature attacks / deals combat damage / is dealt damage" still triggers.
 * The printed ones don't, and neither do those of a creature that lost all abilities, whichever
 * detector would have read them.
 */
class FaceDownGrantedTriggersTest : FunSpec({
    val mute = card("Face Mute") {
        typeLine = "Enchantment"
        oracleText = "All creatures lose all abilities."
        staticAbility { ability = LoseAllAbilities(GroupFilter(Filters.Creature)) }
    }
    val specs: Map<String, TriggerSpec> = mapOf(
        "attacks" to Triggers.self.attacks(),
        "deals combat damage" to Triggers.self.dealsCombatDamage(),
        "is dealt damage" to Triggers.self.isDealtDamage(),
        "is sacrificed" to Triggers.self.isSacrificed(),
        "dies" to Triggers.self.dies(),
    )
    fun printedName(event: String) = "Face Printed $event"
    val printed = specs.map { (event, spec) ->
        card(printedName(event)) {
            manaCost = "{1}"; typeLine = "Creature — Human"; power = 2; toughness = 2
            triggeredAbility { trigger = spec; effect = Effects.GainLife(5) }
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + printed + mute)
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.run(effect: Effect, on: EntityId) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = on, controllerId = activePlayer!!, targets = listOf(ChosenTarget.Permanent(on)))
        )
        result.error shouldBe null
        replaceState(result.state)
    }
    val it0 = EffectTarget.ContextTarget(0)
    val sacrifice = card("Face Altar") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { val t = target(TargetFilter.Creature); effect = Effects.SacrificeTarget(t) }
    }

    /** Makes [event] happen to [creature] and resolves everything; the life its controller gained from it. */
    fun GameTestDriver.lifeFrom(event: String, creature: EntityId): Int {
        val me = activePlayer!!
        val opponent = getOpponent(me)
        val life = getLifeTotal(me)
        when (event) {
            "attacks", "deals combat damage" -> {
                passPriorityUntil(Step.DECLARE_ATTACKERS)
                declareAttackers(me, listOf(creature), opponent).error shouldBe null
                passPriorityUntil(Step.POSTCOMBAT_MAIN)
            }
            "is sacrificed" ->
                castSpell(me, putCardInHand(me, sacrifice.name), listOf(creature)).error shouldBe null
            else -> {
                giveMana(me, Color.RED, 1)
                castSpell(me, putCardInHand(me, "Lightning Bolt"), listOf(creature)).error shouldBe null
            }
        }
        var guard = 0
        while (stackSize > 0 && guard++ < 10) {
            state.getTopOfStack()?.let { state.getEntity(it)?.get<TriggeredAbilityOnStackComponent>() }?.let {
                if (state.getEntity(creature)?.has<FaceDownComponent>() == true) it.sourceName shouldBe FACE_DOWN_DISPLAY_NAME
            }
            bothPass()
        }
        return getLifeTotal(me) - life
    }

    for ((event, spec) in specs) {
        test("$event: a face-down creature's granted trigger fires, unless a later removal took it") {
            for (removedLater in listOf(false, true)) {
                val d = driver().apply { registerCard(sacrifice) }
                val bears = d.putCreatureOnBattlefield(d.activePlayer!!, "Grizzly Bears").also(d::removeSummoningSickness)
                d.replaceState(d.state.updateEntity(bears) { it.with(FaceDownComponent) })
                d.run(Effects.GrantTriggeredAbility(
                    TriggeredAbility.create(id = AbilityId("face-$event"), trigger = spec, effect = Effects.GainLife(5)),
                    it0, Duration.Permanent), bears)
                if (removedLater) d.putPermanentOnBattlefield(d.activePlayer!!, mute.name)
                withClue("removed later: $removedLater") { d.lifeFrom(event, bears) shouldBe if (removedLater) 0 else 5 }
            }
        }

        test("$event: a printed trigger fires face up only, and not after an ability loss") {
            for (case in listOf("face up", "face down", "lost abilities")) {
                val d = driver().apply { registerCard(sacrifice) }
                val creature = d.putCreatureOnBattlefield(d.activePlayer!!, printedName(event)).also(d::removeSummoningSickness)
                if (case == "face down") d.replaceState(d.state.updateEntity(creature) { it.with(FaceDownComponent) })
                if (case == "lost abilities") d.putPermanentOnBattlefield(d.activePlayer!!, mute.name)
                withClue(case) { d.lifeFrom(event, creature) shouldBe if (case == "face up") 5 else 0 }
            }
        }
    }

    test("a trigger a token copy was made with is its own: silent face down, back face up") {
        for (faceDown in listOf(true, false)) {
            val d = driver()
            val me = d.activePlayer!!
            val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
            val before = d.state.getBattlefield().toSet()
            d.run(Effects.CreateTokenCopyOfTarget(it0, triggeredAbilities = listOf(
                TriggeredAbility.create(id = AbilityId("face-copy"), trigger = Triggers.self.attacks(), effect = Effects.GainLife(5)))), bears)
            val token = (d.state.getBattlefield() - before).single().also(d::removeSummoningSickness)
            d.replaceState(d.state.updateEntity(token) { it.with(FaceDownComponent) })
            if (!faceDown) d.replaceState(d.state.updateEntity(token) { it.without<FaceDownComponent>() })
            withClue("face down: $faceDown") { d.lifeFrom("attacks", token) shouldBe if (faceDown) 0 else 5 }
        }
    }
})
