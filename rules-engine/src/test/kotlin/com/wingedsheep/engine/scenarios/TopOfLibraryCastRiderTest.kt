package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `castThisWayRider` — the cast-this-way rider of a top-of-library cast permission, on both
 * [CastSpellTypesFromTopOfLibrary] ("If you cast a creature spell this way, it gains haste until end
 * of turn") and [PlayLandsAndCastFilteredFromTopOfLibrary] ("… that creature enters with an
 * additional +1/+1 counter on it"). The rider belongs to the permission, so it reaches only a spell
 * that permission could have authorized; a card cast off the top through a different permission
 * alone gets nothing, and a spell goes through one permission, so it gets one rider.
 */
class TopOfLibraryCastRiderTest : FunSpec({

    val hasteGranter = CardDefinition.creature(
        name = "Test Haste Granter",
        manaCost = ManaCost.parse("{1}"),
        subtypes = emptySet(),
        power = 1,
        toughness = 1,
        script = CardScript(
            staticAbilities = listOf(
                CastSpellTypesFromTopOfLibrary(
                    filter = GameObjectFilter.Creature.powerAtLeast(4),
                    castThisWayRider = ManaSpellRider.GrantsKeywordWhenSpent(Keyword.HASTE, GameObjectFilter.Creature),
                )
            )
        ),
    )
    val futureSight = CardDefinition.creature(
        name = "Test Future Sight",
        manaCost = ManaCost.parse("{1}"),
        subtypes = emptySet(),
        power = 1,
        toughness = 1,
        script = CardScript(staticAbilities = listOf(PlayFromTopOfLibrary)),
    )
    val citadel = CardDefinition.creature(
        name = "Test Citadel",
        manaCost = ManaCost.parse("{1}"),
        subtypes = emptySet(),
        power = 1,
        toughness = 1,
        script = CardScript(
            staticAbilities = listOf(
                PlayFromTopWithAlternativeCost(
                    withoutPayingManaCost = true,
                    additionalCost = AdditionalCost.PayLifeEqualToManaValueOfSpell,
                )
            )
        ),
    )
    val big = CardDefinition.creature("Test Big", ManaCost.parse("{1}"), emptySet(), 4, 4)
    val small = CardDefinition.creature("Test Small", ManaCost.parse("{1}"), emptySet(), 2, 2)

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(hasteGranter, futureSight, citadel, big, small))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true)
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Test Haste Granter")
        driver.putCreatureOnBattlefield(you, "Test Future Sight")
        return driver to you
    }

    fun castFromTop(driver: GameTestDriver, you: EntityId, name: String): EntityId {
        val top = driver.putCardOnTopOfLibrary(you, name)
        driver.giveColorlessMana(you, 1)
        driver.submit(CastSpell(you, top, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.bothPass()
        driver.state.getBattlefield(you).contains(top) shouldBe true
        return top
    }

    test("a spell the rider-bearing permission covers gains the keyword even when another permission also covers it") {
        val (driver, you) = setup()
        val top = castFromTop(driver, you, "Test Big")
        driver.state.projectedState.hasKeyword(top, Keyword.HASTE) shouldBe true
    }

    test("a spell cast off the top only through another permission gains nothing") {
        val (driver, you) = setup()
        val top = castFromTop(driver, you, "Test Small")
        driver.state.projectedState.hasKeyword(top, Keyword.HASTE) shouldBe false
    }

    test("a cast the engine routes through a payment-changing grant gains nothing") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(hasteGranter, citadel, big))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true)
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Test Haste Granter")
        driver.putCreatureOnBattlefield(you, "Test Citadel")
        val lifeBefore = driver.getLifeTotal(you)
        val top = driver.putCardOnTopOfLibrary(you, "Test Big")
        driver.submit(CastSpell(you, top, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.bothPass()
        driver.state.getBattlefield(you).contains(top) shouldBe true
        driver.getLifeTotal(you) shouldBe lifeBefore - 1
        driver.state.projectedState.hasKeyword(top, Keyword.HASTE) shouldBe false
    }

    // --- The counter rider of a filtered "play lands and cast … spells" permission ---

    val counterGranter = card("Test Counter Granter") {
        manaCost = "{1}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        staticAbility {
            ability = PlayLandsAndCastFilteredFromTopOfLibrary(
                spellFilter = GameObjectFilter.Any.withSubtype("Turtle"),
                castThisWayRider = ManaSpellRider.EntersWithCountersWhenSpent(GameObjectFilter.Creature),
            )
        }
    }
    val turtle = card("Test Turtle") {
        manaCost = "{1}"
        typeLine = "Creature — Turtle"
        power = 4
        toughness = 4
        morph = "{1}"
    }
    val kindredRelic = card("Test Turtle Relic") {
        manaCost = "{1}"
        typeLine = "Kindred Artifact — Turtle"
    }

    fun counterGame(vararg permanents: String): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(hasteGranter, futureSight, counterGranter, turtle, kindredRelic, small))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true)
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        permanents.forEach { driver.putCreatureOnBattlefield(you, it) }
        return driver to you
    }

    fun counters(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("a creature spell cast through the permission enters with the counter") {
        val (driver, you) = counterGame("Test Counter Granter")
        counters(driver, castFromTop(driver, you, "Test Turtle")) shouldBe 1
    }

    test("the counter still arrives when the granting permanent leaves before the spell resolves") {
        val (driver, you) = counterGame()
        val granter = driver.putCreatureOnBattlefield(you, "Test Counter Granter")
        val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
        driver.giveColorlessMana(you, 1)
        driver.submit(CastSpell(you, top, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.moveToGraveyard(granter)
        driver.bothPass()
        driver.state.getBattlefield(you).contains(top) shouldBe true
        counters(driver, top) shouldBe 1
    }

    test("a creature spell cast from the top only through another permission gets no counter") {
        val (driver, you) = counterGame("Test Counter Granter", "Test Future Sight")
        counters(driver, castFromTop(driver, you, "Test Small")) shouldBe 0
    }

    test("a granting permanent that arrives after the cast gives nothing") {
        val (driver, you) = counterGame("Test Future Sight")
        val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
        driver.giveColorlessMana(you, 1)
        driver.submit(CastSpell(you, top, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.putCreatureOnBattlefield(you, "Test Counter Granter")
        driver.bothPass()
        counters(driver, top) shouldBe 0
    }

    test("a creature spell cast from hand gets no counter") {
        val (driver, you) = counterGame("Test Counter Granter")
        val inHand = driver.putCardInHand(you, "Test Turtle")
        driver.giveColorlessMana(you, 1)
        driver.submit(CastSpell(you, inHand, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.bothPass()
        counters(driver, inHand) shouldBe 0
    }

    test("a noncreature spell the permission allows gets no counter") {
        val (driver, you) = counterGame("Test Counter Granter")
        counters(driver, castFromTop(driver, you, "Test Turtle Relic")) shouldBe 0
    }

    test("two such permissions give one counter: the spell is cast through one of them") {
        val (driver, you) = counterGame("Test Counter Granter", "Test Counter Granter")
        counters(driver, castFromTop(driver, you, "Test Turtle")) shouldBe 1
    }

    // Both granters cover a 4-power Turtle: the spell is cast through one permission, of the
    // caster's choosing. Both battlefield orders, so the order can't be what decides.
    for (granters in listOf(
        listOf("Test Counter Granter", "Test Haste Granter"), listOf("Test Haste Granter", "Test Counter Granter")
    )) {
        for (chooseHaste in listOf(true, false)) {
            test("different riders are offered as separate casts (${granters.first()} first, haste = $chooseHaste)") {
                val (driver, you) = counterGame(*granters.toTypedArray())
                val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
                driver.giveColorlessMana(you, 1)
                val offers = driver.legalActions(you)
                    .filter { (it.action as? CastSpell)?.let { cast -> cast.cardId == top && !cast.castFaceDown } == true }
                offers.map { it.description }.toSet() shouldBe setOf(
                    "Cast Test Turtle (it gains haste until end of turn)",
                    "Cast Test Turtle (that creature enters with an additional +1/+1 counter on it)",
                )
                val picked = offers.single { ("haste" in it.description) == chooseHaste }.action as CastSpell
                driver.submit(picked.copy(paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
                driver.bothPass()
                driver.state.projectedState.hasKeyword(top, Keyword.HASTE) shouldBe chooseHaste
                counters(driver, top) shouldBe if (chooseHaste) 0 else 1
            }
        }
    }

    test("a cast that names no rider still gets exactly one") {
        val (driver, you) = counterGame("Test Counter Granter", "Test Haste Granter")
        val top = castFromTop(driver, you, "Test Turtle")
        val hasHaste = driver.state.projectedState.hasKeyword(top, Keyword.HASTE)
        (counters(driver, top) == 1) shouldBe !hasHaste
    }

    test("naming a rider no permission supplies gives nothing") {
        val (driver, you) = counterGame("Test Future Sight")
        val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
        driver.giveColorlessMana(you, 1)
        driver.submit(
            CastSpell(
                you, top, paymentStrategy = PaymentStrategy.FromPool,
                topLibraryCastRider = ManaSpellRider.EntersWithCountersWhenSpent(GameObjectFilter.Creature, count = DynamicAmount.Fixed(5)),
            )
        ).error shouldBe null
        driver.bothPass()
        counters(driver, top) shouldBe 0
    }

    test("a single rider leaves the one plain cast offer") {
        val (driver, you) = counterGame("Test Counter Granter")
        val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
        driver.giveColorlessMana(you, 1)
        driver.legalActions(you).map { it.action }.filterIsInstance<CastSpell>()
            .filter { it.cardId == top && !it.castFaceDown }.map { it.topLibraryCastRider } shouldBe listOf(null)
    }

    test("a card cast face down isn't a Turtle spell, so it wasn't cast through the permission") {
        val (driver, you) = counterGame("Test Counter Granter", "Test Future Sight")
        val top = driver.putCardOnTopOfLibrary(you, "Test Turtle")
        driver.giveColorlessMana(you, 3)
        driver.submit(CastSpell(you, top, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.bothPass()
        driver.state.getBattlefield(you).contains(top) shouldBe true
        counters(driver, top) shouldBe 0
    }

    test("the rider reads as the printed sentence") {
        (counterGranter.script.staticAbilities.single() as PlayLandsAndCastFilteredFromTopOfLibrary).description
            .substringAfter("library. ") shouldBe
            "If you cast a creature spell this way, that creature enters with an additional +1/+1 counter on it."
        hasteGranter.script.staticAbilities.single().description.substringAfter("library. ") shouldBe
            "If you cast a creature spell this way, it gains haste until end of turn."
    }
})
