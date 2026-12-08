package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.SkillBorrower
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Skill Borrower (ALA #56) — plays with the top card of your library revealed and has every
 * activated ability of an artifact or creature card on top (`DonorCards.TOP_OF_YOUR_LIBRARY`
 * narrowed to `CreatureOrArtifact`), re-read live as the top card changes.
 */
class SkillBorrowerScenarioTest : FunSpec({

    val lifeArtifact = card("Borrower Test Trinket") {
        manaCost = "{2}"
        typeLine = "Artifact"
        oracleText = "{T}: You gain 2 life."
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.GainLife(2)
        }
    }
    val lifeCreature = card("Borrower Test Healer") {
        manaCost = "{1}{W}"
        typeLine = "Creature — Human Cleric"
        power = 1
        toughness = 1
        oracleText = "{1}: You gain 4 life."
        activatedAbility {
            cost = Costs.Mana("{1}")
            effect = Effects.GainLife(4)
        }
    }
    val lifeEnchantment = card("Borrower Test Shrine") {
        manaCost = "{1}{W}"
        typeLine = "Enchantment"
        oracleText = "{1}: You gain 3 life."
        activatedAbility {
            cost = Costs.Mana("{1}")
            effect = Effects.GainLife(3)
        }
    }
    val artifactAbility = lifeArtifact.activatedAbilities[0].id
    val creatureAbility = lifeCreature.activatedAbilities[0].id
    val enchantmentAbility = lifeEnchantment.activatedAbilities[0].id

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(SkillBorrower, lifeArtifact, lifeCreature, lifeEnchantment))
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("an artifact card on top lends its activated ability, and it follows the top card") {
        val d = driver()
        val borrower = d.putPermanentOnBattlefield(d.player1, "Skill Borrower")
        d.putCardOnTopOfLibrary(d.player1, "Borrower Test Trinket")

        val life = d.getLifeTotal(d.player1)
        d.submit(ActivateAbility(d.player1, borrower, artifactAbility)).error shouldBe null
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe life + 2
        d.isTapped(borrower) shouldBe true

        withClue("a creature card placed on top replaces the artifact as the donor") {
            d.putCardOnTopOfLibrary(d.player1, "Borrower Test Healer")
            d.untapPermanent(borrower)
            d.submit(ActivateAbility(d.player1, borrower, artifactAbility)).error shouldNotBe null

            d.giveMana(d.player1, Color.BLUE, 1)
            val before = d.getLifeTotal(d.player1)
            d.submit(ActivateAbility(d.player1, borrower, creatureAbility)).error shouldBe null
            d.bothPass()
            d.getLifeTotal(d.player1) shouldBe before + 4
        }
    }

    test("a non-artifact, non-creature card on top lends nothing") {
        val d = driver()
        val borrower = d.putPermanentOnBattlefield(d.player1, "Skill Borrower")
        d.putCardOnTopOfLibrary(d.player1, "Borrower Test Shrine")
        d.giveMana(d.player1, Color.BLUE, 1)

        d.submit(ActivateAbility(d.player1, borrower, enchantmentAbility)).error shouldNotBe null
    }
})
