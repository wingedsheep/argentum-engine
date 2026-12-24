package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m21.cards.ConspicuousSnoop
import com.wingedsheep.mtg.sets.definitions.mmq.cards.Conspiracy
import com.wingedsheep.mtg.sets.definitions.scg.cards.GoblinWarchief
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Conspiracy (MMQ #127) — "As this enchantment enters, choose a creature type. Creatures you control
 * are the chosen type. The same is true for creature spells you control and creature cards you own
 * that aren't on the battlefield."
 *
 * Unlike Arcane Adaptation there is no "in addition to their other types", so every affected object
 * loses its other creature types (2013-09-20 ruling), a changeling's included. Other subtypes stay.
 */
class ConspiracyScenarioTest : FunSpec({

    val changeling = card("Test Changeling") {
        manaCost = "{1}"
        typeLine = "Creature — Shapeshifter"
        power = 1
        toughness = 1
        keywords(Keyword.CHANGELING)
    }
    val vehicle = card("Test Armored Bear") {
        manaCost = "{1}"
        typeLine = "Artifact Creature — Equipment Bear"
        power = 1
        toughness = 1
    }

    val goblinDen = card("Test Goblin Den") {
        typeLine = "Land"
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.RED, 1, restriction = ManaRestriction.SubtypeSpellsOnly(setOf("Goblin")))
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }

    fun redCreature(type: String) = card("Test Red $type") {
        manaCost = "{1}{R}"
        typeLine = "Creature — $type"
        power = 2
        toughness = 2
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(
            Conspiracy, GoblinWarchief, ConspicuousSnoop, changeling, vehicle, goblinDen, redCreature("Bear"), redCreature("Goblin")
        ))
        d.initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castConspiracy(type: String): EntityId {
        val id = putCardInHand(player1, "Conspiracy")
        giveMana(player1, Color.BLACK, 5)
        castSpell(player1, id).error shouldBe null
        bothPass()
        val choice = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        submitDecision(player1, OptionChosenResponse(choice.id, choice.options.indexOf(type))).error shouldBe null
        return id
    }

    fun GameTestDriver.subtypes(id: EntityId) = state.projectedState.subtypesOf(state, id)

    test("your creatures, creature cards and creature spells are only the chosen type, until it leaves") {
        val d = driver()
        val me = d.player1
        val affected = mapOf(
            "battlefield" to d.putCreatureOnBattlefield(me, "Grizzly Bears"),
            "hand" to d.putCardInHand(me, "Grizzly Bears"),
            "graveyard" to d.putCardInGraveyard(me, "Grizzly Bears"),
            "library" to d.putCardOnTopOfLibrary(me, "Grizzly Bears"),
            "changeling on the battlefield" to d.putCreatureOnBattlefield(me, "Test Changeling"),
            "changeling in the graveyard" to d.putCardInGraveyard(me, "Test Changeling"),
        )
        val before = affected.mapValues { (_, id) -> d.subtypes(id) }
        val conspiracy = d.castConspiracy("Goblin")

        affected.forEach { (where, id) -> withClue(where) { d.subtypes(id) shouldBe setOf("Goblin") } }

        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, affected.getValue("hand")).error shouldBe null
        withClue("the spell") { d.subtypes(d.getTopOfStack()!!) shouldBe setOf("Goblin") }
        d.bothPass()

        d.moveToGraveyard(conspiracy)
        affected.forEach { (where, id) -> withClue(where) { d.subtypes(id) shouldBe before.getValue(where) } }
    }

    test("cost reducers, cast permissions and restricted mana read the chosen type, not the printed one") {
        fun canCast(chosen: String, card: String, mana: Int, setUp: GameTestDriver.() -> EntityId): Boolean {
            val d = driver()
            d.castConspiracy(chosen)
            val id = d.setUp()
            if (mana > 0) d.giveMana(d.player1, Color.RED, mana)
            withClue("$chosen: $card") { d.state.getEntity(id)?.get<CardComponent>()?.name shouldBe card }
            return d.castSpell(d.player1, id).error == null
        }
        // Goblin Warchief: "Goblin spells you cast cost {1} less to cast."
        fun GameTestDriver.behindWarchief(card: String): EntityId {
            putCreatureOnBattlefield(player1, "Goblin Warchief")
            return putCardInHand(player1, card)
        }
        canCast("Goblin", "Test Red Bear", mana = 1) { behindWarchief("Test Red Bear") } shouldBe true
        canCast("Elf", "Test Red Goblin", mana = 1) { behindWarchief("Test Red Goblin") } shouldBe false
        canCast("Elf", "Test Red Goblin", mana = 2) { behindWarchief("Test Red Goblin") } shouldBe true

        // Conspicuous Snoop: "You may cast Goblin spells from the top of your library."
        fun GameTestDriver.underSnoop(card: String): EntityId {
            putCreatureOnBattlefield(player1, "Conspicuous Snoop")
            return putCardOnTopOfLibrary(player1, card)
        }
        canCast("Goblin", "Test Red Bear", mana = 2) { underSnoop("Test Red Bear") } shouldBe true
        canCast("Elf", "Test Red Goblin", mana = 2) { underSnoop("Test Red Goblin") } shouldBe false

        // "Spend this mana only to cast Goblin spells."
        fun GameTestDriver.withGoblinMana(card: String): EntityId {
            repeat(2) { putLandOnBattlefield(player1, "Test Goblin Den") }
            return putCardInHand(player1, card)
        }
        canCast("Goblin", "Test Red Bear", mana = 0) { withGoblinMana("Test Red Bear") } shouldBe true
        canCast("Elf", "Test Red Goblin", mana = 0) { withGoblinMana("Test Red Goblin") } shouldBe false
    }

    test("an opponent's creatures and your noncreature cards are unaffected, and other subtypes stay") {
        val d = driver()
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val theirCard = d.putCardInGraveyard(d.player2, "Grizzly Bears")
        val swamp = d.putCardInGraveyard(d.player1, "Swamp")
        val equipment = listOf(
            d.putCreatureOnBattlefield(d.player1, "Test Armored Bear"),
            d.putCardInGraveyard(d.player1, "Test Armored Bear"),
        )
        d.castConspiracy("Goblin")

        listOf(theirs, theirCard).forEach { ("Goblin" in d.subtypes(it)) shouldBe false }
        d.subtypes(swamp) shouldBe setOf("Swamp")
        equipment.forEach { d.subtypes(it) shouldBe setOf("Equipment", "Goblin") }
    }
})
