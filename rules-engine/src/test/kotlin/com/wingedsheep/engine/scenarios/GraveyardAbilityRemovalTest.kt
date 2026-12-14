package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.mechanics.MayhemGrants
import com.wingedsheep.engine.mechanics.SneakWindow
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearthAbility
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveDredge
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveEscape
import com.wingedsheep.sdk.scripting.GraveyardCastKeyword
import com.wingedsheep.sdk.scripting.GraveyardCreaturesHaveSneak
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * `LoseAllAbilities.cardsInGraveyards()` — "Cards in graveyards lose all abilities": the order it and
 * a granted ability apply in (CR 613.7), what ends it, and the graveyard readers Yixlid Jailer's own
 * scenario test doesn't reach.
 */
class GraveyardAbilityRemovalTest : ScenarioTestBase() {

    private fun enchantment(name: String, ability: StaticAbility) =
        cardRegistry.register(card(name) {
            manaCost = "{B}"
            typeLine = "Enchantment"
            staticAbility { this.ability = ability }
        })

    private fun grantSpell(name: String, filter: TargetFilter, effect: (EffectTarget) -> Effect) =
        cardRegistry.register(card(name) {
            manaCost = "{B}"
            typeLine = "Instant"
            spell {
                val chosen = target(filter)
                this.effect = effect(chosen)
            }
        })

    init {
        enchantment("Test Muzzle", LoseAllAbilities.cardsInGraveyards())
        cardRegistry.register(card("Test Conditional Muzzle") {
            manaCost = "{B}"
            typeLine = "Enchantment"
            staticAbility {
                ability = LoseAllAbilities.cardsInGraveyards()
                condition = Conditions.LifeAtMost(10)
            }
        })
        enchantment("Test Wipe", LoseAllAbilities(GroupFilter(GameObjectFilter.Enchantment)))

        val instants = GameObjectFilter.InstantOrSorcery
        enchantment("Grant Flashback", GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, instants))
        enchantment("Grant Escape", GraveyardCardsHaveEscape(instants))
        enchantment("Grant Unearth", GrantActivatedAbility(
            unearthAbility(ManaCost.parse("{B}")), GroupFilter(GameObjectFilter.Creature.ownedByYou()), Zone.GRAVEYARD
        ))
        enchantment("Grant Dredge", GraveyardCardsHaveDredge(GameObjectFilter.Creature, amount = 1))
        enchantment("Grant Mayhem", GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Mayhem, instants))
        enchantment("Grant Sneak", GraveyardCreaturesHaveSneak(ManaCost.parse("{B}")))

        grantSpell("Lend Flashback", TargetFilter.InstantOrSorceryInYourGraveyard) { Effects.GrantFlashback(it) }
        grantSpell("Lend Harmonize", TargetFilter.InstantOrSorceryInYourGraveyard) { Effects.GrantHarmonize(it) }
        grantSpell("Lend Escape", TargetFilter.InstantOrSorceryInYourGraveyard) { Effects.GrantEscape(it) }
        grantSpell("Lend Embalm", TargetFilter.CreatureInYourGraveyard) { Effects.GrantEmbalm(it) }
        grantSpell("Lend Recast", TargetFilter.CreatureInYourGraveyard) {
            Effects.GrantStaticAbility(MayCastFromGraveyard(filter = GameObjectFilter.Creature), it)
        }

        fun board() = scenario().withPlayers("P1", "P2")
            .withActivePlayer(1).inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .withLandsOnBattlefield(1, "Swamp", 8).withLandsOnBattlefield(1, "Mountain", 4)
            .withLandsOnBattlefield(1, "Forest", 4)

        fun TestGame.usesOf(card: EntityId): Int = getLegalActions(1).filter { it.isAffordable }.count { info ->
            when (val action = info.action) {
                is CastSpell -> action.cardId == card
                is ActivateAbility -> action.sourceId == card
                else -> false
            }
        }

        fun TestGame.graveyardCard(name: String) = findCardsInGraveyard(1, name).first()

        /** A game where [first] then [second] were cast and resolved, over a graveyard of one [cards] each. */
        fun castInOrder(first: String, second: String, cards: List<String> = listOf("Shock", "Grizzly Bears")): TestGame {
            val game = board().withCardInHand(1, first).withCardInHand(1, second)
                .withCardInHand(1, "Night's Whisper")
                .apply { cards.forEach { withCardInGraveyard(1, it) } }
                .apply { repeat(4) { withCardInLibrary(1, "Swamp") } }.build()
            for (name in listOf(first, second)) {
                val target = when {
                    !name.startsWith("Lend") -> null
                    name in setOf("Lend Embalm", "Lend Recast") -> "Grizzly Bears"
                    else -> "Shock"
                }
                val result = if (target == null) game.castSpell(1, name)
                else game.castSpellTargetingGraveyardCard(1, name, 1, target)
                withClue("cast $name") { result.error shouldBe null }
                game.resolveStack()
            }
            return game
        }

        context("an ability given to a graveyard card is lost to a later removal and survives an earlier one") {
            listOf(
                "Grant Flashback" to "Shock", "Grant Escape" to "Shock", "Grant Unearth" to "Grizzly Bears",
                "Lend Flashback" to "Shock", "Lend Harmonize" to "Shock", "Lend Escape" to "Shock",
                "Lend Embalm" to "Grizzly Bears", "Lend Recast" to "Grizzly Bears",
            ).forEach { (grant, card) ->
                test(grant) {
                    val before = castInOrder(grant, "Test Muzzle")
                    withClue("$grant first") { before.usesOf(before.graveyardCard(card)) shouldBe 0 }
                    val after = castInOrder("Test Muzzle", grant)
                    withClue("$grant second") { after.usesOf(after.graveyardCard(card)) shouldNotBe 0 }
                }
            }

            test("dredge, offered as the draw would happen") {
                fun offered(first: String, second: String): Boolean {
                    val game = castInOrder(first, second)
                    game.castSpell(1, "Night's Whisper").error shouldBe null
                    game.resolveStack()
                    return game.hasPendingDecision()
                }
                offered("Grant Dredge", "Test Muzzle") shouldBe false
                offered("Test Muzzle", "Grant Dredge") shouldBe true
            }

            test("mayhem and sneak, read where their windows are checked") {
                fun mayhem(first: String, second: String): Boolean {
                    val game = castInOrder(first, second)
                    val shock = game.graveyardCard("Shock")
                    return MayhemGrants.effectiveMayhem(
                        game.state, shock, cardRegistry.getCard("Shock"), game.player1Id, cardRegistry,
                        services.predicateEvaluator
                    ) != null
                }
                mayhem("Grant Mayhem", "Test Muzzle") shouldBe false
                mayhem("Test Muzzle", "Grant Mayhem") shouldBe true

                fun sneak(first: String, second: String): ManaCost? {
                    val game = castInOrder(first, second)
                    val bears = game.graveyardCard("Grizzly Bears")
                    return SneakWindow.effectiveSneakCost(
                        game.state, cardRegistry.getCard("Grizzly Bears")!!, bears, game.player1Id, cardRegistry
                    )
                }
                sneak("Grant Sneak", "Test Muzzle") shouldBe null
                sneak("Test Muzzle", "Grant Sneak") shouldBe ManaCost.parse("{B}")
            }
        }

        test("an effect that takes the source's abilities ends it whichever came first") {
            for (order in listOf("Test Muzzle" to "Test Wipe", "Test Wipe" to "Test Muzzle")) {
                val game = castInOrder(order.first, order.second, listOf("Think Twice"))
                withClue("$order") { game.state.projectedState.graveyardAbilitiesLostAt shouldBe null }
            }
        }

        test("a conditional source works only while its condition holds") {
            fun lost(life: Int): Boolean {
                val game = board().withLifeTotal(1, life).withCardOnBattlefield(1, "Test Conditional Muzzle")
                    .withCardInGraveyard(2, "Serra Angel").build()
                return game.state.projectedState.hasLostAbilitiesInGraveyard(
                    game.findCardsInGraveyard(2, "Serra Angel").single()
                )
            }
            lost(20) shouldBe false
            lost(10) shouldBe true
        }

        test("a graveyard entry replacement and a graveyard keyword-action replacement stop applying") {
            fun bonus(muzzled: Boolean): Int? {
                val game = board().withCardInGraveyard(1, "Dearly Departed").withCardInHand(1, "Village Cannibals")
                    .apply { if (muzzled) withCardOnBattlefield(1, "Test Muzzle") }.build()
                game.castSpell(1, "Village Cannibals").error shouldBe null
                game.resolveStack()
                return game.state.projectedState.getPower(game.findPermanent("Village Cannibals")!!)
            }
            bonus(muzzled = false) shouldBe 3
            bonus(muzzled = true) shouldBe 2

            val game = board().withCardInGraveyard(1, "Retriever Phoenix").withCardInHand(1, "Hunt for Specimens")
                .withCardOnBattlefield(1, "Test Muzzle").build()
            game.castSpell(1, "Hunt for Specimens").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Retriever Phoenix") shouldBe false
            withClue("not offered either") { (game.state.pendingDecision?.context?.sourceName == "Retriever Phoenix") shouldBe false }
        }

        test("a card permission restricted to one casting ability goes too") {
            for (name in listOf("Timeline Culler", "Tenacious Underdog")) {
                fun uses(muzzled: Boolean): Int {
                    val game = board().withCardInGraveyard(1, name)
                        .apply { if (muzzled) withCardOnBattlefield(1, "Test Muzzle") }.build()
                    return game.usesOf(game.graveyardCard(name))
                }
                withClue(name) {
                    uses(muzzled = false) shouldNotBe 0
                    uses(muzzled = true) shouldBe 0
                }
            }
        }

        test("filters read the card as having no abilities, and its types and cost as printed") {
            val game = board().withCardInGraveyard(1, "Krosan Tusker").withCardInHand(1, "Krosan Tusker")
                .withCardOnBattlefield(1, "Test Muzzle").build()
            fun matches(id: EntityId, filter: GameObjectFilter) = services.predicateEvaluator.matches(
                game.state, game.state.projectedState, id, filter, PredicateContext(controllerId = game.player1Id)
            )
            val buried = game.graveyardCard("Krosan Tusker")
            val held = game.findCardsInHand(1, "Krosan Tusker").single()
            matches(buried, GameObjectFilter.Any.withCycling()) shouldBe false
            matches(held, GameObjectFilter.Any.withCycling()) shouldBe true
            matches(buried, GameObjectFilter.Any.withCardPredicate(CardPredicate.HasNoAbilities)) shouldBe true
            matches(buried, GameObjectFilter.Creature.manaValueAtLeast(7)) shouldBe true
        }

        test("a card leaving the graveyard records the loss only while it applies") {
            fun flagged(muzzled: Boolean): Boolean {
                val game = board().withCardInGraveyard(1, "Golgari Brownscale").withCardInHand(1, "Raise Dead")
                    .apply { if (muzzled) withCardOnBattlefield(1, "Test Muzzle") }.build()
                game.castSpellTargetingGraveyardCard(1, "Raise Dead", 1, "Golgari Brownscale").error shouldBe null
                return game.resolveStack().flatMap { it.events }.filterIsInstance<ZoneChangeEvent>()
                    .single { it.fromZone == Zone.GRAVEYARD && it.toZone == Zone.HAND }.hadLostGraveyardAbilities
            }
            flagged(muzzled = false) shouldBe false
            flagged(muzzled = true) shouldBe true
        }

        test("permanents and cards in other zones keep their abilities") {
            val game = board().withCardOnBattlefield(1, "Test Muzzle").withCardOnBattlefield(1, "Serra Angel")
                .withCardInExile(1, "Serra Angel").build()
            val projected = game.state.projectedState
            projected.hasKeyword(game.findPermanent("Serra Angel")!!, Keyword.FLYING) shouldBe true
            projected.hasLostAbilitiesInGraveyard(game.state.getExile(game.player1Id).single()) shouldBe false
        }

        test("the SDK type takes no narrower graveyard form") {
            shouldThrow<IllegalArgumentException> { LoseAllAbilities(affectedZone = Zone.GRAVEYARD) }
            shouldThrow<IllegalArgumentException> {
                LoseAllAbilities(GroupFilter(GameObjectFilter.Any), exceptManaAbilities = true, affectedZone = Zone.GRAVEYARD)
            }
            shouldThrow<IllegalArgumentException> { LoseAllAbilities(affectedZone = Zone.HAND) }
            LoseAllAbilities.cardsInGraveyards().description shouldBe "Cards in graveyards lose all abilities"
        }
    }
}
