package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.addMayPlayPermission
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An effect that still refers to a spell or ability after it has left the stack reads it as it last
 * existed there (CR 608.2h). "Its controller" is the player who cast the spell, not the owner whose
 * graveyard the card went to, and "its mana value" counts the X chosen for it (CR 202.3e).
 *
 * In each test the caster plays a card the *other* player owns, and that owner answers it: reading
 * the card in the graveyard would name the wrong player.
 */
class DepartedSpellInformationTest : FunSpec({

    val itsController = EffectTarget.PlayerRef(Player.ControllerOf("target spell"))

    fun instant(name: String, targets: TargetFilter = TargetFilter.SpellOnStack, effect: () -> Effect) = card(name) {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(targets)
            this.effect = effect()
        }
    }

    val cards = listOf(
        instant("Test Counter Draw") { Effects.CounterSpell() then Effects.DrawCards(1, itsController) },
        instant("Test Counter Draw Target") {
            Effects.CounterSpell() then Effects.DrawCards(1, EffectTarget.TargetController)
        },
        instant("Test Counter Mill") { Effects.CounterSpell() then Patterns.Library.mill(2, itsController) },
        instant("Test Counter Discard") { Effects.CounterSpell() then Effects.Discard(1, itsController) },
        instant("Test Counter Burn") {
            Effects.CounterSpell() then Effects.DealDamage(2, EffectTarget.TargetController)
        },
        instant("Test Remand") { Effects.CounterSpellToHand() then Effects.DrawCards(1, itsController) },
        instant("Test Exile Spell") { Effects.ExileTargetSpell() then Effects.DrawCards(1, itsController) },
        instant("Test Counter Anything", TargetFilter.SpellOrAbilityOnStack) {
            Effects.CounterSpellOrAbility() then Effects.DrawCards(1, EffectTarget.TargetController)
        },
        instant("Test Grave Draw", TargetFilter(GameObjectFilter.Any, zone = Zone.GRAVEYARD)) {
            Effects.DrawCards(1, EffectTarget.TargetController)
        },
        card("Test Counter Life") {
            manaCost = "{U}"
            typeLine = "Instant"
            spell {
                val spell = target(TargetFilter.SpellOnStack)
                effect = Effects.CounterSpell() then Effects.GainLife(DynamicAmounts.manaValueOf(spell))
            }
        },
        card("Test X Spell") {
            manaCost = "{X}{X}{R}"
            typeLine = "Instant"
            spell { effect = Effects.GainLife(1) }
        },
        card("Test Pinger") {
            manaCost = "{R}"
            typeLine = "Creature — Goblin"
            power = 1
            toughness = 1
            activatedAbility {
                cost = Costs.Mana("{R}")
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(1, creature)
            }
        },
        card("Test Regent") {
            manaCost = "{R}"
            typeLine = "Creature — Dragon"
            power = 4
            toughness = 4
            triggeredAbility {
                trigger = Triggers.self.becomesTarget(byOpponent = true)
                effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.ControllerOfCause))
            }
        },
        card("Test Sphinx") {
            manaCost = "{U}"
            typeLine = "Creature — Sphinx"
            power = 2
            toughness = 5
            triggeredAbility {
                trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Any)
                effect = Effects.DrawCards(1, EffectTarget.ControllerOfTriggeringEntity)
            }
        },
        card("Test Player Sphinx") {
            manaCost = "{U}"
            typeLine = "Creature — Sphinx"
            power = 2
            toughness = 5
            triggeredAbility {
                trigger = Triggers.self.isDealtDamage(by = GameObjectFilter.Any)
                effect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ControllerOfTriggeringEntity))
            }
        },
    )

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + cards)
        initMirrorMatch(Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** [GameTestDriver.player1] casts a Lightning Bolt that [GameTestDriver.player2] owns. */
    fun GameTestDriver.castBorrowedBolt(target: EntityId): EntityId {
        val bolt = putCardInExile(player2, "Lightning Bolt")
        val (permission, withId) = state.newEntity()
        replaceState(
            withId.addMayPlayPermission(
                MayPlayPermission(permission, setOf(bolt), player1, timestamp = withId.timestamp)
            )
        )
        giveMana(player1, Color.RED, 1)
        castSpell(player1, bolt, listOf(target)).error shouldBe null
        (bolt in state.stack) shouldBe true
        return bolt
    }

    fun GameTestDriver.answer(name: String, stackObject: EntityId) {
        passPriority(player1).error shouldBe null
        val answer = putCardInHand(player2, name)
        giveMana(player2, Color.BLUE, 1)
        castSpellWithTargets(player2, answer, listOf(ChosenTarget.Spell(stackObject))).error shouldBe null
    }

    for (name in listOf("Test Counter Draw", "Test Counter Draw Target", "Test Remand", "Test Exile Spell")) {
        test("$name: the player who cast the spell draws, not its owner") {
            val d = driver()
            val bolt = d.castBorrowedBolt(d.player2)
            d.answer(name, bolt)
            val casterHand = d.getHandSize(d.player1)
            val ownerHand = d.getHandSize(d.player2)
            d.bothPass().error shouldBe null

            (bolt in d.state.stack) shouldBe false
            d.getHandSize(d.player1) shouldBe casterHand + 1
            withClue("only a Remand puts anything in the owner's hand: the card itself") {
                d.getHandSize(d.player2) shouldBe ownerHand + if (name == "Test Remand") 1 else 0
            }
        }
    }

    test("the caster mills") {
        val d = driver()
        val bolt = d.castBorrowedBolt(d.player2)
        d.answer("Test Counter Mill", bolt)
        d.bothPass().error shouldBe null

        d.getGraveyard(d.player1).size shouldBe 2
        withClue("the owner's graveyard holds the countered card and the counterspell") {
            d.getGraveyard(d.player2).size shouldBe 2
        }
    }

    test("the caster is dealt the damage") {
        val d = driver()
        val bolt = d.castBorrowedBolt(d.player2)
        d.answer("Test Counter Burn", bolt)
        d.bothPass().error shouldBe null

        d.getLifeTotal(d.player1) shouldBe 18
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("the caster discards from their own hand, and chooses the card") {
        val d = driver()
        val bolt = d.castBorrowedBolt(d.player2)
        d.answer("Test Counter Discard", bolt)
        d.bothPass().error shouldBe null

        val discard = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        discard.playerId shouldBe d.player1
        discard.options.toSet() shouldBe d.getHand(d.player1).toSet()
        val toss = discard.options.first()
        d.submitCardSelection(d.player1, listOf(toss)).error shouldBe null
        d.getGraveyard(d.player1) shouldContain toss
    }

    test("a countered ability's controller is the player who controlled the ability") {
        val d = driver()
        val pinger = d.putCreatureOnBattlefield(d.player1, "Test Pinger")
        val bear = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.giveMana(d.player1, Color.RED, 1)
        val ability = cards.single { it.name == "Test Pinger" }.script.activatedAbilities.single()
        d.submit(
            ActivateAbility(d.player1, pinger, ability.id, targets = listOf(ChosenTarget.Permanent(bear)))
        ).error shouldBe null
        d.answer("Test Counter Anything", d.getTopOfStack()!!)
        val hand = d.getHandSize(d.player1)
        d.bothPass().error shouldBe null

        d.state.stack.size shouldBe 0
        d.getHandSize(d.player1) shouldBe hand + 1
    }

    test("a countered X spell's mana value still counts its X") {
        val d = driver()
        val spell = d.putCardInHand(d.player1, "Test X Spell")
        d.giveMana(d.player1, Color.RED, 7)
        d.castXSpell(d.player1, spell, 3).error shouldBe null
        d.answer("Test Counter Life", spell)
        d.bothPass().error shouldBe null

        d.getLifeTotal(d.player2) shouldBe 27
    }

    test("that player, the one whose spell did the targeting, is still its caster once it is countered") {
        val d = driver()
        val regent = d.putCreatureOnBattlefield(d.player2, "Test Regent")
        val bolt = d.castBorrowedBolt(regent)
        d.state.stack.size shouldBe 2
        d.answer("Test Counter Draw", bolt)
        d.bothPass().error shouldBe null
        (bolt in d.state.stack) shouldBe false
        d.bothPass().error shouldBe null

        d.getLifeTotal(d.player1) shouldBe 17
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("that player is still the controller of a targeting ability that was countered") {
        val d = driver()
        val regent = d.putCreatureOnBattlefield(d.player2, "Test Regent")
        val pinger = d.putCreatureOnBattlefield(d.player1, "Test Pinger")
        d.giveMana(d.player1, Color.RED, 1)
        val ability = cards.single { it.name == "Test Pinger" }.script.activatedAbilities.single()
        d.submit(
            ActivateAbility(d.player1, pinger, ability.id, targets = listOf(ChosenTarget.Permanent(regent)))
        ).error shouldBe null
        d.state.stack.size shouldBe 2
        d.answer("Test Counter Anything", d.state.stack.first())
        d.bothPass().error shouldBe null
        d.bothPass().error shouldBe null

        d.getLifeTotal(d.player1) shouldBe 17
    }

    for (name in listOf("Test Sphinx", "Test Player Sphinx")) {
        test("$name: that source's controller is the caster of a spell that has resolved") {
            val d = driver()
            val sphinx = d.putCreatureOnBattlefield(d.player2, name)
            d.castBorrowedBolt(sphinx)
            val casterHand = d.getHandSize(d.player1)
            val ownerHand = d.getHandSize(d.player2)
            d.bothPass().error shouldBe null
            d.state.stack.size shouldBe 1
            d.bothPass().error shouldBe null

            d.getHandSize(d.player1) shouldBe casterHand + 1
            d.getHandSize(d.player2) shouldBe ownerHand
        }
    }

    test("the card in the graveyard is a new object, which its caster does not control") {
        val d = driver()
        val bolt = d.castBorrowedBolt(d.player2)
        d.answer("Test Counter Burn", bolt)
        d.bothPass().error shouldBe null
        d.getGraveyard(d.player2) shouldContain bolt

        val grave = d.putCardInHand(d.player1, "Test Grave Draw")
        d.giveMana(d.player1, Color.BLUE, 1)
        d.castSpellWithTargets(
            d.player1, grave, listOf(ChosenTarget.Card(bolt, d.player2, Zone.GRAVEYARD))
        ).error shouldBe null
        val casterHand = d.getHandSize(d.player1)
        val ownerHand = d.getHandSize(d.player2)
        d.bothPass().error shouldBe null

        d.getHandSize(d.player1) shouldBe casterHand
        d.getHandSize(d.player2) shouldBe ownerHand + 1
    }
})
