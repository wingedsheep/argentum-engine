package com.wingedsheep.engine.targeting

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Target creature of an opponent's choice **they control**" ([TargetChooser.ControllingOpponent]).
 * With three players the opponent who chooses is limited to their own creatures, only an opponent
 * with a legal one can be picked to choose (CR 602.3a), and the target stays tied to that opponent:
 * at resolution (CR 608.2b) and when another effect changes it.
 */
class ControllingOpponentTargetTest : FunSpec({

    val assassin = card("Their Choice Assassin") {
        manaCost = "{B}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Tap
            val theirs = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
            effect = Effects.Destroy(theirs)
        }
    }
    val herald = card("Their Choice Herald") {
        manaCost = "{B}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val theirs = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
            effect = Effects.Destroy(theirs)
        }
    }
    val bend = card("Their Choice Bend") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOrAbilityOnStack.withSingleTarget())
            effect = Effects.ChangeTarget()
        }
    }

    class Table(val driver: GameTestDriver, val players: List<EntityId>) {
        val me get() = players[0]
        val left get() = players[1]
        val right get() = players[2]

        fun creature(player: EntityId, name: String = "Grizzly Bears") = driver.putCreatureOnBattlefield(player, name)

        fun activate(): EntityId {
            val source = creature(me, "Their Choice Assassin")
            driver.removeSummoningSickness(source)
            val result = driver.submit(ActivateAbility(me, source, assassin.activatedAbilities.single().id))
            result.error shouldBe null
            return source
        }

        fun pickOpponent(expected: List<String>, index: Int) {
            val choice = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            choice.playerId shouldBe me
            choice.options shouldContainExactly expected
            driver.submitDecision(me, OptionChosenResponse(choice.id, index)).error shouldBe null
        }

        fun targetQuestion(chooser: EntityId): ChooseTargetsDecision {
            val question = driver.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            question.playerId shouldBe chooser
            return question
        }

        fun resolve() {
            var guard = 0
            while (driver.stackSize > 0 && driver.pendingDecision == null && guard++ < 12) {
                driver.passPriority(driver.priorityPlayer!!)
            }
        }

        fun onBattlefield(id: EntityId) = id in driver.state.getBattlefield()
    }

    fun table(): Table {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(assassin, herald, bend))
        val players = driver.initMultiplayer(decks = List(3) { Deck.of("Forest" to 40) }, startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Table(driver, players)
    }

    test("the chosen opponent is offered only their own creatures") {
        val t = table()
        val leftBear = t.creature(t.left)
        val rightBear = t.creature(t.right)
        t.activate()
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)

        val question = t.targetQuestion(t.right)
        question.legalTargets[0]!! shouldContainExactly listOf(rightBear)
        withClue("The player answering reads it about themselves") {
            question.targetRequirements.single().description shouldBe "target creature you control"
        }
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null
        t.resolve()

        t.onBattlefield(rightBear) shouldBe false
        t.onBattlefield(leftBear) shouldBe true
    }

    test("an opponent with no legal creature can't be the one to choose") {
        val t = table()
        val rightBear = t.creature(t.right)
        t.activate()

        withClue("Player 3 is the only opponent who could choose, so nobody is asked which") {
            t.targetQuestion(t.right).legalTargets[0]!! shouldContainExactly listOf(rightBear)
        }
    }

    test("the ability can't be activated when no opponent controls a legal creature") {
        val t = table()
        val source = t.creature(t.me, "Their Choice Assassin")
        t.driver.removeSummoningSickness(source)
        t.driver.legalActions(t.me).none { (it.action as? ActivateAbility)?.sourceId == source } shouldBe true
        t.driver.submitExpectFailure(ActivateAbility(t.me, source, assassin.activatedAbilities.single().id))
        t.driver.isTapped(source) shouldBe false
    }

    test("a target that moved to another opponent's control is illegal at resolution") {
        val t = table()
        t.creature(t.left)
        val rightBear = t.creature(t.right)
        t.activate()
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null

        t.driver.replaceState(t.driver.state.updateEntity(rightBear) { it.with(ControllerComponent(t.left)) })
        t.resolve()

        withClue("Still an opponent's creature, but not the choosing opponent's") {
            t.onBattlefield(rightBear) shouldBe true
        }
    }

    test("changing the target offers only the choosing opponent's other creatures") {
        val t = table()
        t.creature(t.left)
        val rightBear = t.creature(t.right)
        val rightOther = t.creature(t.right, "Centaur Courser")
        t.activate()
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null

        withClue("The opponent only answered for the activating player, who keeps priority (CR 117.3c)") {
            t.driver.priorityPlayer shouldBe t.me
        }
        val spell = t.driver.putCardInHand(t.me, "Their Choice Bend")
        t.driver.giveMana(t.me, Color.BLUE)
        t.driver.castSpellWithTargets(t.me, spell, listOf(ChosenTarget.Spell(t.driver.getTopOfStack()!!))).error shouldBe null
        t.resolve()
        t.driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldContainExactly listOf(rightOther)
        t.driver.submitCardSelection(t.me, listOf(rightOther)).error shouldBe null
        t.resolve()

        t.onBattlefield(rightBear) shouldBe true
        t.onBattlefield(rightOther) shouldBe false
    }

    test("a triggered ability limits the choice the same way") {
        val t = table()
        t.creature(t.left)
        val rightBear = t.creature(t.right)
        val spell = t.driver.putCardInHand(t.me, "Their Choice Herald")
        t.driver.giveMana(t.me, Color.BLACK)
        t.driver.castSpell(t.me, spell).error shouldBe null
        t.resolve()
        t.pickOpponent(listOf("Player 2", "Player 3"), 1)

        val question = t.targetQuestion(t.right)
        question.legalTargets[0]!! shouldContainExactly listOf(rightBear)
        question.targetRequirements.single().description shouldBe "target creature you control"
        t.driver.submitTargetSelection(t.right, listOf(rightBear)).error shouldBe null
        t.driver.replaceState(t.driver.state.updateEntity(rightBear) { it.with(ControllerComponent(t.left)) })
        t.resolve()
        t.onBattlefield(rightBear) shouldBe true
    }

    test("a triggered ability skips an opponent with no legal creature") {
        val t = table()
        val rightBear = t.creature(t.right)
        val spell = t.driver.putCardInHand(t.me, "Their Choice Herald")
        t.driver.giveMana(t.me, Color.BLACK)
        t.driver.castSpell(t.me, spell).error shouldBe null
        t.resolve()
        t.targetQuestion(t.right).legalTargets[0]!! shouldContainExactly listOf(rightBear)
    }

    test("a teammate's creature leaves no opponent to choose") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(assassin, herald))
        val players = driver.initMultiplayer(
            decks = List(4) { Deck.of("Forest" to 40) }, teams = listOf(listOf(0, 1), listOf(2, 3))
        )
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val t = Table(driver, players)
        val teammates = t.creature(players[1])
        val source = t.creature(t.me, "Their Choice Assassin")
        driver.removeSummoningSickness(source)
        driver.legalActions(t.me).none { (it.action as? ActivateAbility)?.sourceId == source } shouldBe true

        val spell = driver.putCardInHand(t.me, "Their Choice Herald")
        driver.giveMana(t.me, Color.BLACK)
        driver.castSpell(t.me, spell).error shouldBe null
        t.resolve()
        driver.pendingDecision shouldBe null
        t.onBattlefield(teammates) shouldBe true
    }

    test("a client can't name the choosing opponent itself") {
        val t = table()
        t.creature(t.right)
        val source = t.creature(t.me, "Their Choice Assassin")
        t.driver.removeSummoningSickness(source)
        t.driver.submitExpectFailure(
            ActivateAbility(t.me, source, assassin.activatedAbilities.single().id, opponentTargetChooserId = t.right)
        ).error shouldBe "Internal resume flag cannot be set by a player"
    }

    test("the chooser takes one mandatory target an opponent controls") {
        shouldThrow<IllegalArgumentException> {
            TargetObject(filter = TargetFilter.Creature, chooser = TargetChooser.ControllingOpponent)
        }
        shouldThrow<IllegalArgumentException> {
            TargetObject(
                filter = TargetFilter.CreatureOpponentControls, optional = true, chooser = TargetChooser.ControllingOpponent
            )
        }
        val theirs = TargetObject(
            filter = TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent
        )
        withClue("A trigger asks one player for all its targets, so it can't split them") {
            shouldThrow<IllegalArgumentException> {
                herald.triggeredAbilities.single().copy(
                    additionalTargetRequirements = listOf(TargetObject(filter = TargetFilter.CreatureYouControl))
                )
            }
        }
        withClue("A mode's targets are always asked of the controller") {
            shouldThrow<IllegalArgumentException> {
                herald.triggeredAbilities.single().copy(
                    targetRequirement = null,
                    effect = ModalEffect(listOf(Mode(Effects.DrawCards(1), listOf(theirs), "Draw")))
                )
            }
        }
        shouldThrow<IllegalArgumentException> { AnyTarget(chooser = TargetChooser.ControllingOpponent) }
    }
})
