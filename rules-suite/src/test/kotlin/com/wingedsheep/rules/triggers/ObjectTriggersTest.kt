package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.view.ClientStateTransformer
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
        // A batch trigger asks its whole filter, of what each object is where the event has it.
        fires("cheap creatures enter, not expensive ones", Triggers.oneOrMore(creatures.manaValueAtMost(3)).enter()) {
            for (cost in listOf("{3}", "{4}")) you.does(you.hasInGraveyard(creature(2, 2, cost = cost))) { Effects.PutOntoBattlefield(it) }
        }
        fires("Elves enter, a changeling among them", Triggers.oneOrMore(creatures.withSubtype("Elf")).enter()) {
            for (card in listOf(creature(1, 1, Keyword.CHANGELING), bear)) you.does(you.hasInGraveyard(card)) { Effects.PutOntoBattlefield(it) }
        }
        fires("creatures enter, a land that is one here among them", Triggers.oneOrMore(creatures).enter()) {
            you.controls(static(AnimateLandGroup(Group(Filter.Land), 1, 1)))
            you.does(you.hasInGraveyard(land())) { Effects.PutOntoBattlefield(it) }
        }
        fires("artifact or creature cards leave your graveyard, not an enchantment card",
            Triggers.oneOrMore(Filter.Artifact or creatures).leaveYourGraveyard(), times = 2) {
            for (card in listOf(artifact(), bear, enchantment())) you.does(you.hasInGraveyard(card)) { Effects.Exile(it) }
        }
        fires("a creature card leaves your graveyard, whatever it is on the battlefield", Triggers.oneOrMore(creatures).leaveYourGraveyard()) {
            you.controls(static(AnimateLandGroup(Group(Filter.Land), 1, 1)))
            for (card in listOf(bear, land())) you.does(you.hasInGraveyard(card)) { Effects.PutOntoBattlefield(it) }
        }
        fires("artifact or creature cards are put into your graveyard, not an enchantment card",
            Triggers.oneOrMore(Filter.Artifact or creatures).putIntoYourGraveyard(), times = 2) {
            for (card in listOf(artifact(), bear, enchantment())) you.does(you.controls(card)) { Effects.Destroy(it) }
        }
        fires("creatures are exiled, a land that was one among them",
            Triggers.oneOrMore(creatures.youControl()).putIntoExile(setOf(Zone.BATTLEFIELD), includeTokens = true)) {
            val lands = List(2) { you.controls(land()) }
            you.does(lands[0]) { Effects.BecomeCreature(it, 2, 2) }
            for (land in lands) you.does(land) { Effects.Exile(it) }
        }
        fires("artifacts leave the battlefield, not creatures", Triggers.oneOrMore(Filter.Artifact).leave()) {
            for (card in listOf(artifact(), bear)) you.does(you.controls(card)) { Effects.ReturnToHand(it) }
        }
        fires("you sacrifice a permanent", Triggers.you.sacrifices(creatures)) {
            you.controls(bear)
            you.does(Effects.Sacrifice(creatures, 1, EffectTarget.Controller))
        }
        fact("a source dying alongside an object it marked looks back at its battlefield records") {
            val source = you.controls(creature(1, 1) {
                activatedAbility {
                    cost = Costs.Free
                    target(TargetFilter.Creature)
                    effect = Effects.Pipeline {
                        run(Effects.RecordSourceObjects(gather(CardSource.ChosenTargets), "marked"))
                    }
                }
                triggeredAbility {
                    trigger = Triggers.a(creatures).dies(recordedAs = "marked")
                    effect = gainLife()
                }
            })
            val marked = opponent.controls(bear)
            opponent.controls(bear)
            you.activates(source, marked)
            resolve()
            you.does(Effects.DestroyAll(creatures))
            you.life shouldBe 21
        }
        fact("a sacrifice or destruction trigger ignores other departures and uses the object's old types") {
            val objects = Filter.Artifact and Filter.Noncreature
            you.controls(enchantment { countsEach(Triggers.a(objects).leaves(sacrificedOrDestroyed = true)) })
            opponent.does(opponent.controls(artifact())) { Effects.SacrificeTarget(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(opponent.controls(artifact())) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 2
            you.does(you.controls(artifact())) { Effects.Exile(it) }
            you.does(you.controls(creature(1, 1, type = "Artifact Creature — Construct"))) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 2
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

    section("Haunt") {
        val spirit = creature(1, 1) { haunt { effect = gainLife() } }
        val blessing = card("Haunting Blessing") {
            typeLine = "Sorcery"
            manaCost = "{0}"
            haunt { effect = gainLife() }
        }
        val replicated = card("Replicated Blessing") {
            typeLine = "Sorcery"
            manaCost = "{W}"
            keywordAbility(KeywordAbility.replicate("{1}"))
            haunt { effect = gainLife() }
        }

        fact("the entry and haunted death choose targets independently") {
            val host = opponent.controls(bear)
            val another = opponent.controls(bear)
            val ghost = you.resolves(creature(1, 1) {
                haunt { effect = Effects.LoseLife(1, target(Targets.Player)) }
            })
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 19
            you.does(ghost) { Effects.Destroy(it) }
            ghost.zone shouldBe Zone.GRAVEYARD
            chooseTargets(host)
            resolve()
            ghost.zone shouldBe Zone.EXILE
            you.does(another) { Effects.Destroy(it) }
            decision shouldBe null
            you.does(host) { Effects.Destroy(it) }
            chooseTargets(you)
            resolve()
            you.life shouldBe 19
        }

        fact("haunt uses the dying creature's colors and types, then the exiled card's for the payoff") {
            val host = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.protectionFrom(Color.BLACK)) })
            val blueWard = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.protectionFrom(Color.BLUE)) })
            val warriorWard = opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.protectionFromSubtype("Warrior")) })
            val ghost = you.controls(creature(1, 1, cost = "{B}") {
                haunt { effect = Effects.Tap(target(TargetFilter.Creature)) }
            })
            you.does(ghost) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            you.does(ghost) { Effects.AddCreatureType("Warrior", it) }
            you.does(ghost) { Effects.Destroy(it) }
            pending<ChooseTargetsDecision>().legalTargets.getValue(0) shouldBe listOf(host.id)
            chooseTargets(host)
            resolve()
            ghost.zone shouldBe Zone.EXILE
            you.does(host) { Effects.Destroy(it) }
            pending<ChooseTargetsDecision>().legalTargets.getValue(0).toSet() shouldBe setOf(blueWard.id, warriorWard.id)
            chooseTargets(blueWard)
            resolve()
            blueWard.isTapped shouldBe true
        }

        fact("protection gained in response is checked against the source as it died") {
            val host = opponent.controls(bear)
            val ghost = you.controls(spirit)
            you.does(ghost) { Effects.ChangeColor(it, setOf(Color.BLACK)) }
            you.does(ghost) { Effects.Destroy(it) }
            chooseTargets(host)
            opponent.does(host) { Effects.GrantProtectionFromColor(Color.BLACK, it) }
            ghost.zone shouldBe Zone.GRAVEYARD
        }

        fact("a resolving spell haunts only after reaching its graveyard") {
            val host = opponent.controls(bear)
            val card = you.resolves(blessing)
            you.life shouldBe 21
            card.zone shouldBe Zone.GRAVEYARD
            chooseTargets(host)
            resolve()
            card.zone shouldBe Zone.EXILE
            advanceToNextTurn()
            opponent.does(host) { Effects.Destroy(it) }
            you.life shouldBe 22
        }

        fact("a copy's haunt targets before the original resolves but leaves no link") {
            you.controls(enchantment { countsEach(Triggers.oneOrMore(Filter.Any).putIntoYourGraveyard()) })
            val first = opponent.controls(creature(2, 2) { countsEach(Triggers.self.becomesTarget()) })
            val other = opponent.controls(bear)
            opponent.controls(creature(2, 2) { keywordAbility(KeywordAbility.protectionFrom(Color.WHITE)) })
            val original = you.resolves(replicated, paying = "{1}{W}", with = paying(ChoiceSlot.REPLICATED))
            original.zone shouldBe Zone.STACK
            you.life shouldBe 21
            you.graveyard shouldBe emptyList()
            pending<ChooseTargetsDecision>().legalTargets.getValue(0).toSet() shouldBe setOf(first.id, other.id)
            chooseTargets(first)
            resolveTop()
            opponent.counters(CounterType.ENERGY) shouldBe 1
            original.zone shouldBe Zone.STACK
            resolve()
            original.zone shouldBe Zone.GRAVEYARD
            you.exile shouldBe emptyList()
            chooseTargets(other)
            resolve()
            you.exile shouldBe listOf(original)
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(first) { Effects.Destroy(it) }
            you.life shouldBe 22
            you.does(other) { Effects.Destroy(it) }
            you.life shouldBe 23
        }

        fact("a copy's haunt checks mana value and parity protection with the copied X") {
            val host = opponent.controls(bear)
            opponent.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValueParity(Parity.ODD)))
            })
            opponent.controls(creature(2, 2) {
                keywordAbility(KeywordAbility.Protection(ProtectionScope.ManaValue(ComparisonOperator.GTE, 3)))
            })
            val original = you.resolves(card("Variable Blessing") {
                typeLine = "Sorcery"
                manaCost = "{X}"
                keywordAbility(KeywordAbility.replicate("{1}"))
                haunt { effect = gainLife() }
            }, x = 3, paying = "{4}", with = paying(ChoiceSlot.REPLICATED))
            original.zone shouldBe Zone.STACK
            pending<ChooseTargetsDecision>().legalTargets.getValue(0) shouldBe listOf(host.id)
            chooseTargets(host)
            resolve()
            chooseTargets(host)
            resolve()
            you.exile shouldBe listOf(original)
        }

        rule("108.2", "exiling nontoken cards instead leaves the copy, which isn't a card, to haunt") {
            val host = opponent.controls(bear)
            you.controls(replacing(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(Filter.Any.nontoken(), from = Zone.STACK, to = Zone.GRAVEYARD), selfOnly = false
            )))
            val original = you.resolves(replicated, paying = "{1}{W}", with = paying(ChoiceSlot.REPLICATED))
            original.zone shouldBe Zone.STACK
            pending<ChooseTargetsDecision>().legalTargets.getValue(0) shouldBe listOf(host.id)
            chooseTargets(host)
            resolve()
            decision shouldBe null
            you.exile shouldBe listOf(original)
        }

        fact("redirecting both the copy and original to exile prevents either haunt trigger") {
            opponent.controls(bear)
            you.controls(replacing(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(from = Zone.STACK, to = Zone.GRAVEYARD), selfOnly = false
            )))
            val original = you.resolves(replicated, paying = "{1}{W}", with = paying(ChoiceSlot.REPLICATED))
            decision shouldBe null
            you.life shouldBe 22
            you.exile shouldBe listOf(original)
        }

        fact("a targeted spell can haunt its new token and then target a different creature") {
            val first = opponent.controls(bear)
            val second = opponent.controls(bear)
            val card = you.resolves(card("Haunting Destruction") {
                typeLine = "Instant"
                manaCost = "{0}"
                haunt {
                    effect = Effects.Destroy(target(TargetFilter.Creature)) then
                        Effects.CreateToken(1, 1, creatureTypes = setOf("Spirit"))
                }
            }, first)
            first.zone shouldBe Zone.GRAVEYARD
            val host = you.tokens.single()
            chooseTargets(host)
            resolve()
            card.zone shouldBe Zone.EXILE
            you.does(host) { Effects.Destroy(it) }
            chooseTargets(second)
            resolve()
            second.zone shouldBe Zone.GRAVEYARD
            you.tokens.size shouldBe 1
        }

        fact("haunt needs no creature when the spell is cast") {
            val card = you.resolves(blessing)
            you.life shouldBe 21
            card.zone shouldBe Zone.GRAVEYARD
            stackSize shouldBe 0
            decision shouldBe null
        }

        fact("a countered spell never haunts") {
            you.controls(bear)
            val card = you.casts(blessing)
            opponent.resolves(counterSpell, card)
            card.zone shouldBe Zone.GRAVEYARD
            you.life shouldBe 20
            decision shouldBe null
        }

        fact("losing the target in response leaves the card in the graveyard") {
            val host = you.controls(bear)
            val ghost = you.controls(spirit)
            you.does(ghost) { Effects.Destroy(it) }
            chooseTargets(host)
            opponent.does(host) { Effects.Destroy(it) }
            ghost.zone shouldBe Zone.GRAVEYARD
            you.life shouldBe 20
        }

        fact("exiling the card in response does not make it haunt") {
            val host = you.controls(bear)
            val ghost = you.controls(spirit)
            you.does(ghost) { Effects.Destroy(it) }
            chooseTargets(host)
            opponent.does(ghost) { Effects.Exile(it) }
            ghost.zone shouldBe Zone.EXILE
            you.does(host) { Effects.Destroy(it) }
            you.life shouldBe 20
        }

        fact("exiling a resolved spell before its haunt trigger resolves breaks the link") {
            val host = opponent.controls(bear)
            val card = you.resolves(blessing)
            chooseTargets(host)
            opponent.does(card) { Effects.Exile(it) }
            card.zone shouldBe Zone.EXILE
            you.does(host) { Effects.Destroy(it) }
            you.life shouldBe 21
        }

        fact("a new visit to exile restores neither the link shown to players nor the death trigger") {
            val host = opponent.controls(bear)
            val card = you.resolves(blessing)
            chooseTargets(host)
            resolve()
            val view = ClientStateTransformer(driver.cardRegistry, predicateEvaluator = driver.services.predicateEvaluator)
            fun linkedFor(seat: Seat) = view.transform(state, seat.id).cards.getValue(host.id).linkedExile
            linkedFor(you) shouldBe listOf(card.id)
            linkedFor(opponent) shouldBe listOf(card.id)
            you.does(card) { MoveToZoneEffect(it, Zone.GRAVEYARD) }
            you.does(card) { Effects.Exile(it) }
            card.zone shouldBe Zone.EXILE
            linkedFor(you) shouldBe emptyList()
            you.does(host) { Effects.Destroy(it) }
            you.life shouldBe 21
        }

        fact("a haunted land remains haunted after it stops being a creature") {
            val forest = you.controls(land("Basic Land — Forest"))
            you.does(forest) { Effects.AnimateLand(it, 2, 2) }
            val card = you.resolves(blessing)
            chooseTargets(forest)
            resolve()
            card.zone shouldBe Zone.EXILE
            advanceToNextTurn()
            forest.isCreature shouldBe false
            opponent.does(forest) { Effects.Destroy(it) }
            you.life shouldBe 22
        }

        fact("a returned creature is no longer haunted") {
            val host = you.controls(bear)
            val card = you.resolves(blessing)
            chooseTargets(host)
            resolve()
            you.does(host) { Effects.ReturnToHand(it) }
            you.resolves(host)
            you.does(host) { Effects.Destroy(it) }
            card.zone shouldBe Zone.EXILE
            you.life shouldBe 21
        }

        fact("the last controller chooses the host and the owner gets the payoff") {
            val host = you.controls(bear)
            val ghost = you.controls(spirit)
            opponent.does(ghost) { Effects.GainControl(it) }
            you.does(ghost) { Effects.Destroy(it) }
            pending<ChooseTargetsDecision>().playerId shouldBe opponent.id
            chooseTargets(host)
            resolve()
            ghost.zone shouldBe Zone.EXILE
            you.does(host) { Effects.Destroy(it) }
            you.life shouldBe 21
            opponent.life shouldBe 20
        }
    }

    section("Tapping and mana") {
        itself("it becomes tapped", Triggers.self.becomesTapped()) { you.does(it) { Effects.Tap(it) } }
        itself("it becomes untapped", Triggers.self.becomesUntapped()) { bear ->
            you.does(bear) { Effects.Tap(it) }
            you.does(bear) { Effects.Untap(it) }
        }
        fires("you tap a land for mana", Triggers.you.tapsLandForMana()) { you.activates(you.controls(land("Basic Land — Forest"))) }
        fact("an opponent taps a land for mana, and it can say what happens to that player's lands") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anOpponent.tapsLandForMana()
                    effect = Effects.Pipeline { run(Effects.TapCollection(gather(Filter.Land, player = Player.TriggeringPlayer))) }
                }
            })
            val mine = List(2) { you.controls(land("Basic Land — Forest")) }
            val theirs = List(3) { opponent.controls(land("Basic Land — Forest")) }
            you.activates(mine.first())
            resolve()
            (mine + theirs).filter { it.isTapped } shouldBe listOf(mine.first())
            opponent.activates(theirs.first())
            resolve()
            (mine + theirs).filter { it.isTapped } shouldBe listOf(mine.first()) + theirs
        }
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

    section("Entering and leaving again before the spell has finished resolving") {
        fun Game.energy() = you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)
        /** Puts [these] cards from all graveyards onto the battlefield under your control, at once. */
        fun returnAll(these: Filter = creatures) = Effects.Pipeline {
            move(gather(CardSource.FromZone(Zone.GRAVEYARD, Player.Each, these)), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
        val wrath = Effects.DestroyAll(creatures)

        rule("603.6a", "its own enters ability triggers, whatever zone it went to") {
            for (removal in listOf(wrath, Effects.ForEachInGroup(Group(creatures)) { Effects.Exile(it) })) {
                val before = energy().first
                val beast = you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
                you.does(returnAll() then removal)
                beast.onBattlefield shouldBe false
                energy() shouldBe (before + 1 to 0)
                beast.putInto(Zone.EXILE)
            }
        }
        rule("603.6a", "for the player who controlled it, though its owner is another") {
            opponent.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (1 to 0)
        }
        rule("603.6a", "it saw what entered with it and after it, not what entered before") {
            you.does(you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.another(creatures).enters()) })) {
                Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")) then Effects.PutOntoBattlefield(it) then
                    Effects.CreateToken(1, 1, creatureTypes = setOf("Rat"), count = 2) then wrath
            }
            energy() shouldBe (2 to 0)
        }
        rule("603.6a", "two that entered together saw each other") {
            repeat(2) { you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.a(creatures).enters()) }) }
            you.does(returnAll() then wrath)
            energy() shouldBe (4 to 0)
        }
        rule("603.6a", "one already there saw it enter before both were destroyed, but not one that entered after") {
            you.controls(creature(2, 2) { countsEach(Triggers.a(creatures).enters()) })
            you.controls(creature(2, 2) { countsEach(Triggers.oneOrMore(creatures).enter()) })
            you.hasInGraveyard(bear)
            you.does(returnAll() then wrath then Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")))
            energy() shouldBe (2 to 0)
        }
        rule("603.4", "with an if clause, and with a target") {
            you.hasInGraveyard(creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    interveningIf = Conditions.YouControl(Filter.Artifact)
                    val it = target(Targets.Player)
                    effect = Effects.LoseLife(3, it)
                }
            })
            you.does(returnAll() then wrath)
            decision shouldBe null
            you.controls(artifact())
            you.does(returnAll() then wrath)
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 17
        }
        rule("603.6", "the ability doesn't find it in the graveyard") {
            val beast = you.hasInGraveyard(creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.Exile(EffectTarget.Self) then Effects.GetEnergy(1) }
            })
            you.does(returnAll() then wrath)
            beast.inGraveyard shouldBe true
            energy() shouldBe (1 to 0)
        }
        rule("603.6b", "it entered without its abilities") {
            you.controls(static(LoseAllAbilities(Group(creatures))))
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "an ability granted to it, by one that is destroyed too") {
            val lord = creature(1, 1) { staticAbility { ability = GrantTriggeredAbility(
                grantedTriggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GetEnergy(1) }, Group(creatures, excludeSelf = true)) } }
            you.controls(lord)
            you.hasInGraveyard(bear)
            you.does(returnAll() then wrath)
            energy() shouldBe (1 to 0)
        }
        rule("603.10", "not while creatures entering don't cause abilities to trigger") {
            you.controls(static(SuppressZoneChangeTriggers(creatures)))
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (0 to 0)
        }
        rule("603.10", "nor when what stopped them is a creature destroyed with it") {
            you.controls(creature(1, 1) { staticAbility { ability = SuppressZoneChangeTriggers(creatures) } })
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (0 to 0)
        }
        rule("603.10", "nor an opponent's, though it has left, while only opponents' abilities are stopped") {
            opponent.controls(static(SuppressZoneChangeTriggers(Filter.Permanent, abilitiesOf = Filter.Permanent.opponentControls())))
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            opponent.does(opponent.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })) {
                Effects.PutOntoBattlefield(it) then wrath
            }
            energy() shouldBe (0 to 1)
        }
        rule("603.2d", "twice, also when the reason for the second is a creature destroyed with it") {
            you.controls(creature(1, 1) { staticAbility { ability = AdditionalETBOrLTBTriggers(creatures, directions = setOf(BattlefieldDirection.ENTERING)) } })
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (2 to 0)
        }
        rule("603.2d", "twice, also when what doubles its source's abilities is destroyed with it") {
            you.controls(creature(1, 1) { staticAbility { ability = AdditionalSourceTriggers(creatures) } })
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (2 to 0)
        }
        rule("603.2d", "twice, when what is destroyed with it doubles only the abilities of the creature type chosen for it") {
            you.casts(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))
                staticAbility { ability = AdditionalSourceTriggers(creatures.withChosenSubtype()) }
            })
            resolveTop()
            chooseOption("Goblin")
            for (type in listOf("Goblin", "Elf")) {
                you.hasInGraveyard(creature(2, 2, type = "Creature — $type") { countsEach(Triggers.self.enters()) })
            }
            you.does(returnAll() then wrath)
            energy() shouldBe (3 to 0)
        }
        rule("603.2d", "twice, when only Goblins' abilities do and it was one by another's word") {
            you.controls(static(AdditionalSourceTriggers(creatures.withSubtype("Goblin"))))
            you.controls(static(GrantSubtype("Goblin", Group(creatures))))
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()); countsEach(Triggers.oneOrMore(creatures).enter()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (4 to 0)
        }
        // Of a token nothing is left to read them off.
        val anthem = static(ModifyStats(1, 1, Group(creatures)))
        rule("608.2h", "a token deals damage equal to the power it had") {
            you.controls(anthem)
            val redcap = you.controls(creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.DealDamage(DynamicAmounts.sourcePower(), target(Targets.Player)) }
            })
            you.does(redcap) { Effects.CreateTokenCopyOfTarget(it) then wrath }
            chooseTargets(opponent)
            resolve()
            opponent.life shouldBe 17
        }
        rule("608.2h", "one still there reads the power a token had") {
            you.controls(anthem)
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(creatures).enters(); effect = Effects.GainLife(DynamicAmounts.triggeringPower()) } })
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Rat")) then wrath)
            resolve()
            you.life shouldBe 22
        }
        rule("608.2h", "a token destroyed with it had the power it had, whether each entry or all of them set it off") {
            you.controls(anthem)
            for (trigger in listOf(Triggers.another(creatures).enters(), Triggers.oneOrMore(creatures).enter())) {
                val model = you.controls(creature(3, 3) { triggeredAbility { this.trigger = trigger; effect = Effects.GainLife(DynamicAmounts.sourcePower()) } })
                you.does(model) { Effects.CreateTokenCopyOfTarget(it) }
                resolve()
                you.does(model) { Effects.Exile(it) }
                val before = you.life
                val other = you.hasInGraveyard(bear)
                you.does(returnAll() then wrath)
                resolve()
                you.life shouldBe before + 4
                other.putInto(Zone.EXILE)
            }
        }
        rule("603.3a", "an ability that is its controller's stays with the player who controlled it") {
            you.controls(enchantment {
                triggeredAbility { trigger = Triggers.a(creatures).enters(); controlledByTriggeringEntityController = true; effect = Effects.GetEnergy(1) }
            })
            you.hasInGraveyard(bear)
            opponent.does(returnAll() then wrath)
            energy() shouldBe (0 to 1)
        }
        rule("702.123a", "with fabricate, which can only make Servos by then") {
            you.hasInGraveyard(creature(2, 2) { keywordAbility(KeywordAbility.fabricate(2)) })
            you.does(returnAll() then wrath)
            resolve()
            if (decision != null) { no(); resolve() }
            you.tokens.map { it.stats } shouldBe listOf(1 to 1, 1 to 1)
        }
        rule("603.10", "an Elf entered, though what is left of it is a Shapeshifter card") {
            you.controls(enchantment { countsEach(Triggers.oneOrMore(creatures.withSubtype("Elf")).enter()) })
            val elf = you.controls(creature(1, 1, type = "Creature — Elf"))
            you.hasInGraveyard(creature(0, 1, type = "Creature — Shapeshifter") { replacementEffect(EntersAsCopy()) })
            you.does(returnAll() then wrath)
            choose(elf)
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("603.10", "one still there saw what it was: controlled by you, a creature, a Goblin") {
            you.controls(enchantment { countsEach(Triggers.a(creatures.youControl().withSubtype("Goblin")).enters()) })
            you.controls(static(GrantSubtype("Goblin", Group(creatures))))
            opponent.hasInGraveyard(bear)
            you.does(returnAll() then wrath)
            energy() shouldBe (1 to 0)
        }
        rule("603.2d", "twice, while creatures entering cause abilities to trigger twice") {
            you.controls(static(AdditionalETBOrLTBTriggers(creatures, directions = setOf(BattlefieldDirection.ENTERING))))
            you.hasInGraveyard(creature(2, 2) { countsEach(Triggers.self.enters()) })
            you.does(returnAll() then wrath)
            energy() shouldBe (2 to 0)
        }
    }

    section("Abilities it has only as long as seven cards are in your graveyard") {
        /** "As long as seven or more cards are in your graveyard, this has 'Whenever [trigger], you get {E}.'" */
        fun CardBuilder.atSeven(trigger: TriggerSpec) = staticAbility {
            ability = ConditionalStaticAbility(
                GrantTriggeredAbility(grantedTriggeredAbility { this.trigger = trigger; effect = Effects.GetEnergy(1) }, Group.source()),
                Conditions.CardsInGraveyardAtLeast(7),
            )
        }
        val entering = creature(2, 2) { atSeven(Triggers.self.enters()) }
        val targeted = creature(2, 2) { atSeven(Triggers.self.becomesTarget()) }
        fun Seat.fillsGraveyard(cards: Int) = List(cards) { hasInGraveyard(land()) }
        fun returned(target: EffectTarget) = Effects.PutOntoBattlefield(target)
        fun Game.energy() = you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)

        rule("603.6a", "enters as the sixth card leaves the graveyard, before the spell that returned it makes seven") {
            you.fillsGraveyard(6)
            you.does(you.hasInGraveyard(entering), ::returned)
            you.graveyard.size shouldBe 7
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "enters with seven, though the same spell then exiles them") {
            you.fillsGraveyard(7)
            you.does(you.hasInGraveyard(entering)) { returned(it) then Effects.Pipeline { exile(gather(Zone.GRAVEYARD)) } }
            you.graveyard.size shouldBe 1
            energy() shouldBe (1 to 0)
        }
        for ((cards, times) in listOf(6 to 0, 7 to 1)) {
            rule("603.6a", "enters with $cards, and the same spell then destroys it") {
                you.fillsGraveyard(cards)
                you.does(you.hasInGraveyard(entering)) { returned(it) then Effects.DestroyAll(creatures) }
                energy() shouldBe (times to 0)
            }
        }
        rule("603.6a", "enters with six, and the same spell then mills one") {
            you.fillsGraveyard(6)
            you.does(you.hasInGraveyard(entering)) { returned(it) then Patterns.Library.mill(1) }
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "enters with six, whatever an inner instruction of the same spell puts there afterwards") {
            you.fillsGraveyard(6)
            you.does(you.hasInGraveyard(entering)) {
                Effects.If(Conditions.IsYourTurn, then = returned(it) then Effects.If(Conditions.IsYourTurn, then = Patterns.Library.mill(1)))
            }
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "enters with seven, and a question is asked before the same spell exiles them") {
            you.fillsGraveyard(7)
            you.does(you.hasInGraveyard(entering)) {
                returned(it) then Effects.May(gainLife()) then Effects.Pipeline { exile(gather(Zone.GRAVEYARD)) }
            }
            yes()
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("603.6a", "enters with six once a player has chosen what it enchants, and the same spell then mills one") {
            val host = you.controls(bear)
            you.fillsGraveyard(6)
            you.hasInGraveyard(aura { atSeven(Triggers.self.enters()) })
            you.does(Effects.Pipeline {
                move(gather(Zone.GRAVEYARD, filter = Filter.Enchantment), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            } then Patterns.Library.mill(1))
            chooseTargets(host)
            resolve()
            you.battlefield.size shouldBe 2
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "enters without its abilities") {
            you.fillsGraveyard(7)
            you.controls(static(LoseAllAbilities(Group(creatures))))
            you.does(you.hasInGraveyard(entering), ::returned)
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "two return together, and neither counts the other or itself") {
            you.fillsGraveyard(6)
            repeat(2) { you.hasInGraveyard(entering) }
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD, filter = Filter.Creature), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) })
            you.creatures.size shouldBe 2
            energy() shouldBe (0 to 0)
        }
        rule("603.6a", "counts the graveyard of the player it enters under") {
            opponent.fillsGraveyard(7)
            opponent.does(you.hasInGraveyard(entering)) { Effects.PutOntoBattlefieldUnderYourControl(it) }
            energy() shouldBe (0 to 1)
        }
        rule("603.6a", "a token copy has it, and one that enters face down doesn't") {
            you.fillsGraveyard(7)
            you.does(you.controls(entering)) { Effects.CreateTokenCopyOfTarget(it) }
            energy() shouldBe (1 to 0)
            you.does(you.hasInGraveyard(entering)) { Effects.PutOntoBattlefieldFaceDown(it) }
            energy() shouldBe (1 to 0)
        }
        rule("603.6a", "a permanent already there is judged at the same moment, for one creature or for one or more") {
            you.controls(enchantment { atSeven(Triggers.a(creatures).enters()) })
            you.controls(enchantment { atSeven(Triggers.oneOrMore(creatures).enter()) })
            val graveyard = you.fillsGraveyard(6)
            you.does(you.hasInGraveyard(bear), ::returned)
            energy() shouldBe (0 to 0)
            you.does(you.hasInGraveyard(bear)) { returned(it) then Effects.Pipeline { exile(gather(Zone.GRAVEYARD)) } }
            graveyard.none { it.inGraveyard } shouldBe true
            energy() shouldBe (2 to 0)
        }
        rule("603.6a", "one that also names another event is judged by each as it happens") {
            you.fillsGraveyard(6)
            val beast = you.hasInGraveyard(creature(2, 2) { atSeven(Triggers.or(Triggers.self.enters(), Triggers.self.dies())) })
            you.does(beast, ::returned)
            energy() shouldBe (0 to 0)
            you.does(beast) { Effects.Destroy(it) }
            energy() shouldBe (1 to 0)
        }
        for ((words, times) in listOf("its controller's" to 1, "its owner's" to 0)) {
            rule("603.10a", "dies under a player who doesn't own it, with seven cards in $words graveyard") {
                val hero = you.controls(creature(2, 2) {
                    staticAbility {
                        ability = ConditionalStaticAbility(
                            GrantTriggeredAbility(grantedTriggeredAbility {
                                trigger = Triggers.self.dies()
                                effect = Effects.GetEnergy(1) then Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, underYourControl = true)
                            }, Group.source()),
                            Conditions.CardsInGraveyardAtLeast(7),
                        )
                    }
                })
                opponent.does(hero) { Effects.GainControl(it) }
                (if (times == 1) opponent else you).fillsGraveyard(7)
                you.does(hero) { Effects.Destroy(it) }
                energy() shouldBe (0 to times)
                (hero.zone to hero.controller) shouldBe (if (times == 1) Zone.BATTLEFIELD to opponent else Zone.GRAVEYARD to null)
            }
        }
        rule("113.7a", "the trigger resolves though the ability is gone by then") {
            you.fillsGraveyard(7)
            you.casts(entering)
            resolveTop()
            stackSize shouldBe 1
            you.does(Effects.Pipeline { exile(gather(Zone.GRAVEYARD)) })
            energy() shouldBe (1 to 0)
        }

        fun engine(cost: AbilityCost) = artifact {
            activatedAbility { this.cost = cost; target(TargetFilter.Creature); effect = Effects.Nothing }
        }
        rule("602.2b", "targeted by an ability whose cost then exiles the seventh card") {
            val cards = you.fillsGraveyard(7)
            you.activates(you.controls(engine(Costs.ExileFromGraveyard(2))), you.controls(targeted)) {
                copy(costPayment = costs(exiling = cards.take(2)))
            }
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("602.2b", "targeted with six by an ability whose cost then discards the seventh") {
            you.fillsGraveyard(6)
            val discard = you.holds(land())
            you.activates(you.controls(engine(Costs.Discard())), you.controls(targeted)) {
                copy(costPayment = costs(discarding = listOf(discard)))
            }
            you.graveyard.size shouldBe 7
            resolve()
            energy() shouldBe (0 to 0)
        }
        rule("601.2h", "targeted by a spell whose additional cost then changes the count") {
            val creature = you.controls(targeted)
            fun shot(cost: AdditionalCost) = instant(text = { additionalCost(cost) }) { target(TargetFilter.Creature); effect = Effects.Nothing }
            you.fillsGraveyard(6)
            val discard = you.holds(land())
            you.casts(shot(Costs.additional.DiscardCards(1)), creature) { copy(additionalCostPayment = costs(discarding = listOf(discard))) }
            you.graveyard.size shouldBe 7
            resolve()
            energy() shouldBe (0 to 0)
            you.casts(shot(Costs.additional.ExileCards(2, fromZone = CostZone.GRAVEYARD)), creature) {
                copy(additionalCostPayment = costs(exiling = you.graveyard.take(2)))
            }
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("601.2a", "a spell cast from the graveyard has left it before it targets") {
            val creature = you.controls(targeted)
            you.fillsGraveyard(6)
            val shot = you.hasInGraveyard(instant(text = { keywordAbility(KeywordAbility.flashback("{0}")) }) { target(TargetFilter.Creature); effect = Effects.Nothing })
            you.casts(shot, creature, paying = "", with = via(AlternativeCostType.FLASHBACK))
            resolve()
            energy() shouldBe (0 to 0)
        }
        rule("601.2g", "targeted before a mana ability of a card in the graveyard is activated to pay") {
            fun ember() = land { activatedAbility { cost = Costs.ExileSelf; activateFromZone = Zone.GRAVEYARD; manaAbility = true; effect = Effects.AddColorlessMana(1) } }
            val creature = you.controls(targeted)
            you.fillsGraveyard(6)
            fun paysFromTheGraveyard(cast: () -> Unit) {
                val ember = you.hasInGraveyard(ember())
                cast()
                you.activates(ember)
                pay()
                ember.inGraveyard shouldBe false
                resolve()
            }
            val shot = you.holds(targeting(TargetFilter.Creature, "{1}") { Effects.Nothing })
            paysFromTheGraveyard { submit(CastSpell(you.id, shot.id, listOf(chosenTarget(creature)), paymentStrategy = PaymentStrategy.AutoPay)) }
            energy() shouldBe (1 to 0)
            you.does(Effects.Pipeline { exile(gather(Zone.GRAVEYARD, filter = Filter.Instant)) })
            you.does(Effects.Pipeline { exile(gather(Zone.GRAVEYARD, filter = Filter.Instant)) })
            you.graveyard.size shouldBe 7
            val engine = you.controls(engine(Costs.Mana("{1}")))
            you.does(Effects.Pipeline { exile(gather(Zone.GRAVEYARD)) })
            you.graveyard.size shouldBe 1
            you.fillsGraveyard(5)
            paysFromTheGraveyard { you.activates(engine, creature) { copy(paymentStrategy = PaymentStrategy.AutoPay) } }
            energy() shouldBe (2 to 0)
        }
        rule("601.2h", "targeted by a spell for which a creature type is chosen before its costs are paid") {
            val creature = you.controls(targeted)
            you.fillsGraveyard(6)
            you.hasInGraveyard(bear)
            val shot = instant(text = {
                castTimeCreatureTypeChoice = CastTimeCreatureTypeSource.GRAVEYARD
                additionalCost(Costs.additional.ExileCards(2, fromZone = CostZone.GRAVEYARD))
            }) { target(TargetFilter.Creature); effect = Effects.Nothing }
            you.casts(shot, creature) { copy(additionalCostPayment = costs(exiling = you.graveyard.take(2))) }
            you.graveyard.size shouldBe 7
            saveAndLoad()
            chooseOption(0)
            you.graveyard.size shouldBe 5
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("602.2b", "targeted by each of an ability's activations, before that one's cost is paid") {
            val creature = you.controls(targeted)
            val engine = you.controls(engine(Costs.ExileFromGraveyard(1)))
            fun activatesTwice() = you.activates(engine, creature) {
                copy(repeatCount = 2, costPayment = costs(exiling = you.graveyard.take(1)))
            }
            you.fillsGraveyard(7)
            activatesTwice()
            (stackSize to you.graveyard.size) shouldBe (3 to 5)
            resolve()
            energy() shouldBe (1 to 0)
            you.fillsGraveyard(3)
            activatesTwice()
            (stackSize to you.graveyard.size) shouldBe (4 to 6)
            resolve()
            energy() shouldBe (3 to 0)
        }
        rule("702.132a", "targeted by a spell another player helps pay for, before the rest is paid from the graveyard") {
            val creature = you.controls(targeted)
            you.controls(static(GrantAssist()))
            you.fillsGraveyard(6)
            val ember = you.hasInGraveyard(land { activatedAbility { cost = Costs.ExileSelf; activateFromZone = Zone.GRAVEYARD; manaAbility = true; effect = Effects.AddColorlessMana(1) } })
            val shot = you.holds(targeting(TargetFilter.Creature, "{3}") { Effects.Nothing })
            opponent.addMana("{2}")
            givePriorityTo(you)
            submit(CastSpell(you.id, shot.id, listOf(chosenTarget(creature)), paymentStrategy = PaymentStrategy.AutoPay))
            chooseOption(1)
            saveAndLoad()
            chooseOption("Pay {2}")
            you.activates(ember)
            saveAndLoad()
            pay()
            ember.inGraveyard shouldBe false
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("603.10", "made a target by a spell that is itself the seventh card only afterwards") {
            val (first, second) = you.controls(bear) to you.controls(targeted)
            you.fillsGraveyard(6)
            val shot = opponent.casts(targeting(TargetFilter.Creature) { Effects.Nothing }, first)
            you.does(shot, second) { spell, creature -> Effects.ChangeTarget(to = creature, spell = spell) }
            resolve()
            energy() shouldBe (0 to 0)
        }
        rule("601.2c", "one or more creatures become targets") {
            you.controls(enchantment { atSeven(Triggers.a(creatures).becomesTarget(batch = true)) })
            val cards = you.fillsGraveyard(7)
            you.activates(you.controls(engine(Costs.ExileFromGraveyard(2))), you.controls(bear)) {
                copy(costPayment = costs(exiling = cards.take(2)))
            }
            resolve()
            energy() shouldBe (1 to 0)
        }
        rule("601.2c", "an Aura's own ability about the creature it enchants") {
            val bear = you.controls(bear)
            you.resolves(aura { atSeven(Triggers.attached.becomesTarget()) }, bear)
            val cards = you.fillsGraveyard(7)
            val engine = you.controls(engine(Costs.ExileFromGraveyard(2)))
            you.activates(engine, bear) { copy(costPayment = costs(exiling = cards.take(2))) }
            resolve()
            energy() shouldBe (1 to 0)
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
