package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.lrw.cards.StreambedAquitects
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * CR 305.7: an effect that sets a land's subtype to a basic land type makes it lose the abilities
 * generated from its rules text — not abilities other effects grant it, whatever their timestamps.
 *
 * Each test grants the land indestructible with a resolved spell *first*, then applies the
 * land-type setter: a plain timestamped "loses all abilities" would wipe that earlier grant, the
 * CR 305.7 removal must not. Covers the group static (Blood Moon), the Aura static (Spreading Seas)
 * and the floating "target land becomes an Island until end of turn" (Streambed Aquitects).
 */
class LandTypeSettingKeepsGrantedAbilitiesScenarioTest : ScenarioTestBase() {

    private val fortify = card("Test Fortify Land") {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "Target land gains indestructible until end of turn."
        spell {
            val land = target(TargetFilter.Land)
            effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, land)
        }
    }

    private val shroudedLand = card("Test Shrouded Wastes") {
        typeLine = "Land"
        oracleText = "Hexproof"
        keywords(Keyword.HEXPROOF)
    }

    init {
        cardRegistry.register(fortify)
        cardRegistry.register(shroudedLand)

        test("Blood Moon cast after an indestructible grant keeps the grant and strips the printed keyword") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Test Fortify Land")
                .withCardInHand(1, "Blood Moon")
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(1, "Test Shrouded Wastes")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val wastes = game.findPermanent("Test Shrouded Wastes")!!
            game.castSpell(1, "Test Fortify Land", wastes).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Blood Moon").error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getSubtypes(wastes) shouldBe setOf("Mountain")
            withClue("the printed hexproof is rules text and goes") {
                projected.hasKeyword(wastes, Keyword.HEXPROOF) shouldBe false
            }
            withClue("the earlier indestructible grant is another effect's and stays") {
                projected.hasKeyword(wastes, Keyword.INDESTRUCTIBLE) shouldBe true
            }
        }

        test("Spreading Seas attached after an indestructible grant keeps the grant") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Test Fortify Land")
                .withCardInHand(1, "Spreading Seas")
                .withLandsOnBattlefield(1, "Island", 2)
                .withCardOnBattlefield(2, "Treetop Village")
                .withCardInLibrary(1, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val village = game.findPermanent("Treetop Village")!!
            game.castSpell(1, "Test Fortify Land", village).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Spreading Seas", village).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getSubtypes(village) shouldBe setOf("Island")
            withClue("Treetop Village's printed abilities are gone") {
                projected.hasLostAllAbilities(village) shouldBe true
            }
            withClue("the earlier indestructible grant survives") {
                projected.hasKeyword(village, Keyword.INDESTRUCTIBLE) shouldBe true
            }
        }

        test("target land becomes an Island until end of turn keeps abilities granted before it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Test Fortify Land")
                .withCardOnBattlefield(1, "Streambed Aquitects")
                .withCardOnBattlefield(2, "Treetop Village")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val aquitects = game.findPermanent("Streambed Aquitects")!!
            val village = game.findPermanent("Treetop Village")!!
            val becomeIsland = StreambedAquitects.activatedAbilities[1].id

            game.castSpell(1, "Test Fortify Land", village).error shouldBe null
            game.resolveStack()
            game.execute(
                ActivateAbility(game.player1Id, aquitects, becomeIsland, targets = listOf(ChosenTarget.Permanent(village)))
            ).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getSubtypes(village) shouldBe setOf("Island")
            withClue("Treetop Village's printed abilities are gone") {
                projected.hasLostAllAbilities(village) shouldBe true
            }
            withClue("the earlier indestructible grant survives") {
                projected.hasKeyword(village, Keyword.INDESTRUCTIBLE) shouldBe true
            }
        }
    }
}
