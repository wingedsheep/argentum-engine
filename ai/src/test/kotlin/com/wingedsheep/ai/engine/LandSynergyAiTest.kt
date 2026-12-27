package com.wingedsheep.ai.engine

import com.wingedsheep.ai.draftsim.DraftsimData
import com.wingedsheep.ai.draftsim.DraftsimDeckBuilder
import com.wingedsheep.ai.draftsim.DraftsimDeckScorer
import com.wingedsheep.ai.draftsim.DraftsimPoolCard
import com.wingedsheep.ai.draftsim.DraftsimScorer
import com.wingedsheep.ai.draftsim.DraftsimSetTables
import com.wingedsheep.ai.draftsim.toScorerCard
import com.wingedsheep.ai.draftsim.withSynergyAxes
import com.wingedsheep.ai.engine.evaluation.SynergyPresence
import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.LandSets
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * Lands that want other lands — the Urza lands, Loci, the Gate payoffs — read by [SynergyAxes] and
 * carried into draft picks, deck building ([LandSets]) and the board ([SynergyPresence]).
 */
class LandSynergyAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private val mine = "Urza's Mine"
    private val tower = "Urza's Tower"
    private val plant = "Urza's Power Plant"

    private fun card(name: String): CardDefinition = intents.definition(name) ?: error("'$name' is not registered")
    private fun read(name: String) = SynergyAxes.of(card(name))
    private fun deck(vararg names: String) = names.map { SynergyAxes.inDeck(card(it)) }
    private fun fed(payoff: String, vararg beside: String) =
        DeckSynergy.fedShare(read(payoff), DeckSynergy.counts(deck(payoff, *beside)))

    private fun landsPicked(room: Int, vararg names: String) =
        LandSets.pick(names.map(::card), emptyList(), room, SynergyAxes::inDeck).map { it.name }

    private fun tables(names: List<String>, rating: Double = 2.5): DraftsimSetTables {
        val defs = names.distinct().map(::card)
        return DraftsimSetTables(defs.associate { DraftsimData.nameKey(it.name) to rating }, emptySet(), emptyMap()).withSynergyAxes(defs)
    }

    /** How much more the pick scorer likes [wanted] than [other], both rated the same, over [pool]. */
    private fun pickGap(wanted: String, other: String, pool: List<String>): Double {
        val scores = DraftsimScorer(tables(pool + wanted + other))
            .scoreBoosterAuto(listOf(card(wanted), card(other)).map { it.toScorerCard() }, pool.map { card(it).toScorerCard() })
        return scores.getValue(wanted).total - scores.getValue(other).total
    }

    /** A red-green pool of one-pip creatures, which leave a few land slots to spare, with [lands] in it. */
    private fun pool(lands: List<String>): List<CardDefinition> =
        listOf("Grizzly Bears", "Runeclaw Bear", "Centaur Courser", "Hill Giant", "Goblin Piker", "Gray Ogre")
            .flatMap { name -> List(4) { card(name) } } + lands.map(::card)

    private fun heuristicLands(lands: List<String>): List<String> {
        val deck = buildHeuristicSealedDeck(pool(lands))
        withClue("$deck") { deck.values.sum() shouldBe 40 }
        return deck.filterKeys { it in lands }.flatMap { (name, n) -> List(n) { name } }
    }

    private fun draftsimLands(lands: List<String>): List<String> {
        val pool = pool(lands).mapIndexed { i, card -> DraftsimPoolCard(card.toScorerCard(), "id-$i") }
        // Rated above the set's baseline, or every colour pair ties and the first one named wins.
        val build = DraftsimDeckBuilder(tables(pool.map { it.card.name }, rating = 3.5)).buildDecks(pool, mode = "sealed").first()
        build.colors.toSet() shouldBe setOf("R", "G")
        val played = pool.filter { it.instanceId in build.deckInstanceIds }.map { it.card.name }
        withClue("$played ${build.basicsNeeded}") { played.size + build.basicsNeeded.values.sum() shouldBe 40 }
        return played.filter { it in lands }
    }

    private fun landMana(vararg lands: String): Double {
        val game = lands.fold(scenario().withPlayers()) { s, land -> s.withCardOnBattlefield(1, land) }.build()
        return SynergyPresence(intents).value(game.state, game.state.projectedState, game.player1Id, ownSeat = true)
    }

    init {
        test("an Urza land wants both of the others, and one of them is half of the ask") {
            fed(tower) shouldBe 0.0
            fed(tower, tower, tower, tower) shouldBe 0.0
            fed(tower, mine, mine, mine) shouldBe 0.5.plusOrMinus(1e-9)
            fed(tower, mine, mine, mine, plant, plant, plant) shouldBe 1.0.plusOrMinus(1e-9)
        }

        test("Cloudpost wants the other Loci") {
            fed("Cloudpost") shouldBe 0.0
            fed("Cloudpost", "Cloudpost", "Cloudpost", "Cloudpost") shouldBe 1.0.plusOrMinus(1e-9)
            fed("Cloudpost", "Forest", "Forest", "Forest") shouldBe 0.0
        }

        test("lands fill an ask that names a kind of land, and no broader one") {
            val gate = read("Azorius Guildgate")
            for (payoff in listOf("Guild Summit", "Gatebreaker Ram", "Archway Angel")) withClue(payoff) {
                read(payoff).asks.any(gate::answers) shouldBe true
                read(payoff).asks.any(read("Forest")::answers) shouldBe false
            }
            // Etherium Sculptor discounts artifact spells: an artifact land is no spell.
            read("Etherium Sculptor").asks.any(read("Seat of the Synod")::answers) shouldBe false
        }

        test("the pick scorer takes the missing piece, and the Gate beside a Gate payoff") {
            pickGap(plant, "Cloudpost", pool = listOf(mine, mine, tower, tower)) shouldBeGreaterThan 0.0
            pickGap("Azorius Guildgate", "Tranquil Cove", pool = listOf("Gatebreaker Ram", "Guild Summit")) shouldBeGreaterThan 0.0
        }

        test("a land set is played assembled or not at all, in the slots there are") {
            landsPicked(6, mine, mine, tower, tower, plant, plant) shouldContainExactlyInAnyOrder
                listOf(mine, mine, tower, tower, plant, plant)
            landsPicked(6, tower, tower, tower).shouldBeEmpty()
            landsPicked(6, mine, mine, tower, tower).shouldBeEmpty()
            landsPicked(2, mine, mine, tower, tower, plant, plant).shouldBeEmpty()
            // One Power Plant is not an assembled set, however many of the other two there are.
            landsPicked(7, mine, mine, mine, tower, tower, tower, plant).shouldBeEmpty()
            landsPicked(6, "Cloudpost", "Cloudpost", "Cloudpost", tower) shouldBe List(3) { "Cloudpost" }
        }

        test("both deck builders play an assembled set and leave a stray Tower out") {
            val loci = List(3) { "Cloudpost" }
            for ((builder, landsOf) in mapOf("heuristic" to ::heuristicLands, "draftsim" to ::draftsimLands)) withClue(builder) {
                landsOf(loci) shouldBe loci
                landsOf(loci + tower) shouldBe loci
                landsOf(listOf(tower)).shouldBeEmpty()
            }
        }

        test("a two-colour deck keeps seven sources of each colour") {
            val loci = List(4) { "Cloudpost" } + List(4) { "Glimmerpost" }
            heuristicLands(loci).size shouldBe 3
            draftsimLands(loci).size shouldBe 3
        }

        test("a land set feeds the deck score's spells but is no payoff in it") {
            fun score(spells: List<String>, lands: List<String>) =
                DraftsimDeckScorer(tables(spells + lands)).scoreNonlandSet(spells.map { card(it).toScorerCard() }, lands.map { card(it).toScorerCard() })
            val bears = List(20) { "Grizzly Bears" }
            score(bears, List(4) { "Cloudpost" }) shouldBe score(bears, emptyList())
            val rams = bears + List(3) { "Gatebreaker Ram" }
            score(rams, List(4) { "Azorius Guildgate" }) shouldBeGreaterThan score(rams, emptyList())
        }

        test("a set a {C} card has claimed part of is still completed") {
            val loci = List(3) { "Cloudpost" } + List(3) { "Glimmerpost" }
            val green = listOf("Grizzly Bears", "Runeclaw Bear", "Centaur Courser", "Alpine Grizzly", "Elvish Warrior", "Trained Armodon")
            val pool = (listOf("Thought-Knot Seer") + green.flatMap { name -> List(4) { name } } + loci).map(::card)
            val deck = buildHeuristicSealedDeck(pool)
            withClue("$deck") {
                deck["Thought-Knot Seer"] shouldBe 1
                deck.filterKeys { it in loci } shouldBe mapOf("Cloudpost" to 3, "Glimmerpost" to 3)
            }
        }

        test("the board counts the mana assembled lands make") {
            val perMana = SynergyPresence.LAND_MANA_VALUE
            landMana(tower) shouldBe 0.0
            landMana(tower, mine) shouldBe 0.0
            // Tower makes three, Mine and Power Plant two each: four beyond a land's one.
            landMana(tower, mine, plant) shouldBe (4 * perMana).plusOrMinus(1e-9)
            // Three Cloudposts make three each.
            landMana("Cloudpost", "Cloudpost", "Cloudpost") shouldBe (6 * perMana).plusOrMinus(1e-9)
            landMana("Forest", "Forest", "Forest") shouldBe 0.0
        }
    }
}
