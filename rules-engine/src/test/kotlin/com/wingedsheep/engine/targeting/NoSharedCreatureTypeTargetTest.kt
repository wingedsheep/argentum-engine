package com.wingedsheep.engine.targeting

import com.wingedsheep.engine.core.constrainedTargetSelection
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.legalactions.utils.TargetEnumerationUtils
import com.wingedsheep.engine.mechanics.targeting.CreatureTypeTargets
import com.wingedsheep.engine.mechanics.targeting.TargetValidator
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * `TargetObject.noSharedCreatureType` — "choose two target creatures that **share no creature
 * types**" (Rivals' Duel). A restriction on the *set* of targets (CR 601.2c), so it is checked at
 * announcement, offered as exclusive pools while choosing, and re-checked at resolution (the card's
 * ruling: once the two share a type, the spell "doesn't resolve for having no legal targets").
 */
class NoSharedCreatureTypeTargetTest : FunSpec({

    fun creature(name: String, subtypes: String, changeling: Boolean = false) = card(name) {
        manaCost = "{1}{R}"
        typeLine = if (subtypes.isEmpty()) "Artifact Creature" else "Creature — $subtypes"
        power = 3
        toughness = 3
        if (changeling) keywords(Keyword.CHANGELING)
    }

    val bear = creature("Duel Bear", "Bear")
    val goblin = creature("Duel Goblin Warrior", "Goblin Warrior")
    val elf = creature("Duel Elf Warrior", "Elf Warrior")
    val shapeshifter = creature("Duel Shapeshifter", "Shapeshifter", changeling = true)
    val golem = creature("Duel Typeless Golem", "")

    val requirement = TargetObject(count = 2, filter = TargetFilter.Creature, noSharedCreatureType = true)

    val duel = card("Duel Test Sorcery") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell {
            val (first, second) = targets(TargetFilter.Creature, count = 2, noSharedCreatureType = true)
            effect = Effects.Fight(first, second)
        }
    }

    fun driver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(bear, goblin, elf, shapeshifter, golem, duel))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun validate(driver: GameTestDriver, ids: List<EntityId>) =
        TargetValidator(PredicateEvaluator(cardRegistry = null)).validateTargets(
            state = driver.state,
            targets = ids.map { ChosenTarget.Permanent(it) },
            requirements = listOf(requirement),
            casterId = driver.player1,
            targetingSourceType = TargetingSourceType.SPELL,
        )

    context("announcement (CR 601.2c)") {
        test("two creatures with no creature type in common are legal, whoever controls them") {
            val d = driver()
            val a = d.putCreatureOnBattlefield(d.player1, "Duel Bear")
            val b = d.putCreatureOnBattlefield(d.player1, "Duel Goblin Warrior")
            validate(d, listOf(a, b)).shouldBeNull()
        }

        test("sharing one creature type of several rejects the pair") {
            val d = driver()
            val a = d.putCreatureOnBattlefield(d.player1, "Duel Elf Warrior")
            val b = d.putCreatureOnBattlefield(d.player2, "Duel Goblin Warrior")
            validate(d, listOf(a, b)).shouldNotBeNull()
        }

        test("a changeling shares a type with every creature that has one (CR 702.73a)") {
            val d = driver()
            val a = d.putCreatureOnBattlefield(d.player1, "Duel Shapeshifter")
            val b = d.putCreatureOnBattlefield(d.player2, "Duel Bear")
            validate(d, listOf(a, b)).shouldNotBeNull()
        }

        test("a creature with no creature types shares none, even with a changeling") {
            val d = driver()
            val a = d.putCreatureOnBattlefield(d.player1, "Duel Shapeshifter")
            val b = d.putCreatureOnBattlefield(d.player2, "Duel Typeless Golem")
            validate(d, listOf(a, b)).shouldBeNull()
        }
    }

    context("enumeration") {
        test("candidates are offered as one exclusive pool per creature type two of them share") {
            val d = driver()
            val elf = d.putCreatureOnBattlefield(d.player1, "Duel Elf Warrior")
            val goblin = d.putCreatureOnBattlefield(d.player2, "Duel Goblin Warrior")
            val bear = d.putCreatureOnBattlefield(d.player2, "Duel Bear")
            val info = TargetEnumerationUtils(PredicateEvaluator(cardRegistry = null))
                .buildTargetInfos(d.state, d.player1, listOf(requirement)).single()
            info.validTargets shouldContainExactlyInAnyOrder listOf(elf, goblin, bear)
            withClue("only Warrior is held by two candidates") {
                info.exclusiveGroups!!.map { it.toSet() } shouldBe listOf(setOf(elf, goblin))
            }
            info.distinctPickCount() shouldBe 2
        }

        test("no pair without a shared type means no legal choice, so nothing is offered") {
            val d = driver()
            d.putCreatureOnBattlefield(d.player1, "Duel Elf Warrior")
            d.putCreatureOnBattlefield(d.player2, "Duel Goblin Warrior")
            d.putCreatureOnBattlefield(d.player2, "Duel Shapeshifter")
            TargetEnumerationUtils(PredicateEvaluator(cardRegistry = null))
                .buildTargetInfos(d.state, d.player1, listOf(requirement)).single()
                .validTargets.shouldBeEmpty()
        }

        test("canChoose finds a disjoint pair past a changeling") {
            val d = driver()
            val ids = listOf(
                d.putCreatureOnBattlefield(d.player1, "Duel Shapeshifter"),
                d.putCreatureOnBattlefield(d.player1, "Duel Elf Warrior"),
                d.putCreatureOnBattlefield(d.player2, "Duel Bear"),
            )
            CreatureTypeTargets.canChoose(d.state, ids, 2) shouldBe true
            CreatureTypeTargets.canChoose(d.state, ids.take(2), 2) shouldBe false
        }
    }

    context("automatic choice over overlapping pools") {
        test("a top-ranked changeling that blocks every pair is passed over for a legal pair") {
            val d = driver()
            val changeling = d.putCreatureOnBattlefield(d.player2, "Duel Shapeshifter")
            val elf = d.putCreatureOnBattlefield(d.player1, "Duel Elf Warrior")
            val bear = d.putCreatureOnBattlefield(d.player2, "Duel Bear")
            val pool = listOf(changeling, elf, bear)
            val rank = mapOf(changeling to 3.0, elf to 2.0, bear to 1.0)
            constrainedTargetSelection(
                pool, 2, 2, null, CreatureTypeTargets.exclusiveGroups(d.state, pool), { rank.getValue(it) },
            ) shouldContainExactlyInAnyOrder listOf(elf, bear)
        }
    }

    context("resolution (CR 608.2b)") {
        test("the pair fights when it still shares no type") {
            val d = driver()
            val bear = d.putCreatureOnBattlefield(d.player1, "Duel Bear")
            val goblin = d.putCreatureOnBattlefield(d.player2, "Duel Goblin Warrior")
            val spell = d.putCardInHand(d.player1, "Duel Test Sorcery")
            d.giveMana(d.player1, Color.RED, 1)
            d.castSpell(d.player1, spell, listOf(bear, goblin)).error.shouldBeNull()
            d.bothPass()
            d.findPermanent(d.player1, "Duel Bear").shouldBeNull()
            d.findPermanent(d.player2, "Duel Goblin Warrior").shouldBeNull()
        }

        test("a pair that came to share a type before resolution doesn't fight") {
            val d = driver()
            val bear = d.putCreatureOnBattlefield(d.player1, "Duel Bear")
            val goblin = d.putCreatureOnBattlefield(d.player2, "Duel Goblin Warrior")
            val spell = d.putCardInHand(d.player1, "Duel Test Sorcery")
            d.giveMana(d.player1, Color.RED, 1)
            d.castSpell(d.player1, spell, listOf(bear, goblin)).error.shouldBeNull()
            // The Goblin becomes a Bear too while the spell waits on the stack.
            d.replaceState(d.state.updateEntity(goblin) { container ->
                val card = container.get<CardComponent>()!!
                container.with(card.copy(typeLine = TypeLine.parse("Creature — Goblin Warrior Bear")))
            })
            d.bothPass()
            d.findPermanent(d.player1, "Duel Bear").shouldNotBeNull()
            d.findPermanent(d.player2, "Duel Goblin Warrior").shouldNotBeNull()
        }
    }
})
