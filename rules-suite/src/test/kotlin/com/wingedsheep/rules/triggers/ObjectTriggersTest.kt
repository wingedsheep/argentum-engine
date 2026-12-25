package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** What sets off triggers about permanents, cards and spells: moving, tapping, counters, attachments and targeting. */
class ObjectTriggersTest : RulesTest({

    val creatures = Filter.Creature
    val any = Filter.Any
    val bear = creature(2, 2)

    section("Moving between zones") {
        fires("permanents enter together", Triggers.oneOrMore(creatures).enter()) {
            you.does(Effects.CreateToken(1, 1, count = 3, creatureTypes = setOf("Rat")))
        }
        fires("your creatures die together", Triggers.oneOrMore(creatures).die()) {
            repeat(2) { you.controls(bear) }
            you.does(Effects.DestroyAll(creatures))
        }
        fires("creatures leave without dying", Triggers.oneOrMore(creatures.youControl()).leaveWithoutDying()) {
            you.does(you.controls(bear)) { Effects.ReturnToHand(it) }
            you.does(you.controls(bear)) { Effects.Destroy(it) }
        }
        fires("cards leave your graveyard", Triggers.oneOrMore(creatures).leaveYourGraveyard()) {
            you.does(you.hasInGraveyard(bear)) { Effects.Exile(it) }
        }
        fires("cards are exiled", Triggers.oneOrMore(creatures).putIntoExile(), theirs = 1) { you.does(you.controls(bear)) { Effects.Exile(it) } }
        fires("cards are put into your graveyard", Triggers.oneOrMore(creatures).putIntoYourGraveyard()) { you.does(you.controls(bear)) { Effects.Destroy(it) } }
        fires("cards are put into your graveyard, and a token isn't one", Triggers.oneOrMore(creatures).putIntoYourGraveyard(), times = 0) {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            you.does(Effects.DestroyAll(creatures))
        }
        fires("cards are milled", Triggers.oneOrMore(Filter.Land).putIntoYourGraveyard(fromLibrary = true)) { you.does(Patterns.Library.mill(3)) }
        fires("you sacrifice a permanent", Triggers.you.sacrifices(creatures)) {
            you.controls(bear)
            you.does(Effects.Sacrifice(creatures, 1, EffectTarget.Controller))
        }
        fact("destroyed by an opponent, and not by you") {
            you.controls(enchantment { countsEach(Triggers.a(Filter.Artifact.youControl()).leaves(destroyedByOpponent = true)) })
            val (one, other) = List(2) { you.controls(artifact()) }
            you.does(one) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 0
            opponent.does(other) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("put into a graveyard by an opponent's effect, and not by yours") {
            you.controls(enchantment { countsEach(Triggers.a(Filter.Land.youControl()).dies(movedByOpponentEffect = true)) })
            val (one, other) = List(2) { you.controls(land()) }
            you.does(one) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 0
            opponent.does(other) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        itself("exiled to craft something", Triggers.self.leaves(to = Zone.EXILE, asCraftMaterial = true)) { gnome ->
            val wheel = you.controls(CardDefinition.doubleFacedPermanent(artifact { craft(Filter.Creature, "{1}", count = 1) }, artifact()))
            you.activates(wheel, paying = "{1}") { copy(costPayment = costs(exiling = listOf(gnome))) }
        }
        itself("sacrificed to cast something with emerge", Triggers.self.leaves(asEmergeSacrifice = true)) { gnome ->
            you.casts(creature(5, 5, cost = "{7}") { emerge("{5}") }, paying = "{5}",
                with = via(AlternativeCostType.EMERGE, costs(sacrificing = listOf(gnome))))
        }
    }

    section("Tapping and mana") {
        itself("it becomes tapped", Triggers.self.becomesTapped()) { you.does(it) { Effects.Tap(it) } }
        itself("it becomes untapped", Triggers.self.becomesUntapped()) { bear ->
            you.does(bear) { Effects.Tap(it) }
            you.does(bear) { Effects.Untap(it) }
        }
        fires("you tap a land for mana", Triggers.you.tapsLandForMana()) { you.activates(you.controls(land("Basic Land — Forest"))) }
        itself("its mana ability resolves", Triggers.self.manaAbilityResolves(), text = {
            activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddMana(Color.GREEN) }
        }) { you.activates(it) }
        fires("you expend 4", Triggers.you.expends(4)) { repeat(3) { you.resolves(artifact("{2}")) } }
        fires("a creature becomes tapped other than by attacking", Triggers.a(Filter.Creature).becomesTapped(exceptReason = TapReason.ATTACK), theirs = 1) {
            val (one, other) = List(2) { you.controls(creature(1, 1)) }
            you.does(one) { Effects.Tap(it) }
            advanceTo(Step.DECLARE_ATTACKERS)
            attack(other)
        }
        itself("tapped for teamwork", Triggers.self.becomesTapped(TapReason.TEAMWORK)) { agent ->
            you.does(agent) { Effects.Tap(it) }
            you.does(agent) { Effects.Untap(it) }
            you.casts(sorcery(text = { teamwork(2) }) { effect = gainLife() }, with = paying(ChoiceSlot.TEAMWORK, costs = costs(choosing = listOf(agent))))
        }
        fact("nothing, when it was untapped or tapped already") {
            val bear = you.controls(creature(1, 1) { countsEach(Triggers.self.becomesUntapped()); countsEach(Triggers.self.becomesTapped()) })
            you.does(bear) { Effects.Untap(it) }
            you.does(bear) { Effects.Tap(it) then Effects.Tap(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Counters and attachments") {
        itself("it gets counters, once however many", Triggers.self.getsCounters(CounterType.PLUS_ONE_PLUS_ONE)) { bear ->
            you.does(bear) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, it) }
        }
        val growth = CounterType.PLUS_ONE_PLUS_ONE
        itself("not if there were none to get", Triggers.self.getsCounters(growth), times = 0) { bear -> you.does(bear) { Effects.AddCounters(growth, 0, it) } }
        for ((words, trigger, times) in listOf(
            Triple("it gets counters among others", Triggers.self.matching(creatures.youControl()).getsCounters(growth, batch = true), 1),
            Triple("others get counters, not itself", Triggers.another(creatures.youControl()).getsCounters(growth, batch = true), 0),
        )) itself(words, trigger, times) { bear -> you.does(bear) { Effects.AddCounters(growth, 1, it) } }
        itself("it loses its last counter", Triggers.self.losesCounters(CounterType.CHARGE, lastRemoved = true)) { bear ->
            bear.withCounters(CounterType.CHARGE, 2)
            repeat(2) { you.does(bear) { Effects.RemoveCounters(CounterType.CHARGE, 1, it) } }
        }
        fires("an Equipment becomes attached", Triggers.a(Filter.Artifact).becomesAttached(to = creatures), theirs = 1) {
            you.activates(you.controls(equipment()), you.controls(bear))
        }
        fires("an Aura becomes unattached", Triggers.a(Filter.Artifact).becomesUnattached(from = creatures), theirs = 1) {
            val bear = you.controls(bear)
            you.activates(you.controls(equipment()), bear)
            resolve()
            you.does(bear) { Effects.Exile(it) }
        }
        itself("it evolves", Triggers.self.evolves(), text = { evolve() }) { you.resolves(creature(3, 3)) }
    }

    section("Targets") {
        itself("it becomes the target of an opponent's spell", Triggers.self.becomesTarget(byOpponent = true)) { bear ->
            you.does(bear) { Effects.Tap(it) }
            opponent.does(bear) { Effects.Untap(it) }
        }
        fires("a player chooses targets", Triggers.you.choosesTargets()) { you.does(opponent) { Effects.LoseLife(1, it) } }
        fires("a spell or ability with a single target is put on the stack", Triggers.anyPlayer.putsSpellOrAbilityOnStack(), theirs = 1) {
            you.does(gainLife())
            you.does(opponent) { Effects.LoseLife(1, it) }
        }
        fires("you copy a spell", Triggers.you.copies()) {
            val original = you.casts(spell(gainLife()))
            you.does(original) { Effects.CopyTargetSpell(it) }
        }
    }

    section("Changing") {
        itself("it is turned face up", Triggers.self.turnedFaceUp(), text = { morph = "{0}" }) { bear ->
            you.does(bear) { Effects.TurnFaceDown(it) }
            you.does(bear) { Effects.TurnFaceUp(it) }
        }
        fires("a permanent of yours is turned face up", Triggers.you.permanentTurnedFaceUp()) {
            val bear = you.controls(bear)
            you.does(bear) { Effects.TurnFaceDown(it) }
            you.does(bear) { Effects.TurnFaceUp(it) }
        }
        itself("it phases out", Triggers.self.phasesOut()) { bear -> you.does(bear) { Effects.PhaseOut(it) } }
        itself("it phases in", Triggers.self.phasesIn()) { bear ->
            you.does(bear) { Effects.PhaseOut(it) }
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
        }
        fact("another player gains control of it") {
            val bear = you.controls(creature(2, 2) { countsEach(Triggers.self.controlChanges(ControlChangeDirection.GAINED)) })
            opponent.does(bear) { Effects.GainControl(it) }
            resolve()
            opponent.counters(CounterType.ENERGY) shouldBe 1
        }
        fires("day doesn't become day", Triggers.dayBecomesNightOrNightBecomesDay, times = 0) { repeat(2) { you.does(Effects.BecomeDay) } }
        fires("day becomes night", Triggers.dayBecomesNightOrNightBecomesDay, theirs = 1) {
            you.does(Effects.BecomeDay)
            you.does(Effects.BecomeNight)
        }
        fires("either of two things", Triggers.or(Triggers.you.gainsLife(), Triggers.you.draws()), times = 2) {
            you.does(gainLife())
            you.does(Effects.DrawCards(1))
        }
    }

    section("Vehicles, Mounts and champions") {
        fun ship(text: CardBuilder.() -> Unit = {}) = creature(4, 4, type = "Artifact — Vehicle") { keywordAbility(KeywordAbility.crew(1)); text() }
        fun mount(text: CardBuilder.() -> Unit = {}) = creature(4, 4, type = "Creature — Mount") { keywordAbility(KeywordAbility.saddle(1)); text() }
        itself("it crews a Vehicle", Triggers.self.crews()) { pilot -> you.controls(ship()).let { ship -> you.takes { CrewVehicle(it, ship.id, listOf(pilot.id)) } } }
        itself("it saddles a Mount", Triggers.self.saddles()) { rider -> you.controls(mount()).let { mount -> you.takes { SaddleMount(it, mount.id, listOf(rider.id)) } } }
        fires("a Vehicle becomes crewed", Triggers.a().becomesCrewed(), theirs = 1) {
            val (ship, pilot) = you.controls(ship()) to you.controls(bear)
            you.takes { CrewVehicle(it, ship.id, listOf(pilot.id)) }
        }
        itself("it becomes crewed, not another", Triggers.self.becomesCrewed(), text = { keywordAbility(KeywordAbility.crew(1)) }) { ship ->
            for (vehicle in listOf(you.controls(ship()), ship)) you.takes { CrewVehicle(it, vehicle.id, listOf(you.controls(bear).id)) }
        }
        fires("a Mount becomes saddled", Triggers.a().becomesSaddled(), theirs = 1) {
            val (mount, rider) = you.controls(mount()) to you.controls(bear)
            you.takes { SaddleMount(it, mount.id, listOf(rider.id)) }
        }
        fact("it champions a creature") {
            val elf = creature(1, 1, type = "Creature — Elf")
            val prey = you.controls(elf)
            you.casts(creature(5, 5, type = "Creature — Elf") { champion(Subtype.ELF); countsEach(Triggers.self.champions()) })
            resolve()
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(prey)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("its echo is paid") {
            you.resolves(creature(2, 1) { echo(ManaCost.parse("{0}")); countsEach(Triggers.self.keywordCostPaid(Keyword.ECHO)) })
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            if (decision is YesNoDecision) yes() else if (decision != null) pay()
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("it becomes plotted") {
            val card = you.holds(creature(2, 2) {
                keywordAbility(KeywordAbility.plot("{0}"))
                triggeredAbility { trigger = Triggers.self.becomesPlotted(); triggerZone = Zone.EXILE; effect = Effects.GetEnergy(1) }
            })
            you.takes { PlotCard(it, card.id, PaymentStrategy.FromPool) }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }
})
