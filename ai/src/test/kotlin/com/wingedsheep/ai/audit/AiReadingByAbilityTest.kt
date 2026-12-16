package com.wingedsheep.ai.audit

import com.wingedsheep.ai.audit.AiReadingAudit.AbilityKind
import com.wingedsheep.ai.audit.AiReadingAudit.Check
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

/**
 * The per-ability reading the Assay explorer's "AI reading" panel shows: *where* each gap is (which
 * ability, step, target slot, reader) and what each reader did understand. The per-card flags it
 * folds to are pinned by [AiReadingAuditSnapshotTest] and the corpus ratchet; this pins the locations.
 */
class AiReadingByAbilityTest : FunSpec({

    val byName by lazy { MtgSetCatalog.all.flatMap { it.cards }.associateBy { it.name } }
    fun card(name: String) = byName[name] ?: error("'$name' is not in the corpus")

    test("a fully read spell reports what each reader understood") {
        val reading = AiReadingAudit.read(card("Lightning Bolt"))
        reading.readFully shouldBe true
        reading.flags shouldBe emptyList()
        val spell = reading.abilities.single()
        spell.ability.kind shouldBe AbilityKind.SPELL
        spell.readFully shouldBe true
        val polarity = spell.findings.single { it.check == Check.POLARITY }
        polarity.target shouldBe 1
        polarity.reason shouldContain "harmful"
        spell.findings.single { it.check == Check.INTENT }.reason shouldContain "removal"
    }

    test("a polarity gap names the target slot and the step that left it unread") {
        // A flicker of one of our own creatures (exile it, then return it) still has no polarity
        // reading: the exile half alone would read as removal aimed at the wrong side.
        val reading = AiReadingAudit.read(card("Cloudshift"))
        val gaps = reading.abilities.single { it.ability.kind == AbilityKind.SPELL }
            .findings.filter { it.check == Check.POLARITY && !it.read }
        gaps.map { it.effectType } shouldContainExactly listOf("MoveToZoneEffect")
        gaps.forEach {
            it.target shouldBe 1
            it.reason shouldBe "target 1: can't tell if this helps or hurts"
            it.step.shouldNotBeNull()
            it.flag.shouldNotBeNull().key shouldBe "polarity: ${it.effectType}"
        }
    }

    test("an intent gap points at the ability and step, and the flags fold back to the audit's") {
        // "At the beginning of your upkeep, discard a card at random. If you discard a creature card
        // this way, return it … unless any player pays 5 life": its one trigger is still unread for intent.
        // The random discard out of its own hand is its drawback and needs none; the punisher return does.
        val c = card("Aether Rift")
        val reading = AiReadingAudit.read(c)
        val intent = reading.abilities.single().findings.filter { it.check == Check.INTENT }
        intent.forEach {
            it.read shouldBe false
            it.reason shouldBe "no intent: the AI doesn't know what this effect is for"
        }
        intent.map { it.effectType } shouldContainExactly listOf("AnyPlayerMayPayEffect")
        reading.flags shouldBe AiReadingAudit.audit(c)
    }

    test("combat and timing gaps are placed on the activated ability that has them") {
        // "{T}: Another target creature you control gains protection from the card type of your
        // choice until end of turn."
        val reading = AiReadingAudit.read(card("Pippin, Guard of the Citadel"))
        val activated = reading.abilities.filter { it.ability.kind == AbilityKind.ACTIVATED }
        val ability = activated.single { a -> a.findings.any { it.check == Check.COMBAT } }
        ability.readFully shouldBe false
        ability.ability.title shouldBe "Activated ability ${ability.ability.number}"
        ability.findings.filter { it.check == Check.COMBAT && !it.read }.map { it.effectType } shouldBe listOf("GrantProtectionFromChosenCardTypeEffect")
        ability.findings.filter { it.check == Check.TIMING && !it.read }.map { it.effectType } shouldBe listOf("GrantProtectionFromChosenCardTypeEffect")
        ability.findings.first { it.check == Check.TIMING && !it.read }.reason shouldBe "no timing for this until-end-of-turn effect"
    }

    test("a combat-damage shield on each player needs no hold, like a single shield") {
        // Commencement of Festivities: ForEachPlayer(each) { prevent combat damage to that player }.
        val reading = AiReadingAudit.read(card("Commencement of Festivities"))
        reading.abilities.flatMap { it.findings }.filter { it.check == Check.TIMING }.map { it.read }.toSet() shouldBe setOf(true)
    }

    test("a can't-attack-or-block activation is read whole: the crack-back sees it, the restriction window times it") {
        val reading = AiReadingAudit.read(card("Alchemist's Vial"))
        val ability = reading.abilities.single { it.ability.kind == AbilityKind.ACTIVATED }
        ability.readFully shouldBe true
        ability.findings.filter { it.check == Check.COMBAT }.map { it.reason } shouldBe listOf("combat sees this blocking change")
        ability.findings.filter { it.check == Check.TIMING }.map { it.read }.toSet() shouldBe setOf(true)
        // The draw-on-entry trigger is read: the AI knows what it is for.
        reading.abilities.single { it.ability.kind == AbilityKind.TRIGGERED }.readFully shouldBe true
    }

    test("an Aura's host reading sits on the spell, and static abilities are listed but not checked") {
        val reading = AiReadingAudit.read(card("Pacifism"))
        val spell = reading.abilities.single { it.ability.kind == AbilityKind.SPELL }
        spell.findings.single().reason shouldBe "enchant target: reads as harmful — aimed at an opponent's side"
        reading.abilities.filter { it.ability.kind == AbilityKind.STATIC }.forEach {
            it.checked shouldBe false
            it.findings shouldBe emptyList()
        }
        reading.readFully shouldBe true
    }

    test("a static that only changes the card's own casting cost is part of the card, not an unread ability") {
        val reading = AiReadingAudit.read(card("Hollow One"))
        reading.abilities.single { it.ability.kind == AbilityKind.STATIC }.body shouldBe true
        AiCardRating.of(card("Hollow One"), listOf("HOU")).intent.unrecognised shouldBe false
    }

    test("a counter on its own source needs no intent, and reads as understood rather than unchecked") {
        val reading = AiReadingAudit.read(card("Ajani's Pridemate"))
        reading.readFully shouldBe true
        val trigger = reading.abilities.single { it.ability.kind == AbilityKind.TRIGGERED }
        trigger.checked shouldBe true
        trigger.findings.single { it.check == Check.INTENT }.reason shouldContain "needs no intent"
    }

    test("a loyalty counter on each planeswalker we control needs no intent") {
        AiReadingAudit.read(card("Way of the Mentor")).readFully shouldBe true
        AiReadingAudit.read(card("Way of the Necromancer")).readFully shouldBe true
    }

    test("a marker counter on each permanent of ours needs no intent") {
        // "Put a spore counter on each Fungus you control": fuel for the Fungi's own spore abilities.
        val sporesower = AiReadingAudit.read(card("Sporesower Thallid"))
        sporesower.readFully shouldBe true
        sporesower.abilities.single { it.ability.kind == AbilityKind.TRIGGERED }
            .findings.single { it.check == Check.INTENT }.reason shouldContain "needs no intent"
    }

    test("a permanent untapping itself, or a chosen target our side can fill, needs no intent") {
        val monolith = AiReadingAudit.read(card("Basalt Monolith"))
        monolith.readFully shouldBe true
        monolith.abilities.filter { it.ability.kind == AbilityKind.ACTIVATED }
            .flatMap { it.findings }.single { it.check == Check.INTENT }.reason shouldContain "needs no intent"
        // Arbor Elf's "untap target Forest" reads as ramp (TargetedUntapReadingTest); an untap of any
        // player's artifact or creature (Aphetto Alchemist) is a gift the AI aims at its own side.
        AiReadingAudit.read(card("Aphetto Alchemist")).readFully shouldBe true
    }

    test("a creature shifting its own P/T needs no intent, and a -N/-0 on a target reads as a combat effect") {
        val giant = AiReadingAudit.read(card("Flowstone Giant"))
        giant.readFully shouldBe true
        giant.abilities.filter { it.ability.kind == AbilityKind.ACTIVATED }
            .flatMap { it.findings }.single { it.check == Check.INTENT }.reason shouldContain "needs no intent"
        AiReadingAudit.audit(card("Dizzy Spell")).map { it.key }.filter { "ModifyStatsEffect" in it } shouldBe emptyList()
    }

    test("an upkeep cost its controller pays or sacrifices for needs no intent, and an opponent's tax on our draw reads as the draw") {
        val djinn = AiReadingAudit.read(card("Drifting Djinn"))
        djinn.readFully shouldBe true
        djinn.abilities.single { it.ability.kind == AbilityKind.TRIGGERED }
            .findings.single { it.check == Check.INTENT }.reason shouldContain "needs no intent"
        AiReadingAudit.audit(card("Rhystic Study")).map { it.key } shouldBe emptyList()
    }

    test("setting a player's life total needs no intent, like the gain or loss it is") {
        // Rule 119.5: the player gains or loses the difference — the same life the evaluator
        // prices on resolution as it does a life loss or damage to a player.
        for (name in listOf("Form of the Dinosaur", "Form of the Dragon", "Biorhythm")) {
            withClue(name) {
                AiReadingAudit.audit(card(name)).map { it.key }.filter { "SetLifeTotalEffect" in it } shouldBe emptyList()
            }
        }
        AiReadingAudit.read(card("Form of the Dinosaur")).readFully shouldBe true
    }

    test("a permanent removing counters from itself needs no intent, but removing them from a target stays flagged") {
        AiReadingAudit.read(card("Armageddon Clock")).readFully shouldBe true
        AiReadingAudit.read(card("Bloodletter Quill")).readFully shouldBe true
        AiReadingAudit.audit(card("Portent Tracker")).map { it.key } shouldContain "intent: RemoveCountersEffect"
    }

    test("a leaves-trigger returning what its permanent exiled needs no intent, and a return of our own stashed card into hand is recursion") {
        val ring = AiReadingAudit.read(card("Oblivion Ring"))
        ring.readFully shouldBe true
        ring.abilities.filter { it.ability.kind == AbilityKind.TRIGGERED }
            .flatMap { it.findings }.filter { it.check == Check.INTENT }
            .any { it.reason.contains("needs no intent") } shouldBe true
        // Hoarding Dragon's pile is the artifact it searched out of our own library, so its return
        // to "its owner's hand" is a recursion of our own card, read like Bane Alley Broker's.
        AiReadingAudit.read(card("Hoarding Dragon")).readFully shouldBe true
    }

    test("a return to hand chosen among its controller's own permanents needs no intent, and a bounce that reaches others reads as removal") {
        AiReadingAudit.read(card("Azorius Chancery")).readFully shouldBe true
        AiReadingAudit.read(card("Whitemane Lion")).readFully shouldBe true
        // "Put a creature you control on top of its owner's library": the same own-side drawback, sent to the library.
        AiReadingAudit.read(card("Nulltread Gargantuan")).readFully shouldBe true
        // "Return all attacking creatures to their owner's hand": a bounce-all, read as a sweeper.
        AiReadingAudit.audit(card("Aetherize")).map { it.key } shouldNotContain "intent: Pipeline(BattlefieldMatching→hand)"
        CardIntentAnalyzer.analyze(card("Aetherize")).tags shouldContain IntentTag.SWEEPER
        // Over each player, "you" is the player iterated: the opponent returns their own land — an edict-shaped bounce.
        AiReadingAudit.audit(card("Confounding Conundrum")).map { it.key } shouldNotContain "intent: ForEach>Pipeline(BattlefieldMatching→hand)"
    }

    test("a permanent setting its own base P/T needs no intent, and setting a target's reads as a combat enhancement") {
        AiReadingAudit.audit(card("Bramblefort Fink")).map { it.key } shouldNotContain "intent: SetBaseStatsEffect"
        AiReadingAudit.audit(card("Master of Winds")).map { it.key } shouldNotContain "intent: SetBaseStatsEffect"
        val squareUp = AiReadingAudit.read(card("Square Up"))
        squareUp.abilities.flatMap { it.findings }.filter { it.check == Check.INTENT }
            .any { it.read && it.reason.contains("makes a creature better in combat") } shouldBe true
    }

    test("a permanent changing its own creature types needs no intent") {
        AiReadingAudit.audit(card("Warden of the First Tree")).map { it.key } shouldNotContain "intent: SetCreatureSubtypesEffect"
        AiReadingAudit.audit(card("Ascendant Spirit")).map { it.key } shouldNotContain "intent: SetCreatureSubtypesEffect"
        AiReadingAudit.read(card("Warden of the First Tree")).readFully shouldBe true
    }
})
