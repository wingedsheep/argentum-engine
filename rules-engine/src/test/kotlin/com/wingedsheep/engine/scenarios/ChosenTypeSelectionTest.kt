package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.withCastChoice
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.effects.GatherSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

class ChosenTypeSelectionTest : ScenarioTestBase() {
    init {
        cardRegistry.register(card("Test Changeling") {
            manaCost = "{1}"
            typeLine = "Creature — Shapeshifter"
            keywords(Keyword.CHANGELING)
            power = 1
            toughness = 1
        })
        cardRegistry.register(card("Test Type Grant") {
            manaCost = "{U}"
            typeLine = "Enchantment"
            staticAbility {
                ability = GrantChosenSubtype(
                    filter = GroupFilter.AllCreaturesYouControl,
                    includeOwnedCardsOutsideBattlefield = true
                )
            }
        })

        fun TestGame.checkSelections(pool: List<EntityId>, type: String, expected: List<EntityId>) {
            val source = findPermanent("Test Type Grant")!!
            state = state.updateEntity(source) { it.withCastChoice(ChoiceSlot.CREATURE_TYPE, ChoiceValue.TextChoice(type)) }
            val context = EffectContext(
                sourceId = source, controllerId = player1Id, chosenCreatureType = type,
                pipeline = PipelineState(
                    storedCollections = mapOf("pool" to pool),
                    chosenValues = mapOf("choice" to type),
                    storedStringLists = mapOf("types" to listOf(type)),
                    storedSubtypeGroups = mapOf("groups" to listOf(setOf(type)))
                )
            )
            for (filter in listOf(
                GameObjectFilter.Creature,
                GameObjectFilter.Creature.withSubtype(type),
                GameObjectFilter.Creature.withChosenSubtype(),
                GameObjectFilter.Creature.withSubtypeFromVariable("choice"),
                GameObjectFilter.Creature.withSubtypeInStoredList("types"),
                GameObjectFilter.Creature.withSubtypeInEachStoredGroup("groups")
            )) {
                val result = this@ChosenTypeSelectionTest.services.effectExecutorRegistry.execute(
                    state, SelectFromCollectionEffect(
                        from = "pool", selection = SelectionMode.All, storeSelected = "selected",
                        filter = filter, matchChosenCreatureType = filter == GameObjectFilter.Creature
                    ), context
                )
                result.error shouldBe null
                withClue("$filter for $type") { result.updatedCollections["selected"] shouldBe expected }
            }
        }

        test("replacing creature types overrides printed subtypes and changeling") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Test Type Grant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Test Changeling")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val pool = listOf(game.findPermanent("Grizzly Bears")!!, game.findPermanent("Test Changeling")!!)
            game.state = game.state.addFloatingEffect(
                layer = Layer.TYPE,
                modification = SerializableModification.SetCreatureSubtypes(setOf("Elf")),
                affectedEntities = pool.toSet(),
                duration = Duration.EndOfTurn,
                context = EffectContext(sourceId = pool.first(), controllerId = game.player1Id)
            )
            game.checkSelections(pool, "Bear", emptyList())
            val snapshot = captureLastKnown(game.state, pool.last())
            val source = game.findPermanent("Test Type Grant")!!
            services.predicateEvaluator.matchesSnapshot(
                game.state, snapshot, GameObjectFilter.Creature.withChosenSubtype(),
                PredicateContext(controllerId = game.player1Id, sourceId = source)
            ) shouldBe false
            game.checkSelections(pool, "Elf", pool)
        }

        test("gathering preserves an empty projected group alongside a Changeling in hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Test Changeling")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bear = game.findPermanent("Grizzly Bears")!!
            val context = EffectContext(
                sourceId = bear, controllerId = game.player1Id,
                pipeline = PipelineState(storedCollections = mapOf("pool" to game.state.getHand(game.player1Id) + bear))
            )
            val state = game.state.addFloatingEffect(
                layer = Layer.TYPE,
                modification = SerializableModification.SetCreatureSubtypes(emptySet()),
                affectedEntities = setOf(bear),
                duration = Duration.EndOfTurn,
                context = context
            )
            val result = services.effectExecutorRegistry.execute(state, GatherSubtypesEffect("pool", "groups"), context)
            val groups = result.updatedSubtypeGroups.getValue("groups")
            groups.size shouldBe 2
            ("Bear" in groups.first()) shouldBe true
            groups.last() shouldBe emptySet()
            val filter = GameObjectFilter.Creature.withSubtypeInEachStoredGroup("groups")
            val predicateContext = PredicateContext(game.player1Id, storedSubtypeGroups = result.updatedSubtypeGroups)
            services.predicateEvaluator.matches(
                state, state.projectedState, state.getHand(game.player1Id).single(), filter, predicateContext
            ) shouldBe false
        }

        test("an alternate spell face uses its own subtypes with the existing battlefield projection") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Test Changeling")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val id = game.state.getHand(game.player1Id).single()
            val candidate = game.state.updateEntity(id) { entity ->
                val card = entity.get<CardComponent>()!!
                entity.with(card.copy(
                    typeLine = card.typeLine.copy(subtypes = setOf(Subtype.ELF)),
                    baseKeywords = emptySet()
                ))
            }
            val context = PredicateContext(game.player1Id)
            fun matches(type: String) = services.predicateEvaluator.matches(
                candidate, game.state.projectedState, id, GameObjectFilter.Creature.withSubtype(type), context
            )
            matches("Elf") shouldBe true
            matches("Bear") shouldBe false
        }

        test("grants follow ownership in the graveyard and changeling works for either player") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Test Type Grant")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInGraveyard(2, "Test Changeling")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val own = game.state.getGraveyard(game.player1Id)
            val theirs = game.state.getGraveyard(game.player2Id)
            val changeling = game.findCardsInGraveyard(2, "Test Changeling").single()
            game.checkSelections(own + theirs, "Elf", own + changeling)
            game.checkSelections(own + theirs, "bear", own + theirs)
        }
    }
}
