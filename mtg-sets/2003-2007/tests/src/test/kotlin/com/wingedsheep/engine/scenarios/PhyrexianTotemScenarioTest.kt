package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PhyrexianTotem
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.Duration
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Phyrexian Totem (TSP #261) — "Whenever this permanent is dealt damage, if it's a creature,
 * sacrifice that many permanents."
 *
 * The 2006-09-25 ruling is the interesting half: the damage usually kills the Totem, and it still
 * counts as a creature when the trigger resolves, because it was one as it left the battlefield.
 */
class PhyrexianTotemScenarioTest : FunSpec({

    val animate = PhyrexianTotem.activatedAbilities[1].id

    val bigBolt = card("Test Big Bolt") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val any = target(Targets.Any)
            effect = Effects.DealDamage(5, any)
        }
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(PhyrexianTotem, bigBolt))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.animatedTotem(): EntityId {
        val totem = putPermanentOnBattlefield(player1, "Phyrexian Totem")
        giveMana(player1, Color.BLACK, 3)
        submit(ActivateAbility(playerId = player1, sourceId = totem, abilityId = animate)).outcome shouldBe Outcome.Done
        bothPass()
        return totem
    }

    fun GameTestDriver.shoot(spell: String, target: EntityId) {
        giveMana(player1, Color.RED, 1)
        castSpellWithTargets(player1, putCardInHand(player1, spell), listOf(ChosenTarget.Permanent(target)))
            .error shouldBe null
        bothPass()
    }

    test("{2}{B} makes it a 5/5 black Phyrexian Horror artifact creature with trample") {
        val d = driver()
        val totem = d.animatedTotem()

        val projected = d.state.projectedState
        projected.isCreature(totem) shouldBe true
        projected.hasType(totem, "ARTIFACT") shouldBe true
        projected.hasSubtype(totem, "Phyrexian") shouldBe true
        projected.hasSubtype(totem, "Horror") shouldBe true
        projected.hasColor(totem, Color.BLACK) shouldBe true
        projected.hasKeyword(totem, Keyword.TRAMPLE) shouldBe true
        projected.getPower(totem) shouldBe 5
        projected.getToughness(totem) shouldBe 5
    }

    test("3 damage makes its controller sacrifice three permanents of their choice") {
        val d = driver()
        val totem = d.animatedTotem()
        val swamps = List(4) { d.putLandOnBattlefield(d.player1, "Swamp") }

        d.shoot("Lightning Bolt", totem)
        d.bothPass()

        val decision = d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe d.player1
        decision.minSelections shouldBe 3
        d.submitCardSelection(d.player1, listOf(totem) + swamps.take(2)).error shouldBe null

        d.getPermanents(d.player1).toSet() shouldBe swamps.drop(2).toSet()
    }

    test("damage that kills it still costs that many other permanents") {
        val d = driver()
        val totem = d.animatedTotem()
        val swamps = List(6) { d.putLandOnBattlefield(d.player1, "Swamp") }

        d.shoot("Test Big Bolt", totem)
        withClue("the Totem died to the damage; its trigger is on the stack") {
            d.assertInGraveyard(d.player1, "Phyrexian Totem")
            d.stackSize shouldBe 1
        }
        d.bothPass()

        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().minSelections shouldBe 5
        d.submitCardSelection(d.player1, swamps.take(5)).error shouldBe null
        d.getPermanents(d.player1) shouldBe swamps.drop(5)
    }

    test("a Totem that stops being a creature before the trigger resolves costs nothing") {
        val d = driver()
        d.registerCard(card("Test Deanimate") {
            manaCost = "{R}"
            typeLine = "Instant"
            spell {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.BecomeArtifact(artifact, colors = null, loseAllAbilities = false, duration = Duration.EndOfTurn)
            }
        })
        val totem = d.animatedTotem()
        repeat(4) { d.putLandOnBattlefield(d.player1, "Swamp") }

        d.shoot("Lightning Bolt", totem)
        withClue("it was a creature as the damage was dealt") { d.stackSize shouldBe 1 }
        d.shoot("Test Deanimate", totem)
        d.state.projectedState.isCreature(totem) shouldBe false
        d.stackSize shouldBe 1
        d.bothPass()

        d.stackSize shouldBe 0
        d.state.pendingDecision shouldBe null
        d.getPermanents(d.player1).size shouldBe 5
    }

    test("damage to a Totem that isn't a creature doesn't trigger it") {
        val d = driver()
        val totem = d.putPermanentOnBattlefield(d.player1, "Phyrexian Totem")
        d.putLandOnBattlefield(d.player1, "Swamp")
        withClue("a plain artifact isn't a creature") { d.state.projectedState.isCreature(totem) shouldBe false }

        // Damage a noncreature Totem directly: nothing in the game targets it with damage by itself.
        d.giveMana(d.player1, Color.RED, 1)
        val bolt = card("Test Artifact Bolt") {
            manaCost = "{R}"
            typeLine = "Instant"
            spell {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.DealDamage(1, artifact)
            }
        }
        d.registerCard(bolt)
        d.castSpellWithTargets(d.player1, d.putCardInHand(d.player1, "Test Artifact Bolt"), listOf(ChosenTarget.Permanent(totem)))
            .error shouldBe null
        d.bothPass()

        d.stackSize shouldBe 0
        d.getPermanents(d.player1).size shouldBe 2
    }
})
