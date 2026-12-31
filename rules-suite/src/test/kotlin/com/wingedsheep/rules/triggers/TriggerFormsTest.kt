package com.wingedsheep.rules.triggers

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** The narrower forms a trigger comes in: "one or more", "for the first time each turn", "exactly", "another", "from". */
class TriggerFormsTest : RulesTest({
    val creatures = Filter.Creature
    val mine = creatures.youControl()
    val bear = creature(2, 2)

    section("Whenever one or more…") {
        fires("become tapped", Triggers.oneOrMore(creatures).becomeTapped(), theirs = 1) {
            repeat(2) { opponent.controls(bear) }
            you.does(Patterns.Group.tapAll(Group(creatures)))
        }
        fires("become untapped", Triggers.oneOrMore(mine).becomeUntapped()) {
            repeat(2) { you.controls(bear, tapped = true) }
            advanceTo(Step.UPKEEP, whose = you)
        }
        fires("go to any graveyard", Triggers.oneOrMore(creatures).putIntoGraveyards(), theirs = 1) {
            you.controls(bear); opponent.controls(bear)
            you.does(Effects.DestroyAll(creatures))
        }
        fires("you mill", Triggers.you.mills(batch = true)) { you.does(Patterns.Library.mill(3)) }
        fires("an opponent mills, for each opponent", Triggers.anOpponent.mills(batch = true), times = 2, theirs = 1, players = 3) {
            you.does(Patterns.Library.mill(2, EffectTarget.PlayerRef(Player.EachOpponent)))
        }
        fires("you mill, each one", Triggers.you.mills(Filter.Land), times = 3) { you.does(Patterns.Library.mill(3)) }
        fires("you sacrifice", Triggers.you.sacrifices(creatures, batch = true)) {
            repeat(2) { you.controls(bear) }
            you.does(Effects.SacrificeOwn(creatures, 2))
        }
        fires("deal combat damage, for each opponent hit", Triggers.oneOrMore(mine).dealCombatDamageToAnOpponent(), times = 2, players = 3) {
            attackEach(*List(3) { you.controls(bear) to seats[1 + it % 2] }.toTypedArray())
            combatDamage()
        }
        fires("deal combat damage, whoever is hit", Triggers.oneOrMore(mine).dealCombatDamageToOneOrMorePlayers(), players = 3) {
            attackEach(you.controls(bear) to seats[1], you.controls(bear) to seats[2])
            combatDamage()
        }
        fires("deal combat damage to your opponents", Triggers.oneOrMore(mine).dealCombatDamageToOneOrMoreOpponents(), players = 3) {
            attackEach(you.controls(bear) to seats[1], you.controls(bear) to seats[2])
            combatDamage()
        }
        fires("deal combat damage to a player or battle", Triggers.oneOrMore(mine).dealCombatDamageToAPlayerOrBattle()) {
            repeat(2) { you.controls(bear) }
            attack(*you.creatures.toTypedArray())
            combatDamage()
        }
        fires("deal combat damage to you", Triggers.oneOrMore(creatures).dealCombatDamageToYou()) {
            repeat(2) { opponent.controls(bear) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            attack(*opponent.creatures.toTypedArray(), defender = you)
            combatDamage()
        }
        fires("get counters", Triggers.a(mine).getsCounters(CounterType.PLUS_ONE_PLUS_ONE, batch = true)) {
            repeat(2) { you.controls(bear) }
            you.does(Effects.ForEachInGroup(Group(mine)) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, it) })
        }
        fires("dice are rolled", Triggers.you.rollsDice()) { you.does(Effects.RollDice(Amount.Fixed(2))) }
        fires("leave the battlefield, dying or not", Triggers.oneOrMore(mine).leave(), times = 2) {
            repeat(2) { you.controls(bear) }
            you.does(Effects.DestroyAll(creatures))
            you.does(you.controls(bear)) { Effects.ReturnToHand(it) }
        }
        fires("deal combat damage to an opponent, whoever controls them", Triggers.oneOrMore(creatures).dealCombatDamageToAnOpponent(anyController = true), players = 3) {
            val raiders = List(2) { thirdPlayer.controls(bear) }
            advanceTo(Step.PRECOMBAT_MAIN, whose = thirdPlayer)
            attack(*raiders.toTypedArray(), defender = opponent)
            combatDamage()
        }
        fires("tokens are created by you, not merely put onto the battlefield", Triggers.you.createOneOrMoreTokens()) {
            you.does(Effects.CreateTreasure(2))
            you.does(you.casts(bear)) { Effects.CopyTargetSpell(it) }
            you.tokens.size shouldBe 3
        }
        fires("lands enter without being played", Triggers.oneOrMore(Filter.Land.youControl()).enter(excludePlayedLands = true)) {
            you.plays(you.holds(land()))
            repeat(2) { you.hasInGraveyard(land()) }
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD, filter = Filter.Land), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You)) })
        }
        fires("a noncreature source you control deals damage, once for all it damages at the same time", Triggers.a(Filter.Noncreature.youControl()).dealsDamage(), theirs = 1) {
            repeat(2) { opponent.controls(creature(0, 9)) }
            you.resolves(spell(Patterns.Group.dealDamageToAll(2, Group(Filter.Creature.opponentControls()))))
            opponent.resolves(spell(Patterns.Group.dealDamageToAll(2, Group(Filter.Creature.youControl()))))
            attack(you.controls(bear))
            block()
            combatDamage()
        }
        fires("are dealt exactly 2 damage by one source, for each source", Triggers.a(anything.youControl()).dealsDamage(exactly = 2, perSource = true), times = 3) {
            repeat(2) { opponent.controls(creature(0, 9)) }
            you.resolves(spell(Patterns.Group.dealDamageToAll(2, Group(Filter.Creature.opponentControls()))))
            attack(you.controls(bear), you.controls(bear), you.controls(creature(1, 1)))
            block()
            combatDamage()
        }
    }

    section("Another one, not itself") {
        fun Section.another(words: String, trigger: ObjectTriggerSubject.() -> TriggerSpec, text: CardBuilder.() -> Unit = {}, event: Game.(Obj) -> Unit) = fact(words) {
            val watcher = you.controls(creature(2, 2) { countsEach(Triggers.another(mine).trigger()); text() })
            event(watcher)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
            event(you.controls(creature(2, 2, text = text)))
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        another("fights", { fights() }) { fighter -> you.does(fighter, opponent.controls(creature(0, 9))) { a, b -> Effects.Fight(a, b) } }
        another("loses counters", { losesCounters() }) { bear ->
            bear.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.does(bear) { Effects.RemoveAllCounters(it) }
        }
        another("becomes tapped", { becomesTapped() }) { bear -> you.does(bear) { Effects.Tap(it) } }
        another("becomes untapped", { becomesUntapped() }) { bear -> you.does(bear) { Effects.Tap(it) then Effects.Untap(it) } }
        another("becomes a target", { becomesTarget() }) { bear -> you.does(bear) { Effects.Tap(it) } }
        another("explores", { explores() }) { bear -> you.does(bear) { Effects.Explore(it) } }
        another("connives", { connives() }) { bear -> you.does(bear) { Effects.Connive(it) } }
        another("deals damage", { dealsDamage() }) { bear -> you.does(bear) { Effects.DealDamage(Amount.Fixed(1), EffectTarget.PlayerRef(Player.EachOpponent), damageSource = it) } }
        rule("608.2h", "an ability has what its Aura enchanted deal the damage, though both are gone") {
            val host = you.controls(creature(2, 2, Keyword.INFECT))
            val curse = you.resolves(aura {
                activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent), damageSource = EffectTarget.EnchantedCreature) }
            }, host)
            you.activates(curse)
            opponent.casts(destroySpell, host)
            resolve()
            (curse.inGraveyard to opponent.counters(CounterType.POISON)) shouldBe (true to 1)
        }
        another("deals damage to you", { dealsDamage(to = Recipient.You) }) { bear -> you.does(bear) { Effects.DealDamage(Amount.Fixed(1), EffectTarget.Controller, damageSource = it) } }
        another("becomes saddled", { becomesSaddled() }) { bear -> you.does(bear) { Effects.BecomeSaddled(it) } }
        another("becomes renowned", { becomesRenowned() }) { bear -> you.does(bear) { Effects.BecomeRenowned(it) } }
        another("becomes monstrous", { becomesMonstrous() }) { bear -> you.does(bear) { Effects.BecomeMonstrous(it) } }
        another("becomes crewed", { becomesCrewed() }, text = { keywordAbility(KeywordAbility.crew(1)) }) { ship ->
            you.takes { CrewVehicle(it, ship.id, listOf(you.controls(creature(1, 1)).id)) }
        }
        another("is dealt damage", { isDealtDamage() }) { bear -> you.resolves(damageSpell(1), bear) }
        fact("transforms") {
            fun wolf() = you.controls(CardDefinition.doubleFacedPermanent(creature(1, 1) { countsEach(Triggers.another(mine).transforms()) }, creature(2, 2, cost = "") { countsEach(Triggers.another(mine).transforms()) }))
            val (one, _) = wolf() to wolf()
            you.does(one) { Effects.Transform(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
    }

    section("Only sometimes") {
        fires("a white damage spell with lifelink and a separate gain causes two gains",
            Triggers.you.gainsLife(causedBySpell = Filter.InstantOrSorcery.withColor(Color.WHITE)), times = 2) {
            you.resolves(instant(cost = "{R}{W}", text = { keywords(Keyword.LIFELINK) }) {
                effect = Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent)) then gainLife()
            })
        }
        fires("life gained because of a white instant, even one an opponent controls",
            Triggers.you.gainsLife(causedBySpell = Filter.InstantOrSorcery.withColor(Color.WHITE)), times = 2) {
            you.resolves(spell(gainLife(), cost = "{G}"))
            you.resolves(spell(gainLife(), cost = "{W}"))
            opponent.resolves(spell(Effects.GainLife(2, EffectTarget.PlayerRef(Player.EachOpponent)), cost = "{W}"))
            val source = you.controls(artifact {
                activatedAbility { cost = Costs.Tap; effect = gainLife() }
            })
            you.activates(source)
            resolve()
        }
        fires("the first time each turn you gain life", Triggers.you.gainsLife(firstTimeEachTurn = true)) {
            repeat(2) { you.does(gainLife()) }
        }
        fact("losing zero life leaves the first loss of the turn available") {
            you.controls(enchantment { countsEach(Triggers.you.losesLife(firstTimeEachTurn = true)) })
            for ((loss, triggers) in listOf(0 to 0, 1 to 1, 1 to 1)) {
                you.does(Effects.LoseLife(loss, EffectTarget.Controller))
                you.counters(CounterType.ENERGY) shouldBe triggers
            }
        }
        for ((words, trigger) in mapOf("gain" to Triggers.you.gainsLife(), "lose" to Triggers.you.losesLife())) {
            rule("119.5", "you $words life by having your life total set") {
                you.controls(enchantment { countsEach(trigger) })
                val sequence = if (words == "gain") listOf(20 to 0, 10 to 0, 15 to 1) else listOf(20 to 0, 25 to 0, 15 to 1)
                for ((total, triggered) in sequence) {
                    you.does(Effects.SetLifeTotal(total))
                    you.counters(CounterType.ENERGY) shouldBe triggered
                }
            }
        }
        rule("606.4", "loyalty counters are put on or removed, as the cost of an ability too") {
            for ((change, trigger) in mapOf(1 to Triggers.self.getsCounters(CounterType.LOYALTY), -1 to Triggers.self.losesCounters(CounterType.LOYALTY))) {
                val before = you.counters(CounterType.ENERGY)
                you.activates(you.controls(planeswalker(3) { countsEach(trigger); loyaltyAbility(change) { effect = Effects.Nothing } }))
                resolve()
                you.counters(CounterType.ENERGY) shouldBe before + 1
            }
        }
        fires("you lose exactly 2 life", Triggers.you.losesLife(exactly = 2)) {
            listOf(1, 2, 3).forEach { you.does(Effects.LoseLife(it, EffectTarget.Controller)) }
        }
        fires("not 2 life in one go from two creatures", Triggers.anOpponent.losesLife(exactly = 1), times = 0) {
            attack(you.controls(creature(1, 1)), you.controls(creature(1, 1)))
            combatDamage()
        }
        fires("the first time each turn you cycle", Triggers.you.cycles(firstTimeEachTurn = true)) {
            repeat(2) { you.takes { CycleCard(it, you.holds(land { keywordAbility(KeywordAbility.cycling("{0}")) }).id) } }
        }
        fires("the first time each turn you surveil", Triggers.you.surveils(firstTimeEachTurn = true)) {
            repeat(2) { you.does(Patterns.Library.surveil(1)); if (decision != null) choose() }
        }
        fires("the first time each turn you create a token", Triggers.you.createsToken(firstTimeEachTurn = true)) {
            repeat(2) { you.does(Effects.CreateTreasure(1)) }
        }
        fires("you create a token of a kind", Triggers.you.createsToken(Filter.Artifact)) {
            you.does(Effects.CreateTreasure(1))
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
        }
        fires("the first time each turn it gets counters", Triggers.a(mine).getsCounters(CounterType.PLUS_ONE_PLUS_ONE, firstTimeEachTurn = true)) {
            val target = you.controls(bear)
            repeat(2) { you.does(target) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) } }
        }
        fires("it gets counters, for each one", Triggers.a(mine).getsCounters(CounterType.PLUS_ONE_PLUS_ONE, perCounter = true), times = 3) {
            you.does(you.controls(bear)) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, it) }
        }
        fires("it gets its third counter", Triggers.a(mine).getsCounters(CounterType.CHARGE, nth = 3)) {
            val target = you.controls(bear)
            listOf(2, 2, 1).forEach { n -> you.does(target) { Effects.AddCounters(CounterType.CHARGE, n, it) } }
        }
        fires("you put counters on it, not an opponent", Triggers.a(mine).getsCounters(CounterType.PLUS_ONE_PLUS_ONE, by = Player.You)) {
            val target = you.controls(bear)
            listOf(you, opponent).forEach { seat -> seat.does(target) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) } }
        }
        fires("the first time each turn it becomes a target", Triggers.a(mine).becomesTarget(firstTimeEachTurn = true)) {
            val target = you.controls(bear)
            repeat(2) { you.does(target) { Effects.Tap(it) } }
        }
        fires("one spell targets several, once", Triggers.a(mine).becomesTarget(batch = true)) {
            you.does(you.controls(bear), you.controls(bear)) { a, b -> Effects.Tap(a) then Effects.Tap(b) }
        }
        fires("it is the only target", Triggers.a(mine).becomesTarget(targetsOnlyIt = true)) {
            val (first, second) = List(2) { you.controls(bear) }
            you.does(first, second) { a, b -> Effects.Tap(a) then Effects.Tap(b) }
            you.does(first) { Effects.Untap(it) }
        }
        fires("an ability, not a spell, targets it", Triggers.a(mine).becomesTarget(abilitiesOnly = true)) {
            val target = you.controls(bear)
            you.does(target) { Effects.Tap(it) }
            you.activates(you.controls(artifact {
                activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.Untap(it) }
            }), target)
        }
        fires("more damage than it needed", Triggers.a().dealsDamage(requireExcess = true), theirs = 1) {
            you.resolves(damageSpell(2), opponent.controls(bear))
            you.resolves(damageSpell(3), opponent.controls(bear))
        }
        fires("you cast your second spell of a kind each turn", Triggers.you.castsNth(2, creatures)) {
            listOf(bear, artifact(), bear, bear).forEach { you.resolves(it) }
        }
        fires("an effect of yours makes you lose exactly 1 life", Triggers.you.losesLife(exactly = 1, cause = LifeChangeCause.OwnSpellOrAbility)) {
            you.does(Effects.LoseLife(1, EffectTarget.Controller))
            you.does(Effects.LoseLife(2, EffectTarget.Controller))
            opponent.does(you) { Effects.LoseLife(1, it) }
        }
        fires("a player's own effect makes them lose life, not damage from it",
            Triggers.anyPlayer.losesLife(cause = LifeChangeCause.OwnSpellOrAbility), theirs = 1) {
            opponent.does(Effects.LoseLife(2, EffectTarget.Controller))
            you.resolves(damageSpell(1), you)
        }
        fires("an activated ability targets it", Triggers.a(mine).becomesTarget(activatedOnly = true)) {
            val target = you.controls(bear)
            you.does(target) { Effects.Tap(it) }
            you.resolves(artifact { triggeredAbility { trigger = Triggers.self.enters(); val it = target(TargetFilter.Creature); effect = Effects.Untap(it) } })
            if (decision != null) { chooseTargets(target); resolve() }
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; val it = target(TargetFilter.Creature); effect = Effects.Untap(it) } }), target)
        }
        fires("you activate an ability by sacrificing something", Triggers.you.activatesAbility(requireSacrificeInCost = true)) {
            for (price in listOf(Costs.SacrificeSelf, Costs.Tap)) {
                you.activates(you.controls(artifact { activatedAbility { cost = price; effect = gainLife() } }))
                resolve()
            }
        }
        fires("you activate an ability by spending three mana or more", Triggers.you.activatesAbility(minimumManaSpent = 3)) {
            for (price in listOf("{2}", "{3}")) {
                you.activates(you.controls(artifact { activatedAbility { cost = Costs.Mana(price); effect = gainLife() } }), paying = price)
                resolve()
            }
        }
        fires("the same, by cycling", Triggers.you.activatesAbility(minimumManaSpent = 3)) {
            for (price in listOf("{2}", "{3}")) {
                val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling(price)) })
                you.takes(price) { CycleCard(it, card.id, PaymentStrategy.FromPool) }
                resolve()
            }
        }
        fires("you activate a cycling ability", Triggers.you.activatesAbility(keywords = setOf(Keyword.CYCLING))) {
            you.takes { CycleCard(it, you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{0}")) }).id) }
            resolve()
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Free; effect = gainLife() } }))
        }
        fires("you activate an ability with {X} in its cost", Triggers.you.activatesAbility(requireXInCost = true)) {
            for (price in listOf("{X}", "{1}")) {
                you.activates(you.controls(artifact { activatedAbility { cost = Costs.Mana(price); effect = gainLife() } }), x = if (price == "{X}") 1 else null, paying = "{1}")
                resolve()
            }
        }
        fires("a creature entering triggers its own ability", Triggers.you.permanentEnteringTriggersAbility(ofEntering = creatures)) {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.a(creatures).enters(); effect = Effects.Nothing } })
            you.resolves(bear)
            you.resolves(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.Nothing } })
        }
    }

    section("Whose, and from where") {
        fires("you sacrifice another permanent", Triggers.you.sacrificesAnother()) {
            you.controls(artifact())
            you.does(Effects.SacrificeOwn(Filter.Artifact))
        }
        fires("you cast or copy a spell", Triggers.you.castsOrCopies(), times = 2, theirs = 4) {
            opponent.resolves(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it) }, opponent.casts(spell(gainLife())))
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it) }, opponent.casts(spell(gainLife())))
        }
        fires("you play a land from exile", Triggers.you.playsLandFrom(Zone.EXILE)) {
            val exiled = you.hasInExile(land())
            you.does(exiled) { Effects.Pipeline { run(Effects.GrantMayPlayFromExile(gather(CardSource.ChosenTargets))) } }
            you.plays(exiled)
        }
        fires("you search your library", Triggers.you.searchesLibrary()) {
            you.does(Patterns.Library.searchLibrary(creatures, count = 1))
            if (decision != null) choose()
        }
        for (own in listOf(true, false)) {
            val whose = if (own) "your own" else "an opponent's"
            fires("you search $whose library and find nothing", Triggers.you.searchesLibrary(), times = if (own) 1 else 0) {
                you.does(Effects.Pipeline {
                    val library = gather(CardSource.FromZone(Zone.LIBRARY, if (own) Player.You else Player.EachOpponent), search = true)
                    chooseUpTo(1, library)
                    run(Effects.EmitLibrarySearched())
                })
                if (decision != null) choose()
            }
        }
        fires("a spell you cast is countered by an opponent", Triggers.you.hasSpellCountered()) {
            opponent.casts(counterSpell, you.casts(spell(gainLife())))
        }
        fires("your own counter also counts the spell you cast", Triggers.you.hasSpellCountered()) {
            you.casts(counterSpell, you.casts(spell(gainLife())))
        }
        fires("you counter a spell", Triggers.you.countersASpell()) {
            you.casts(counterSpell, opponent.casts(spell(gainLife())))
        }
        fires("you pay life, not lose it", Triggers.you.paysLife()) {
            you.does(Effects.LoseLife(1, EffectTarget.Controller))
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.PayLife(1); effect = Effects.Nothing } }))
        }
        fires("you proliferate, even with nothing to choose", Triggers.you.proliferates()) { you.does(Effects.Proliferate()) }
        fires("an opponent loses the game", Triggers.anOpponent.losesGame(), players = 3) { opponent.does(Effects.LoseGame(EffectTarget.Controller)) }
        fires("a permanent is tapped for mana", Triggers.you.tapsPermanentForMana(Filter.Artifact)) {
            you.activates(you.controls(artifact { activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddColorlessMana(1) } }))
        }
        fires("a player is attacked by enough creatures", Triggers.you.attacksAPlayer(minAttackers = 2), players = 3) {
            attackEach(*List(3) { you.controls(bear) to seats[1 + it % 2] }.toTypedArray())
        }
        fact("an ability of the enchanted permanent is activated") {
            val bear = you.controls(creature(2, 2) { activatedAbility { cost = Costs.Free; effect = Effects.Nothing } })
            you.resolves(aura { countsEach(Triggers.attached.hasAbilityActivated()) }, bear)
            you.activates(bear)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fires("a permanent entering triggers an ability of yours", Triggers.you.permanentEnteringTriggersAbility()) {
            you.resolves(creature(1, 1) { triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.Nothing } })
        }
        itself("it leaves, exiled to pay for a spell", Triggers.self.leaves()) {
            you.resolves(instant(text = { additionalCost(Costs.additional.ExileCards(1, creatures, fromZone = CostZone.BATTLEFIELD)) }) { effect = gainLife() }) {
                copy(additionalCostPayment = costs(exiling = listOf(you.creatures.single())))
            }
        }
        itself("it is sacrificed", Triggers.self.isSacrificed()) { you.does(Effects.SacrificeOwn(creatures)) }
        fact("this card is cycled") {
            you.takes { CycleCard(it, you.holds(land {
                keywordAbility(KeywordAbility.cycling("{0}"))
                triggeredAbility { trigger = Triggers.self.isCycled(); effect = gainLife() }
            }).id) }
            resolve()
            you.life shouldBe 21
        }
        rule("603.10a", "another creature dies, but not at the same time as this card") {
            val scourge = creature(2, 2) {
                triggeredAbility { trigger = Triggers.another(mine).dies(); triggerZones = setOf(Zone.GRAVEYARD); effect = gainLife() }
            }
            you.controls(scourge); you.controls(creature(1, 1))
            you.does(Effects.DestroyAll(Filter.Creature))
            you.life shouldBe 20
            you.does(you.controls(creature(1, 1))) { Effects.Destroy(it) }
            you.life shouldBe 21
            // Nor does it see itself die.
            you.does(you.controls(creature(2, 2) {
                triggeredAbility { trigger = Triggers.a(mine).dies(); triggerZones = setOf(Zone.GRAVEYARD); effect = gainLife(5) }
            })) { Effects.Destroy(it) }
            you.life shouldBe 22
        }
        rule("400.7", "a card is sacrificed or cycled, but not when the same card is lost another way later") {
            you.controls(enchantment { countsEach(Triggers.you.sacrifices(creatures)); countsEach(Triggers.you.cycles()) })
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.cycling("{0}")) })
            fun back(to: Zone) = you.resolves(targeting(TargetFilter.CardInGraveyard) { Effects.Move(it, to) }, bear)
            you.does(Effects.SacrificeOwn(creatures))
            back(Zone.BATTLEFIELD)
            you.does(bear) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            back(Zone.HAND)
            you.takes { CycleCard(it, bear.id) }
            resolve()
            back(Zone.HAND)
            you.does(Patterns.Hand.discardHand())
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("this card goes to a graveyard from a hand, not from the battlefield") {
            val card = creature(2, 2) {
                triggeredAbility {
                    trigger = Triggers.self.changesZone(from = Zone.HAND, to = Zone.GRAVEYARD)
                    triggerZones = setOf(Zone.GRAVEYARD)
                    effect = gainLife()
                }
            }
            you.does(you.controls(card)) { Effects.Destroy(it) }
            you.life shouldBe 20
            you.holds(card)
            you.does(Patterns.Hand.discardHand())
            you.life shouldBe 21
        }
        fact("another creature is blocked, not itself") {
            val chief = you.controls(creature(2, 2) { countsEach(Triggers.another(mine).becomesBlocked()) })
            val grunt = you.controls(bear)
            val walls = List(2) { opponent.controls(creature(0, 9)) }
            attack(chief, grunt)
            block(walls[0] to chief, walls[1] to grunt)
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("another player gains control of it, and its old controller still gets the ability") {
            val thief = you.controls(creature(2, 2) { countsEach(Triggers.a().controlChanges(ControlChangeDirection.LOST, toOpponent = true)) })
            opponent.does(thief) { Effects.GainControl(it) }
            (you.counters(CounterType.ENERGY) to opponent.counters(CounterType.ENERGY)) shouldBe (1 to 0)
        }
        rule("603.10a", "a permanent you own goes to your hand, whoever controls it, this one too") {
            val mage = you.controls(enchantment { countsEach(Triggers.a(Filter.Permanent.ownedByYou()).leaves(to = Zone.HAND)) })
            val (yours, theirs) = you.controls(bear) to opponent.controls(bear)
            opponent.does(yours) { Effects.GainControl(it) }
            you.does(theirs) { Effects.GainControl(it) }
            you.does(theirs) { Effects.ReturnToHand(it) }
            (theirs.zone to you.counters(CounterType.ENERGY)) shouldBe (Zone.HAND to 0)
            you.does(yours) { Effects.ReturnToHand(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(mage) { Effects.ReturnToHand(it) }
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("this card is discarded, not another one while it is on the battlefield") {
            val skeleton = creature(2, 2) { triggeredAbility { trigger = Triggers.self.isDiscarded(); effect = gainLife() } }
            you.controls(skeleton)
            you.holds(land())
            you.does(Patterns.Hand.discardHand())
            you.life shouldBe 20
            you.holds(skeleton)
            you.does(Patterns.Hand.discardHand())
            you.life shouldBe 21
        }
        fact("you discard to an opponent’s effect, excluding your own effects") {
            you.controls(enchantment {
                countsEach(Triggers.you.discards(cause = ZoneChangeCause.DiscardedByOpponentEffect))
            })
            you.holds(bear)
            you.does(you) { Effects.Discard(1, it) }
            you.counters(CounterType.ENERGY) shouldBe 0
            you.holds(bear)
            opponent.does(you) { Effects.Discard(1, it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("you discard, but an ability that works on the battlefield doesn't see its own card cycled") {
            you.takes { CycleCard(it, you.holds(creature(1, 1) {
                keywordAbility(KeywordAbility.cycling("{0}"))
                countsEach(Triggers.you.discards(batch = true))
            }).id) }
            resolve()
            you.counters(CounterType.ENERGY) shouldBe 0
        }
        fact("this card returns from the graveyard to your hand, once, even if it is discarded right after") {
            val lizard = you.hasInGraveyard(creature(2, 3) {
                triggeredAbility { triggerZone = Zone.GRAVEYARD; trigger = Triggers.self.changesZone(from = Zone.GRAVEYARD, to = Zone.HAND); effect = gainLife() }
            })
            you.does(Patterns.Hand.discardHand())
            you.does(lizard) { Effects.ReturnToHand(it) then Patterns.Hand.discardHand() }
            (you.life to lizard.zone) shouldBe (21 to Zone.GRAVEYARD)
            opponent.controls(static(LoseAllAbilities.cardsInGraveyards()))
            you.does(lizard) { Effects.ReturnToHand(it) }
            you.life shouldBe 21
        }
        fact("the enchanted creature's controller's upkeep, nobody else's") {
            val bear = opponent.controls(bear)
            you.resolves(aura { triggeredAbility { trigger = Triggers.attached.beginningOf(Step.UPKEEP); effect = gainLife() } }, bear)
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            you.life shouldBe 21
            advanceTo(Step.PRECOMBAT_MAIN, whose = you)
            you.life shouldBe 21
        }
        fact("cards are exiled from one of two zones, not from another") {
            you.controls(enchantment { countsEach(Triggers.oneOrMore(creatures.youControl()).putIntoExile(setOf(Zone.BATTLEFIELD, Zone.GRAVEYARD), includeTokens = true)) })
            for (card in listOf(you.holds(bear), you.hasInGraveyard(bear), you.controls(bear))) you.does(Effects.Move(EffectTarget.SpecificEntity(card.id), Zone.EXILE))
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("a library is shuffled, once for each time it is told to be") {
            opponent.controls(enchantment { triggeredAbility { trigger = Triggers.anOpponent.shufflesLibrary(); effect = gainLife() } })
            you.resolves(instant { effect = Effects.ShuffleLibrary() then Effects.ShuffleIntoLibrary(EffectTarget.Self) })
            opponent.life shouldBe 22
        }
        fact("it dies or leaves: once when it dies, though that is both") {
            fun one() = you.controls(creature(2, 2) { countsEach(Triggers.or(Triggers.self.dies(), Triggers.self.leaves())) })
            you.does(one()) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(one()) { Effects.Exile(it) }
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("it enters or dies, not when it is exiled") {
            fun one() = you.controls(creature(2, 2) { countsEach(Triggers.or(Triggers.self.enters(), Triggers.self.dies())) })
            you.does(one()) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(one()) { Effects.Exile(it) }
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("it enters or deals combat damage to a player, each of the two") {
            val attacker = you.resolves(creature(2, 2, Keyword.HASTE) {
                countsEach(Triggers.or(Triggers.self.enters(), Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)))
            })
            you.counters(CounterType.ENERGY) shouldBe 1
            attack(attacker)
            combatDamage()
            (opponent.life to you.counters(CounterType.ENERGY)) shouldBe (18 to 2)
        }
        fact("a creature you control dies or deals combat damage to a player, each of the two") {
            val either = Triggers.a(mine)
            you.controls(enchantment { countsEach(Triggers.or(either.dies(), either.dealsCombatDamage(Recipient.AnyPlayer))) })
            val attacker = you.controls(bear)
            attack(attacker)
            combatDamage()
            (opponent.life to you.counters(CounterType.ENERGY)) shouldBe (18 to 1)
            you.does(attacker) { Effects.Destroy(it) }
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("it or another of its kind deals combat damage to a player, once for each, not for others") {
            val kin = mine.withSubtype("Tyranid")
            val brood = you.controls(creature(2, 2, type = "Creature — Tyranid") {
                countsEach(Triggers.or(Triggers.self.dealsCombatDamage(Recipient.AnyPlayer), Triggers.another(kin).dealsCombatDamage(Recipient.AnyPlayer)))
            })
            attack(brood, you.controls(creature(2, 2, type = "Creature — Tyranid")), you.controls(bear))
            combatDamage()
            (opponent.life to you.counters(CounterType.ENERGY)) shouldBe (14 to 2)
        }
        fact("it or any creature you control deals combat damage to a player, once though its damage is both") {
            attack(you.controls(creature(2, 2) {
                countsEach(Triggers.or(Triggers.self.dealsCombatDamage(Recipient.AnyPlayer), Triggers.a(mine).dealsCombatDamage(Recipient.AnyPlayer)))
            }))
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("you gain life or are dealt damage by a source an opponent controls") {
            you.controls(enchantment { countsEach(Triggers.or(Triggers.you.gainsLife(), Triggers.a(Filter.Any.opponentControls()).dealsDamage(Recipient.You))) })
            opponent.resolves(damageSpell(1), you)
            you.counters(CounterType.ENERGY) shouldBe 1
            you.does(gainLife())
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("one or more creatures you control deal combat damage to a player, or one dies: once for the combat damage") {
            you.controls(enchantment {
                countsEach(Triggers.or(Triggers.a(mine).dies(), Triggers.a(mine).dealsDamage(Recipient.AnyPlayer, DamageType.Combat, batch = true)))
            })
            attack(you.controls(bear), you.controls(bear))
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 1
        }
        fact("it enters or deals damage, once for all the damage it deals at the same time, on itself or an Aura") {
            val trampler = you.controls(creature(5, 5, Keyword.TRAMPLE) { countsEach(Triggers.or(Triggers.self.enters(), Triggers.self.dealsDamage())) })
            you.resolves(aura { triggeredAbility { trigger = Triggers.or(Triggers.attached.dies(), Triggers.attached.dealsDamage()); effect = gainLife() } }, trampler)
            val blocker = opponent.controls(bear)
            attack(trampler)
            block(blocker to trampler)
            combatDamage()
            Triple(opponent.life, you.counters(CounterType.ENERGY), you.life) shouldBe Triple(17, 1, 21)
        }
        rule("603.2d", "it enters or deals combat damage to a player, an additional time for the damage") {
            you.controls(static(AdditionalDamageTriggers(mine, Recipient.AnyPlayer, DamageType.Combat)))
            attack(you.controls(creature(2, 2) {
                countsEach(Triggers.or(Triggers.self.enters(), Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)))
            }))
            combatDamage()
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("your opponents' sources damage you, and their sources damage your permanents, each its own ability") {
            val theirs = Triggers.a(Filter.Any.opponentControls())
            you.controls(enchantment {
                countsEach(theirs.dealsDamage(Recipient.You))
                countsEach(theirs.dealsDamage(Recipient.PermanentYouControl))
            })
            opponent.resolves(damageSpell(1), you)
            you.counters(CounterType.ENERGY) shouldBe 1
            opponent.resolves(damageSpell(1), you.controls(creature(1, 5)))
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        rule("113.6b", "nothing on the battlefield, if it works only from the graveyard") {
            val ghoul = creature(2, 2) {
                triggeredAbility { trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT); triggerZones = setOf(Zone.GRAVEYARD); effect = gainLife() }
                triggeredAbility { trigger = Triggers.another(mine).leaves(); triggerZones = setOf(Zone.GRAVEYARD); effect = gainLife() }
            }
            val it = you.controls(ghoul)
            you.does(you.controls(creature(1, 1))) { Effects.Destroy(it) }
            advanceTo(Step.BEGIN_COMBAT); resolve()
            you.life shouldBe 20
            you.does(it) { Effects.Destroy(it) }
            you.does(you.controls(creature(1, 1))) { Effects.Destroy(it) }
            you.life shouldBe 21
        }
    }

    section("How much") {
        fun amounts(words: String, trigger: TriggerSpec, amount: Amount, expected: Int, event: Game.() -> Unit) =
            fact(words) {
                you.controls(enchantment { triggeredAbility { this.trigger = trigger; effect = Effects.AddDynamicCounters(CounterType.ENERGY, amount, EffectTarget.Controller) } })
                event()
                resolve()
                you.counters(CounterType.ENERGY) shouldBe expected
            }
        amounts("life was gained", Triggers.you.gainsLife(), DynamicAmounts.triggerLifeGained(), 3) { you.does(gainLife(3)) }
        amounts("life was lost", Triggers.you.losesLife(), DynamicAmounts.triggerLifeLost(), 3) { you.does(Effects.LoseLife(3, EffectTarget.Controller)) }
        amounts("counters were put on", Triggers.a().getsCounters(), DynamicAmounts.triggerCountersPlaced(), 3) {
            you.does(you.controls(bear)) { Effects.AddCounters(CounterType.CHARGE, 3, it) }
        }
        amounts("cards were discarded", Triggers.you.discards(batch = true), DynamicAmounts.triggerDiscardCount(), 2) {
            repeat(2) { you.holds(bear) }
            you.does(Patterns.Hand.discardHand())
        }
        amounts("the die showed", Triggers.you.rollsDie(), DynamicAmounts.triggerDieResult(), 1) { you.does(Effects.RollDice(sides = 1)) }
        amounts("its power was", Triggers.a().dies(), DynamicAmounts.triggeringPower(), 2) { you.does(you.controls(bear)) { Effects.Destroy(it) } }
        // The creature that gives the bonus comes first.
        fun Game.lordFirst() = you.creatures.sortedByDescending { it.toughness == 1 }
        fun Game.oneByOne(move: (EffectTarget) -> Effect) = you.casts(instant {
            effect = List(3) { move(target(TargetFilter.Creature)) }.reduce { first, next -> first then next }
        }, *lordFirst().toTypedArray())
        fun Game.payWithAll(price: AbilityCost, paid: (List<Obj>) -> AdditionalCostPayment) {
            val altar = you.controls(artifact { activatedAbility { cost = price; effect = gainLife() } })
            you.activates(altar) { copy(costPayment = paid(lordFirst())) }
        }
        fun eachCollected(move: (EffectTarget) -> Effect) = Effects.Pipeline {
            run(Effects.ForEachInCollection(gather(CardSource.BattlefieldMatching(creatures)), move(EffectTarget.IterationEntity)))
        }
        fun Game.eachOfAll(move: (EffectTarget) -> Effect) = you.does(eachCollected(move))
        fun Game.fromPrison(exile: () -> Effect) = you.activates(you.controls(enchantment { activatedAbility { cost = Costs.Free; effect = exile() } }))
        for ((words, event) in listOf<Pair<String, Game.() -> Unit>>(
            "destroyed" to { you.does(Effects.DestroyAll(creatures)) },
            "exiled" to { you.does(Effects.Pipeline { exile(gather(CardSource.BattlefieldMatching(creatures))) }) },
            "each destroyed" to { you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.Destroy(it) }) },
            "each exiled" to { you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.Exile(it) }) },
            "dealt lethal damage" to { you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.DealDamage(9, it) }) },
            "sacrificed" to { you.does(Effects.SacrificeAll(creatures)) },
            "returned to hand" to { you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.ReturnToHand(it) }) },
            "targeted and exiled" to {
                you.casts(instant { targets(TargetFilter.Creature, count = 3); effect = Effects.Pipeline { exile(gather(CardSource.ChosenTargets)) } }, *you.creatures.toTypedArray())
            },
            "targeted and each destroyed" to {
                you.casts(instant { targets(TargetFilter.Creature, count = 3); effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0))) }, *you.creatures.toTypedArray())
            },
            "declared one by one and destroyed" to { oneByOne { Effects.Destroy(it) } },
            "declared one by one and exiled" to { oneByOne { Effects.Exile(it) } },
            "declared one by one and returned to hand" to { oneByOne { Effects.ReturnToHand(it) } },
            "destroyed as a target and all the others" to {
                you.casts(instant {
                    val target = target(TargetFilter.Creature)
                    effect = Effects.Destroy(target) then Effects.ForEachInGroup(Group(creatures)) { Effects.Destroy(it) }
                }, lordFirst().first())
            },
            "exiled as a target and a collection" to {
                you.casts(instant {
                    val target = target(TargetFilter.Creature)
                    effect = Effects.Pipeline {
                        val all = gather(CardSource.BattlefieldMatching(creatures, excludeChosenTargets = true))
                        run(Effects.Exile(target))
                        exile(all)
                    }
                }, lordFirst().first())
            },
            "sacrificed to pay a cost" to { payWithAll(Costs.SacrificeMultiple(3, creatures)) { costs(sacrificing = it) } },
            "sacrificed in any number to pay a cost" to { payWithAll(Costs.SacrificePermanents(creatures)) { costs(choosing = it) } },
            "exiled to pay a cost" to { payWithAll(Costs.ExilePermanentsFixed(3, creatures)) { costs(exiling = it) } },
            "exiled in any number to pay a cost" to { payWithAll(Costs.ExilePermanents(creatures)) { costs(choosing = it) } },
            "returned to hand to pay a cost" to { payWithAll(Costs.ReturnToHand(creatures, 3)) { costs(returning = it) } },
            "sacrificed to cast a spell" to {
                val price = Costs.additional.SacrificePermanent(creatures, 3)
                you.casts(instant(text = { additionalCost(price) }) { effect = gainLife() }) { copy(additionalCostPayment = costs(sacrificing = lordFirst())) }
            },
            "each sacrificed" to { you.does(Effects.ForEachInGroup(Group(creatures)) { Effects.SacrificeTarget(it) }) },
            "collected and each sacrificed" to { eachOfAll { Effects.SacrificeTarget(it) } },
            "declared one by one and sacrificed" to { oneByOne { Effects.SacrificeTarget(it) } },
            "exiled until something leaves" to { fromPrison { Effects.MoveUntilSourceLeaves(Group(creatures), Zone.EXILE) } },
            "each exiled until something leaves" to { fromPrison { Effects.ForEachInGroup(Group(creatures)) { Effects.MoveUntilSourceLeaves(it, Zone.EXILE) } } },
            "collected and each exiled until something leaves" to { fromPrison { eachCollected { Effects.MoveUntilSourceLeaves(it, Zone.EXILE) } } },
            "exiled until something leaves as a target and all the others" to {
                val prison = you.controls(enchantment {
                    activatedAbility {
                        cost = Costs.Free
                        val target = target(TargetFilter.Creature)
                        effect = Effects.MoveUntilSourceLeaves(target, Zone.EXILE) then Effects.MoveUntilSourceLeaves(Group(creatures), Zone.EXILE)
                    }
                })
                you.activates(prison, lordFirst().first())
            },
            "put on top and on the bottom of a library, in an order you choose," to {
                you.does(Effects.Pipeline {
                    val (top, bottom) = chooseExactlySplit(2, gather(CardSource.BattlefieldMatching(creatures)))
                    toLibraryTop(top, order = CardOrder.OwnerChooses)
                    toLibraryBottom(bottom)
                })
                val (lord, first) = lordFirst()
                choose(lord, first)
                choose(lord, first)
            },
        )) rule("603.10a", "its power was, bonus included, when it and the creature that gave the bonus are $words together") {
            val scarred = creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggeringPower(), EffectTarget.Controller) }
            }
            you.controls(scarred)
            you.controls(creature(1, 1) { staticAbility { ability = ModifyStats(3, 3, Group(creatures).other()) } })
            you.controls(scarred)
            event()
            resolve()
            you.creatures shouldBe emptyList()
            you.counters(CounterType.ENERGY) shouldBe 10
        }
        rule("608.2h", "the total power of those sacrificed was, bonus included, when the creature that gave the bonus goes first") {
            you.controls(creature(2, 2))
            you.controls(creature(1, 1) { staticAbility { ability = ModifyStats(3, 3, Group(creatures).other()) } })
            you.does(Effects.Pipeline {
                val (lord, others) = gather(creatures.toughnessAtMost(1)) to gather(creatures.toughnessAtLeast(2))
                sacrifice(lord)
                sacrifice(others)
                run(Effects.GainLife(DynamicAmounts.totalPowerSacrificedThisWay()))
            })
            you.creatures shouldBe emptyList()
            you.life shouldBe 26
        }
        rule("603.10a", "a creature sacrificed with the Aura that gave you control of it is one you sacrificed") {
            val stolen = opponent.controls(creature(2, 2))
            you.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, stolen)
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.sacrifices(creatures); effect = gainLife() } })
            you.does(Effects.Pipeline {
                val (auras, others) = gather(Filter.Enchantment.withSubtype("Aura")) to gather(creatures)
                sacrifice(auras)
                sacrifice(others)
            })
            stolen.inGraveyard shouldBe true
            (you.life to opponent.life) shouldBe (21 to 20)
        }
        rule("608.2c", "its power was, without the bonus of a creature an earlier instruction destroyed") {
            val lord = you.controls(creature(1, 1) { staticAbility { ability = ModifyStats(3, 3, Group(creatures).other()) } })
            val scarred = you.controls(creature(2, 2) {
                triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.AddDynamicCounters(CounterType.ENERGY, DynamicAmounts.triggeringPower(), EffectTarget.Controller) }
            })
            you.resolves(instant {
                val first = target(TargetFilter.Creature)
                val second = target(TargetFilter.Creature)
                effect = Effects.Sentences(Effects.Destroy(first), Effects.Destroy(second))
            }, lord, scarred)
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        amounts("its mana value was", Triggers.a().dies(), DynamicAmounts.triggeringManaValue(), 4) {
            you.does(you.controls(creature(1, 1, cost = "{4}"))) { Effects.Destroy(it) }
        }
        amounts("mana was spent on the spell", Triggers.you.casts(creatures), DynamicAmounts.manaSpentOnTriggeringSpell(), 3) { you.resolves(creature(1, 1, cost = "{3}")) }
        amounts("X was", Triggers.you.casts(creatures), DynamicAmounts.xValueOfTriggeringSpell(), 4) { you.resolves(creature(1, 1, cost = "{X}"), x = 4) }
        amounts("cards were scried", Triggers.you.scries(), DynamicAmounts.triggerScryCount(), 2) {
            you.does(Patterns.Library.scry(2))
            choose()
            (decision as? ReorderLibraryDecision)?.let { choose(*it.cards.map(::obj).toTypedArray()) }
        }
        amounts("excess damage was dealt", Triggers.a().dealsDamage(requireExcess = true), DynamicAmounts.triggerExcessDamageAmount(), 3) {
            you.resolves(damageSpell(5), opponent.controls(bear))
        }
        amounts("the attackers' power was", Triggers.you.attacks(), DynamicAmounts.triggeringAttackersTotalPower(), 5) {
            you.controls(creature(7, 7))
            attack(you.controls(bear), you.controls(creature(3, 3)))
        }
        amounts("greatest power among just those attackers, including one that left combat",
            Triggers.you.attacks(with = Filter.ArtifactCreature), DynamicAmounts.triggeringAttackersGreatestPower(), 5) {
            val largest = you.controls(creature(5, 5, type = "Artifact Creature — Golem"))
            val other = you.controls(creature(3, 3, type = "Artifact Creature — Golem"))
            attack(largest, other, you.controls(creature(7, 7)))
            you.does(largest) { Effects.Destroy(it) }
        }
        val threeTargets = instant {
            target(TargetFilter.Creature); target(Targets.Player); target(TargetFilter(anything, zone = Zone.GRAVEYARD))
            effect = Effects.Nothing
        }
        for ((words, amount, expected) in listOf(
            Triple("targets the spell had", DynamicAmounts.triggeringSpellTargetCount(), 3),
            Triple("permanents and players the spell targeted", DynamicAmounts.triggeringSpellPermanentOrPlayerTargetCount(), 2),
        )) amounts(words, Triggers.you.casts(), amount, expected) {
            you.casts(threeTargets, opponent.controls(bear), opponent, you.hasInGraveyard(bear))
        }
    }
})
