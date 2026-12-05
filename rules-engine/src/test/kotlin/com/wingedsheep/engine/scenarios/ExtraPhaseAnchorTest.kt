package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.engineSerializersModule
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.components.player.AnchoredAdditionalPhasesComponent
import com.wingedsheep.engine.state.components.player.MainPhasesEndedThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Extra phases anchored to a main phase of the turn rather than to the phase in progress
 * ([ExtraPhaseAnchor.MainPhaseOfTurn], World at War: "After the second main phase this turn,
 * there's an additional combat phase followed by an additional main phase. At the beginning of that
 * combat, untap all creatures that attacked this turn.").
 *
 * CR 500.8 adds phases directly after the *specified* phase. The pinned rulings: cast precombat the
 * phases still come after the postcombat main phase; several resolutions are cumulative, the newest
 * first; resolved after that main phase has ended, it adds nothing; every main phase after the first
 * is a postcombat main phase (CR 505.1a), so an inserted main phase can be the second one.
 */
class ExtraPhaseAnchorTest : FunSpec({

    val afterSecondMain = ExtraPhaseAnchor.MainPhaseOfTurn(2)

    val AnchoredAssault = card("Anchored Assault") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.AddCombatPhaseAfter(
                afterSecondMain,
                atBeginningOfThatCombat = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Creature.attackedThisTurn()),
                    Effects.Untap(EffectTarget.IterationEntity)
                )
            ) then Effects.AddMainPhaseAfter(afterSecondMain)
        }
    }

    val HereAssault = card("Here Assault") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell { effect = Effects.AddCombatPhase then Effects.AddMainPhase }
    }

    val ThirdMainAssault = card("Third Main Assault") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.AddCombatPhaseAfter(ExtraPhaseAnchor.MainPhaseOfTurn(3)) then
                Effects.AddMainPhaseAfter(ExtraPhaseAnchor.MainPhaseOfTurn(3))
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCards(listOf(AnchoredAssault, HereAssault, ThirdMainAssault))
        initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String) {
        val spell = putCardInHand(player1, name)
        giveMana(player1, Color.RED, 1)
        castSpell(player1, spell).error shouldBe null
        bothPass()
        state.stack.shouldBeEmpty()
    }

    /**
     * Pass through the rest of the turn, resolving whatever triggers, and list the main and
     * beginning-of-combat steps entered until the end step ("M" main, "C" combat).
     */
    fun GameTestDriver.walkToEndStep(): String = buildString {
        val turn = state.turnNumber
        var last = state.step
        var guard = 0
        while (state.step != Step.END && guard++ < 200) {
            bothPass()
            check(state.turnNumber == turn) { "walked past the end step" }
            if (state.step != last) {
                when (state.step) {
                    Step.BEGIN_COMBAT -> append("C")
                    Step.PRECOMBAT_MAIN, Step.POSTCOMBAT_MAIN -> append("M")
                    else -> {}
                }
                last = state.step
            }
        }
    }

    test("cast precombat: the natural combat and postcombat main come first, then the added combat and main") {
        val d = driver()
        d.cast("Anchored Assault")
        withClue("held, not queued after the precombat main phase") {
            val held: Component = d.state.getEntity(d.player1)!!.get<AnchoredAdditionalPhasesComponent>()!!
            val json = Json { serializersModule = engineSerializersModule }
            json.decodeFromString<Component>(json.encodeToString(held)) shouldBe held
        }
        d.walkToEndStep() shouldBe "CMCM"
    }

    test("cast in the postcombat main phase: the added phases follow it") {
        val d = driver()
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.cast("Anchored Assault")
        d.walkToEndStep() shouldBe "CM"
    }

    test("at the beginning of the added combat, every creature that attacked this turn untaps") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val bystander = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(courser)
        d.removeSummoningSickness(bystander)
        d.cast("Anchored Assault")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(courser), d.player2).error shouldBe null
        d.tapPermanent(bystander)
        withClue("the natural combat's beginning untapped nothing") { d.isTapped(courser) shouldBe true }
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.bothPass()
        withClue("into the added combat, its rider on the stack") {
            d.state.step shouldBe Step.BEGIN_COMBAT
            d.state.stack.size shouldBe 1
        }
        d.bothPass()
        d.isTapped(courser) shouldBe false
        withClue("a creature that didn't attack stays tapped") { d.isTapped(bystander) shouldBe true }
    }

    test("two resolutions are cumulative") {
        val d = driver()
        d.cast("Anchored Assault")
        d.cast("Anchored Assault")
        d.walkToEndStep() shouldBe "CMCMCM"
    }

    test("an extra main phase inserted precombat is the second main phase, so the anchor follows it") {
        val d = driver()
        d.cast("Anchored Assault")
        d.cast("Here Assault")
        // precombat main, Here's combat + main (the second main), Anchored's combat + main,
        // then the natural combat and postcombat main.
        d.walkToEndStep() shouldBe "CMCMCM"
        d.state.getEntity(d.player1)?.get<MainPhasesEndedThisTurnComponent>()?.count shouldBe 4
    }

    test("resolved after the second main phase has ended, it adds no phases") {
        val d = driver()
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.cast("Here Assault")
        d.passPriorityUntil(Step.BEGIN_COMBAT)
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN) // the third main phase
        d.cast("Anchored Assault")
        d.state.getEntity(d.player1)?.has<AnchoredAdditionalPhasesComponent>() shouldBe false
        d.walkToEndStep() shouldBe ""
    }

    test("an anchor the turn never reaches adds nothing, and is swept at end of turn") {
        val d = driver()
        d.cast("Third Main Assault")
        d.walkToEndStep() shouldBe "CM"
        d.passPriorityUntil(Step.UPKEEP)
        d.state.getEntity(d.player1)?.has<AnchoredAdditionalPhasesComponent>() shouldBe false
        d.state.getEntity(d.player1)?.has<MainPhasesEndedThisTurnComponent>() shouldBe false
    }
})
