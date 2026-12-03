package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A required spell selection — `chooseSpell(required = true)`, [com.wingedsheep.sdk.scripting.effects.SelectionMode.ChooseSpell]
 * with `required` — is "cast it without paying its mana cost **if able**" (Omen Machine, Spelltwine).
 *
 * Casting a split card means choosing which half to cast, and casting an adventurer card means
 * choosing whether to cast it as its Adventure — so a mandatory free cast still lets the caster
 * pick the spell. Pinned here:
 *  - a card with several castable faces asks which spell to cast, with no way to decline;
 *  - "if able": a face that can't be cast (a required target slot with no legal target) is not
 *    offered, and a lone remaining face is cast without a question;
 *  - a card with no castable face is not cast and stays where it is;
 *  - several candidate cards ask for exactly one (no empty answer).
 */
class RequiredSpellSelectionTest : ScenarioTestBase() {

    /** Exile the top card of your library, then cast it without paying its mana cost if able. */
    private val freeCaster = card("Test Omen Caster") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(1))
                exile(top)
                val spell = chooseSpell(top, filter = GameObjectFilter.Nonland, required = true)
                run(Effects.CastFromCollectionWithoutPayingCost(spell))
            }
        }
    }

    /** Choose one of your graveyard's cards and cast it if able — several candidates. */
    private val graveyardCaster = card("Test Graveyard Caster") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val yard = gather(CardSource.FromZone(Zone.GRAVEYARD))
                val spell = chooseSpell(yard, required = true)
                run(Effects.CastFromCollectionWithoutPayingCost(spell))
            }
        }
    }

    private val mendShock = card("Test Mend // Test Shock") {
        layout = CardLayout.SPLIT
        colorIdentity = "WR"
        face("Test Mend") {
            manaCost = "{1}{W}"
            typeLine = "Instant"
            oracleText = "You gain 3 life."
            spell { effect = Effects.GainLife(3) }
        }
        face("Test Shock") {
            manaCost = "{1}{R}"
            typeLine = "Instant"
            oracleText = "Test Shock deals 2 damage to target creature."
            spell {
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(2, creature)
            }
        }
    }

    private val adventurer = card("Test Picnic Bear") {
        manaCost = "{2}{G}"
        typeLine = "Creature — Bear"
        power = 3
        toughness = 3
        adventure("Test Picnic") {
            manaCost = "{G}"
            typeLine = "Sorcery — Adventure"
            oracleText = "You gain 2 life."
            spell { effect = Effects.GainLife(2) }
        }
    }

    private val loneShock = card("Test Lone Shock") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(2, creature)
        }
    }

    init {
        listOf(freeCaster, graveyardCaster, mendShock, adventurer, loneShock).forEach(cardRegistry::register)

        fun board(top: String, withCreature: Boolean = true): TestGame {
            val builder = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Test Omen Caster")
                .withCardInLibrary(1, top)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            if (withCreature) builder.withCardOnBattlefield(2, "Hill Giant")
            return builder.build()
        }

        fun TestGame.chooseFace(name: String) {
            val decision = state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(name))).error shouldBe null
        }

        test("a split card with two castable halves asks which half to cast, with no decline") {
            val game = board("Test Mend // Test Shock")
            game.castSpell(1, "Test Omen Caster").error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            decision.options shouldContainExactly listOf("Test Mend", "Test Shock")
            game.chooseFace("Test Shock")

            game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            val giant = game.findPermanent("Hill Giant")!!
            game.selectTargets(listOf(giant)).error shouldBe null
            game.resolveStack()

            game.state.getEntity(giant)?.get<DamageComponent>()?.amount shouldBe 2
            game.getLifeTotal(1) shouldBe 20
        }

        test("the other half can be chosen instead") {
            val game = board("Test Mend // Test Shock")
            game.castSpell(1, "Test Omen Caster").error shouldBe null
            game.resolveStack()
            game.chooseFace("Test Mend")
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
        }

        test("if able: a half with no legal target isn't offered, and the other is cast without a question") {
            val game = board("Test Mend // Test Shock", withCreature = false)
            game.castSpell(1, "Test Omen Caster").error shouldBe null
            game.resolveStack()
            withClue("only Test Mend can be cast, so nothing is asked") {
                (game.state.pendingDecision is ChooseOptionDecision) shouldBe false
            }
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 23
        }

        test("an adventurer card is cast as the creature or as its Adventure, the caster's choice") {
            val asCreature = board("Test Picnic Bear")
            asCreature.castSpell(1, "Test Omen Caster").error shouldBe null
            asCreature.resolveStack()
            asCreature.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
                .options shouldContainExactly listOf("Test Picnic Bear", "Test Picnic")
            asCreature.chooseFace("Test Picnic Bear")
            asCreature.resolveStack()
            asCreature.isOnBattlefield("Test Picnic Bear") shouldBe true

            val asAdventure = board("Test Picnic Bear")
            asAdventure.castSpell(1, "Test Omen Caster").error shouldBe null
            asAdventure.resolveStack()
            asAdventure.chooseFace("Test Picnic")
            asAdventure.resolveStack()
            asAdventure.getLifeTotal(1) shouldBe 22
            withClue("a resolved Adventure goes on an adventure in exile") {
                asAdventure.isInExile(1, "Test Picnic Bear") shouldBe true
            }
        }

        test("a card with no castable face is not cast and stays in exile") {
            val game = board("Test Lone Shock", withCreature = false)
            game.castSpell(1, "Test Omen Caster").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision shouldBe null
            game.state.stack.size shouldBe 0
            game.isInExile(1, "Test Lone Shock") shouldBe true
        }

        test("several candidate cards ask for exactly one spell") {
            val game = scenario()
                .withPlayers("Caster", "Opponent")
                .withCardInHand(1, "Test Graveyard Caster")
                .withCardInGraveyard(1, "Test Picnic Bear")
                .withCardInGraveyard(1, "Test Lone Shock")
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Test Graveyard Caster").error shouldBe null
            game.resolveStack()

            val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            decision.minSelections shouldBe 1
            decision.maxSelections shouldBe 1
            withClue("declining is not an answer") { game.selectCards(emptyList()).error shouldNotBe null }

            game.selectCards(game.findCardsInGraveyard(1, "Test Lone Shock")).error shouldBe null
            game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(game.findPermanent("Hill Giant")!!)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Hill Giant")!!)?.get<DamageComponent>()?.amount shouldBe 2
        }
    }
}
