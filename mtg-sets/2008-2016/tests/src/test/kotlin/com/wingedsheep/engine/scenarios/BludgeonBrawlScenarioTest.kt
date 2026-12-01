package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.nph.cards.BludgeonBrawl
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Bludgeon Brawl (NPH #80): "Each noncreature, non-Equipment artifact is an Equipment with equip
 * {X} and 'Equipped creature gets +X/+0,' where X is that artifact's mana value."
 *
 * Pins the CR 613.6 locked set (the grants stay on an artifact that, once an Equipment, no longer
 * reads "non-Equipment"), the per-artifact generic equip price ([AbilityCost.OwnManaValue]), the
 * exclusions (real Equipment, artifact creatures) and the ruling that the artifact stops being an
 * Equipment — and falls off — when Bludgeon Brawl leaves.
 */
class BludgeonBrawlScenarioTest : ScenarioTestBase() {

    private val grantedEquip = (BludgeonBrawl.staticAbilities.single() as CompositeStaticAbility).abilities
        .filterIsInstance<GrantStaticAbility>()
        .firstNotNullOf { (it.ability as? GrantActivatedAbility)?.ability }

    private fun board(mountains: Int) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardOnBattlefield(1, "Bludgeon Brawl")
        .withCardOnBattlefield(1, "Mind Stone")
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withLandsOnBattlefield(1, "Mountain", mountains)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.equip(artifact: EntityId, creature: EntityId) = execute(
        ActivateAbility(
            playerId = player1Id,
            sourceId = artifact,
            abilityId = grantedEquip.id,
            targets = listOf(ChosenTarget.Permanent(creature)),
        )
    )

    private fun TestGame.equipActions(artifact: EntityId) = getLegalActions(1).filter {
        (it.action as? ActivateAbility)?.sourceId == artifact && it.description.startsWith("Equip")
    }

    init {
        test("a noncreature artifact is an Equipment whose equip costs its mana value in generic mana") {
            val game = board(mountains = 2).build()
            val stone = game.findPermanent("Mind Stone")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.state.projectedState.hasSubtype(stone, "Equipment") shouldBe true
            game.equipActions(stone).single().manaCostString shouldBe "{2}"

            val result = game.equip(stone, bears)
            withClue("equip should be activatable: ${result.error}") { result.error shouldBe null }
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.state.getEntity(stone)?.get<AttachedToComponent>()?.targetId shouldBe bears
            withClue("Mind Stone has mana value 2, so the Bears get +2/+0") {
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 2
            }
        }

        test("equip is unaffordable with less generic mana than the artifact's mana value") {
            // Mind Stone can tap itself for {C}, but one mana is short of its mana value 2.
            val game = board(mountains = 0).build()
            val stone = game.findPermanent("Mind Stone")!!
            game.equipActions(stone).single().isAffordable shouldBe false
        }

        test("an artifact with mana value 0 gets a free equip {0} and gives +0/+0") {
            val game = board(mountains = 0).withCardOnBattlefield(1, "Darksteel Relic").build()
            val relic = game.findPermanent("Darksteel Relic")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            val equip = game.equipActions(relic).single()
            equip.manaCostString shouldBe "{0}"
            equip.isAffordable shouldBe true

            game.equip(relic, bears).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.getEntity(relic)?.get<AttachedToComponent>()?.targetId shouldBe bears
            game.state.projectedState.getPower(bears) shouldBe 2
        }

        test("Equipment and artifact creatures are left alone") {
            val game = board(mountains = 2)
                .withCardOnBattlefield(1, "Bonesplitter")
                .withCardOnBattlefield(1, "Ornithopter")
                .build()
            val bonesplitter = game.findPermanent("Bonesplitter")!!
            val ornithopter = game.findPermanent("Ornithopter")!!

            withClue("Bonesplitter keeps only its own equip {1}") {
                game.equipActions(bonesplitter).single().manaCostString shouldBe "{1}"
            }
            game.state.projectedState.hasSubtype(ornithopter, "Equipment") shouldBe false
            game.equipActions(ornithopter) shouldBe emptyList()
        }

        test("an affected artifact that becomes a creature stops being an Equipment and falls off") {
            val game = board(mountains = 2)
                .withCardInHand(1, "Ensoul Artifact")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val stone = game.findPermanent("Mind Stone")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.equip(stone, bears).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 4

            game.castSpell(1, "Ensoul Artifact", stone).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            withClue("a creature is no longer a noncreature artifact, so Bludgeon Brawl lets go of it") {
                game.state.projectedState.isCreature(stone) shouldBe true
                game.state.projectedState.hasSubtype(stone, "Equipment") shouldBe false
            }
            game.state.getEntity(stone)?.get<AttachedToComponent>() shouldBe null
            game.state.projectedState.getPower(bears) shouldBe 2
        }

        test("when Bludgeon Brawl leaves, the artifact stops being an Equipment and falls off") {
            val game = board(mountains = 2)
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .build()
            val stone = game.findPermanent("Mind Stone")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val brawl = game.findPermanent("Bludgeon Brawl")!!

            game.equip(stone, bears).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.getEntity(stone)?.get<AttachedToComponent>() shouldNotBe null

            game.castSpell(1, "Disenchant", brawl).error shouldBe null
            if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.isOnBattlefield("Bludgeon Brawl") shouldBe false
            game.state.projectedState.hasSubtype(stone, "Equipment") shouldBe false
            game.state.getEntity(stone)?.get<AttachedToComponent>() shouldBe null
            game.isOnBattlefield("Mind Stone") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 2
        }
    }
}
