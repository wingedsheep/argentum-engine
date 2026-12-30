package com.wingedsheep.ai.engine

import com.wingedsheep.ai.draftsim.DraftsimData
import com.wingedsheep.ai.draftsim.DraftsimScorer
import com.wingedsheep.ai.draftsim.DraftsimSetTables
import com.wingedsheep.ai.draftsim.toScorerCard
import com.wingedsheep.ai.draftsim.withSynergyAxes
import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.mtg.sets.MtgSetCatalog
import com.wingedsheep.sdk.model.CardDefinition
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * Card asks: a payoff that names the kind of card it wants — "a noncreature spell", "an enchantment
 * spell", "artifact spells", "a creature with power 3 or greater" — is fed by exactly the cards that
 * filter matches, read off the printed cards rather than off a fixed list of axes.
 */
class CardAsksTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.distinctBy { it.name }.associateBy { it.name } }
    fun card(name: String): CardDefinition = byName[name] ?: error("'$name' is not in the corpus")
    fun read(name: String) = SynergyAxes.of(card(name))
    fun answers(asker: String, answer: String) = read(asker).asks.any { read(answer).answers(it) }

    test("a payoff asks with its own filter, and the printed cards that match answer it") {
        // "Whenever you cast a noncreature spell": every noncreature card, not only instants.
        read("Monastery Mentor").asks shouldHaveSize 1
        answers("Monastery Mentor", "Bonesplitter") shouldBe true
        answers("Monastery Mentor", "Pacifism") shouldBe true
        answers("Monastery Mentor", "Lightning Bolt") shouldBe true
        answers("Monastery Mentor", "Grizzly Bears") shouldBe false
        // Prowess is the same ask.
        answers("Monastery Swiftspear", "Pacifism") shouldBe true
        // "Whenever you cast an enchantment spell" / "Artifact spells you cast cost {1} less".
        answers("Sigil of the Empty Throne", "Pacifism") shouldBe true
        answers("Sigil of the Empty Throne", "Bonesplitter") shouldBe false
        answers("Etherium Sculptor", "Bonesplitter") shouldBe true
        answers("Etherium Sculptor", "Pacifism") shouldBe false
        // "Whenever another creature with power 3 or greater you control enters": printed power.
        answers("Garruk's Packleader", "Garruk's Packleader") shouldBe true
        answers("Garruk's Packleader", "Grizzly Bears") shouldBe false
    }

    test("a spell grant gated by artifact mana asks for mana-producing artifacts") {
        answers("Shadow the Hedgehog", "Sol Ring") shouldBe true
        answers("Shadow the Hedgehog", "Great Furnace") shouldBe true
        answers("Shadow the Hedgehog", "Bonesplitter") shouldBe false
        answers("Shadow the Hedgehog", "Llanowar Elves") shouldBe false
        answers("Shadow the Hedgehog", "Raging Goblin") shouldBe true
    }

    test("sacrifice or destruction rewards the kind of permanent that leaves") {
        answers("Jaws, Relentless Predator", "Bonesplitter") shouldBe true
        answers("Jaws, Relentless Predator", "Ornithopter") shouldBe false
    }

    test("a free-cycling static asks for the deck's cycling cards") {
        // New Perspectives: "you may pay {0} rather than pay cycling costs" — cycling and
        // typecycling cards feed it; a card with no cycling doesn't.
        read("New Perspectives").asks shouldHaveSize 1
        answers("New Perspectives", "Hieroglyphic Illumination") shouldBe true
        answers("New Perspectives", "Twisted Abomination") shouldBe true
        answers("New Perspectives", "Grizzly Bears") shouldBe false
    }

    test("a free-echo static asks for the deck's echo permanents") {
        // Thick-Skinned Goblin: "you may pay {0} rather than pay the echo cost for permanents you
        // control" — echo cards feed it, whatever their echo costs; a card with no echo doesn't.
        read("Thick-Skinned Goblin").asks shouldHaveSize 1
        answers("Thick-Skinned Goblin", "Mogg War Marshal") shouldBe true
        answers("Thick-Skinned Goblin", "Deepcavern Imp") shouldBe true
        answers("Thick-Skinned Goblin", "Grizzly Bears") shouldBe false
    }

    test("a discount scoped to one alternative cost asks for the cards that have that cost") {
        // Warbringer: "Dash costs you pay cost {2} less" cheapens only dash cards, so the deck's
        // dash cards feed it and a card without dash doesn't — not every spell, as an unscoped
        // "spells you cast cost {2} less" would read.
        read("Warbringer").asks shouldHaveSize 1
        answers("Warbringer", "Screamreach Brawler") shouldBe true
        answers("Warbringer", "Warbringer") shouldBe true
        answers("Warbringer", "Grizzly Bears") shouldBe false
    }

    test("an ask every deck answers is no ask") {
        // "Creatures you control get +1/+1": every limited deck feeds it.
        read("Glorious Anthem").asks.shouldBeEmpty()
        read("Lightning Bolt").asks.shouldBeEmpty()
        read("Grizzly Bears").asks.shouldBeEmpty()
        // Landfall: the deck's lands feed it.
        read("Lotus Cobra").asks.shouldBeEmpty()
        // "Other creatures you control have hexproof" beside its planeswalkers: never short of fuel.
        read("Shalai, Voice of Plenty").asks.shouldBeEmpty()
        // Treasures are tokens; no printed card in a deck is one.
        read("Goldspan Dragon").asks.shouldBeEmpty()
    }

    test("an answer with a payoff rider is never short of fuel") {
        // A Pacifism that exiles the creature when a Vehicle you control attacks.
        val brights = read("Caught in the Brights")
        brights.asks shouldHaveSize 1
        brights.standsAlone shouldBe true
        DeckSynergy.shortfall(listOf(brights)) shouldBe 0.0
        DeckSynergy.shortfall(listOf(read("Monastery Mentor"))) shouldBe read("Monastery Mentor").strength
    }

    test("a payoff is fed by the cards its filter matches, never by itself") {
        // Fed shares, before [DeckSynergy.fedPayoffs] weighs them by the payoff's strength.
        val strength = read("Monastery Mentor").strength
        fun fed(vararg names: String) = DeckSynergy.fedPayoffs(names.map(::read)) / strength
        fed("Monastery Mentor") shouldBe 0.0
        fed("Monastery Mentor", "Grizzly Bears", "Grizzly Bears", "Grizzly Bears") shouldBe 0.0
        fed("Monastery Mentor", "Bonesplitter", "Pacifism") shouldBe (2 / DeckSynergy.FEEDERS_WANTED).plusOrMinus(1e-9)
        fed("Monastery Mentor", "Bonesplitter", "Pacifism", "Lightning Bolt") shouldBe 1.0.plusOrMinus(1e-9)
    }

    test("beside a noncreature payoff, the pick scorer takes an artifact over an equal creature") {
        val names = listOf("Monastery Mentor", "Bonesplitter", "Grizzly Bears")
        val defs = names.map(::card)
        val plain = DraftsimSetTables(defs.associate { DraftsimData.nameKey(it.name) to 2.5 }, emptySet(), emptyMap())
        val pack = listOf(card("Bonesplitter"), card("Grizzly Bears")).map { it.toScorerCard() }
        val picks = listOf(card("Monastery Mentor").toScorerCard())
        fun gap(tables: DraftsimSetTables): Double {
            val scores = DraftsimScorer(tables).scoreBoosterAuto(pack, picks)
            return scores.getValue("Bonesplitter").total - scores.getValue("Grizzly Bears").total
        }
        gap(plain.withSynergyAxes(defs)) shouldBeGreaterThan gap(plain)
    }

    test("a count of your artifacts and the artifacts that pay for improvise ask for artifacts") {
        // "Loses life equal to the number of artifacts you control", "+X/-X where X is the number
        // of artifacts you control", "nonartifact spells you cast have improvise".
        for (asker in listOf("Tezzeret, Master of Metal", "Tezzeret the Schemer", "Inspiring Statuary")) {
            withClue("$asker asks ${read(asker).asks}") {
                answers(asker, "Bonesplitter") shouldBe true
                answers(asker, "Grizzly Bears") shouldBe false
            }
        }
        // The spells Statuary grants improvise to are every deck's: that grant asks for nothing.
        answers("Inspiring Statuary", "Lightning Bolt") shouldBe false
    }

    test("an end-step check for a planeswalker entering under your control asks for planeswalkers") {
        // Oath of Chandra / Oath of Liliana: "if a planeswalker entered the battlefield under your
        // control this turn" pays off only beside the deck's own planeswalkers.
        for (asker in listOf("Oath of Chandra", "Oath of Liliana")) {
            withClue("$asker asks ${read(asker).asks}") {
                answers(asker, "Chandra, Flamecaller") shouldBe true
                answers(asker, "Grizzly Bears") shouldBe false
                answers(asker, "Lightning Bolt") shouldBe false
            }
        }
    }
    test("a trigger on activating your artifacts' abilities asks for artifacts") {
        // Kurkesh, Onakke Ancient: "whenever you activate an ability of an artifact" is fired only
        // by the deck's own artifacts.
        answers("Kurkesh, Onakke Ancient", "Bonesplitter") shouldBe true
        answers("Kurkesh, Onakke Ancient", "Grizzly Bears") shouldBe false
    }

    test("a trigger on an Aura becoming attached asks for Auras") {
        // Brood Keeper / Bramble Elemental: "whenever an Aura becomes attached to this creature".
        for (asker in listOf("Brood Keeper", "Bramble Elemental")) {
            withClue("$asker asks ${read(asker).asks}") {
                answers(asker, "Pacifism") shouldBe true
                answers(asker, "Bonesplitter") shouldBe false
                answers(asker, "Grizzly Bears") shouldBe false
            }
        }
    }

    test("an Aura buffing a host of one colour asks for the deck's creatures of that colour") {
        // Clout of the Dominus: "as long as enchanted creature is blue … as long as it is red …".
        withClue("asks ${read("Clout of the Dominus").asks}") {
            answers("Clout of the Dominus", "Merrow Wavebreakers") shouldBe true
            answers("Clout of the Dominus", "Grizzly Bears") shouldBe false
        }
    }
})
