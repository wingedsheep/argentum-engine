package com.wingedsheep.engine.registry

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardFace
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.ScryfallMetadata
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

/**
 * Overlay semantics: a registry built with a `parent` resolves its own entries first and defers the
 * rest, which is how a replay stacks the card definitions it was recorded with over the live corpus
 * (`ReplayCardPin`). The interesting cases are all about *partial* shadowing — an overlay pins the
 * handful of cards a game touched, so almost every lookup has to fall through, and the ones that
 * don't must not drag the parent's stale answer along with them.
 */
class CardRegistryTest : FunSpec({

    fun bear(name: String, power: Int, collectorNumber: String? = null) = CardDefinition.creature(
        name = name,
        manaCost = ManaCost.parse("{1}{G}"),
        subtypes = setOf(Subtype.BEAR),
        power = power,
        toughness = power,
        metadata = ScryfallMetadata(collectorNumber = collectorNumber),
    )

    fun forest(collectorNumber: String? = null) = CardDefinition.basicLand(
        name = "Forest",
        subtype = Subtype.FOREST,
        metadata = ScryfallMetadata(collectorNumber = collectorNumber),
    )

    fun land(name: String, typeLine: String = "Land") = CardDefinition(
        name = name,
        manaCost = ManaCost.ZERO,
        typeLine = TypeLine.parse(typeLine),
    )

    fun typedCreature(name: String, typeLine: String) = CardDefinition(
        name = name,
        manaCost = ManaCost.ZERO,
        typeLine = TypeLine.parse(typeLine),
        creatureStats = CreatureStats(1, 1),
    )

    fun power(card: CardDefinition?) = card?.creatureStats?.power

    test("an independently registered card keeps its catalog entry even when a face shares its name") {
        val card = bear("Front", 2).copy(backFace = land("Other"))
        val standalone = bear("Other", 3)
        val registry = CardRegistry().apply { register(card) }
        registry.primaryCards().toList() shouldBe listOf(card)
        registry.cardNamesIn(CardNamePool.LAND) shouldBe setOf("Other")

        val overlay = CardRegistry(registry).apply { register(standalone) }
        overlay.primaryCards().map { it.name }.toSet() shouldBe setOf("Front", "Other")
        for (order in listOf(listOf(card, standalone), listOf(standalone, card))) {
            registry.clear()
            registry.register(order)
            registry.primaryCards().toList() shouldContainExactlyInAnyOrder listOf(card, standalone)
            registry.getCard("Other") shouldBe standalone
        }
    }

    test("an overlay shadows the parent by name and falls through for everything else") {
        val live = CardRegistry().apply { register(listOf(bear("Grizzly Bears", 5), forest())) }
        val overlay = CardRegistry(parent = live).apply { register(bear("Grizzly Bears", 2)) }

        power(overlay.getCard("Grizzly Bears")) shouldBe CharacteristicValue.Fixed(2)
        overlay.getCard("Forest")?.name shouldBe "Forest"
        overlay.getCard("Nonexistent Card").shouldBeNull()
        overlay.hasCard("Forest") shouldBe true
    }

    test("registering into an overlay never mutates the parent") {
        val live = CardRegistry().apply { register(bear("Grizzly Bears", 5)) }
        CardRegistry(parent = live).apply { register(listOf(bear("Grizzly Bears", 2), bear("Pin Bear", 1))) }

        power(live.getCard("Grizzly Bears")) shouldBe CharacteristicValue.Fixed(5)
        live.getCard("Pin Bear").shouldBeNull()
        live.size shouldBe 1
    }

    test("size and allCardNames report the union, counting a shadowed name once") {
        val live = CardRegistry().apply { register(listOf(bear("Grizzly Bears", 5), forest())) }
        val overlay = CardRegistry(parent = live).apply {
            register(listOf(bear("Grizzly Bears", 2), bear("Pin Bear", 1)))
        }

        overlay.allCardNames() shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Forest", "Pin Bear")
        overlay.size shouldBe 3
        live.size shouldBe 2
    }

    test("a name is a land name if either layer says so, and shadowing can take it away") {
        val live = CardRegistry().apply { register(listOf(forest(), bear("Grizzly Bears", 5))) }

        CardRegistry(parent = live).apply { register(bear("Pin Bear", 1)) }
            .cardNamesIn(CardNamePool.LAND) shouldContainExactly listOf("Forest")

        // The overlay redefines Forest as a creature: the parent's land entry is shadowed, not merged.
        CardRegistry(parent = live).apply { register(bear("Forest", 1)) }
            .cardNamesIn(CardNamePool.LAND) shouldBe emptySet()
    }

    test("getCardsByName keeps parent printings the overlay never pinned, overlay first") {
        val live = CardRegistry().apply { register(listOf(forest("196"), forest("197"))) }
        val overlay = CardRegistry(parent = live).apply { register(forest("196")) }

        val variants = overlay.getCardsByName("Forest")
        variants.map { it.metadata.collectorNumber } shouldContainExactly listOf("196", "197")
        // The pinned 196 is the overlay's own object, not the parent's.
        (variants[0] === overlay.getCard("Forest#196")) shouldBe true
    }

    test("a root registry is unaffected by the parent-aware branches") {
        val live = CardRegistry().apply { register(listOf(bear("Grizzly Bears", 5), forest())) }

        live.size shouldBe 2
        live.allCardNames() shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Forest")
        live.cardNamesIn(CardNamePool.LAND) shouldContainExactly listOf("Forest")
        live.getCard("Grizzly Bears")?.name shouldBe "Grizzly Bears"
    }

    test("the nonbasic-land pool offers lands without the Basic supertype, across both layers") {
        val live = CardRegistry().apply {
            register(listOf(forest(), land("Wastes", "Basic Land"), land("Field of Ruin"), bear("Grizzly Bears", 2)))
        }
        val overlay = CardRegistry(parent = live).apply { register(land("Okina, Temple to the Grandfathers", "Legendary Land")) }

        live.cardNamesIn(CardNamePool.NONBASIC_LAND) shouldContainExactly listOf("Field of Ruin")
        overlay.cardNamesIn(CardNamePool.NONBASIC_LAND) shouldContainExactlyInAnyOrder listOf("Field of Ruin", "Okina, Temple to the Grandfathers")
        overlay.cardNamesIn(CardNamePool.LAND) shouldContainExactlyInAnyOrder listOf("Forest", "Wastes", "Field of Ruin", "Okina, Temple to the Grandfathers")
    }

    test("the artifact pool offers every card whose type line includes Artifact, across both layers") {
        val relic = land("Darksteel Relic", "Artifact")
        val live = CardRegistry().apply { register(listOf(forest(), relic, bear("Grizzly Bears", 2))) }
        val overlay = CardRegistry(parent = live).apply { register(land("Sol Ring", "Artifact")) }

        live.cardNamesIn(CardNamePool.ARTIFACT) shouldContainExactly listOf("Darksteel Relic")
        overlay.cardNamesIn(CardNamePool.ARTIFACT) shouldContainExactlyInAnyOrder listOf("Darksteel Relic", "Sol Ring")
        // The overlay redefines the relic as a non-artifact: its parent entry is shadowed, not merged.
        CardRegistry(parent = live).apply { register(bear("Darksteel Relic", 1)) }
            .cardNamesIn(CardNamePool.ARTIFACT) shouldBe emptySet()
    }

    test("the nonartifact-nonland pool drops artifacts, lands and artifact lands, across both layers") {
        val live = CardRegistry().apply {
            register(listOf(forest(), land("Darksteel Relic", "Artifact"), land("Seat of the Synod", "Artifact Land"), bear("Grizzly Bears", 2)))
        }
        val overlay = CardRegistry(parent = live).apply { register(bear("Hill Giant", 4)) }

        live.cardNamesIn(CardNamePool.NONARTIFACT_NONLAND) shouldContainExactly listOf("Grizzly Bears")
        overlay.cardNamesIn(CardNamePool.NONARTIFACT_NONLAND) shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Hill Giant")
    }

    test("the noncreature-nonland pool drops creatures, lands and artifact creatures, keeps noncreature artifacts") {
        val live = CardRegistry().apply {
            register(listOf(forest(), land("Darksteel Relic", "Artifact"), typedCreature("Ornithopter", "Artifact Creature"), bear("Grizzly Bears", 2)))
        }
        val overlay = CardRegistry(parent = live).apply { register(land("Sol Ring", "Artifact")) }

        live.cardNamesIn(CardNamePool.NONCREATURE_NONLAND) shouldContainExactly listOf("Darksteel Relic")
        overlay.cardNamesIn(CardNamePool.NONCREATURE_NONLAND) shouldContainExactlyInAnyOrder listOf("Darksteel Relic", "Sol Ring")
    }

    test("the creature pool offers creature names, artifact creatures included, across both layers") {
        val live = CardRegistry().apply {
            register(listOf(forest(), land("Darksteel Relic", "Artifact"), typedCreature("Dryad Arbor", "Land Creature — Forest Dryad"), bear("Grizzly Bears", 2)))
        }
        val overlay = CardRegistry(parent = live).apply { register(typedCreature("Ornithopter", "Artifact Creature — Thopter")) }

        live.cardNamesIn(CardNamePool.CREATURE) shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Dryad Arbor")
        overlay.cardNamesIn(CardNamePool.CREATURE) shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Dryad Arbor", "Ornithopter")
    }

    test("a split card offers each half by its own type, an adventurer its Adventure too, and never both names at once") {
        fun face(name: String, types: String) = CardFace(name, ManaCost.ZERO, TypeLine.parse(types))
        val split = typedCreature("Grow // Ground", "Creature Land").copy(
            layout = CardLayout.SPLIT, cardFaces = listOf(face("Grow", "Creature"), face("Ground", "Land"))
        )
        val adventurer = bear("Bear Scout", 2).copy(
            layout = CardLayout.ADVENTURE, cardFaces = listOf(face("Scout Ahead", "Instant"))
        )
        val live = CardRegistry().apply { register(listOf(split, adventurer)) }

        live.cardNamesIn(CardNamePool.ANY) shouldContainExactlyInAnyOrder listOf("Grow", "Ground", "Bear Scout", "Scout Ahead")
        live.cardNamesIn(CardNamePool.LAND) shouldContainExactly listOf("Ground")
        live.cardNamesIn(CardNamePool.CREATURE) shouldContainExactlyInAnyOrder listOf("Grow", "Bear Scout")
        live.cardNamesIn(CardNamePool.NONCREATURE_NONLAND) shouldContainExactly listOf("Scout Ahead")
        // Redefining the card takes its halves' names with it.
        CardRegistry(parent = live).apply { register(bear("Grow // Ground", 1)) }
            .cardNamesIn(CardNamePool.LAND) shouldBe emptySet()
    }
})
