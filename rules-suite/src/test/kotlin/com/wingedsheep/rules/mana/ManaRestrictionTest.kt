package com.wingedsheep.rules.mana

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
import io.kotest.matchers.ints.shouldBeLessThan
import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.effects.ManaRestriction as Only

/** Mana that may be spent only on some things. */
class ManaRestrictionTest : RulesTest({

    val idle = Effects.Composite(emptyList())

    /** Something one mana pays for. [need] sets it up; what it returns spends the mana. */
    class Use(val words: String, val need: Game.() -> (EntityId) -> GameAction) {
        override fun toString() = words
    }

    fun casting(words: String, card: CardDefinition, from: Seat.(CardDefinition) -> Obj = Seat::holds, with: CastSpell.() -> CastSpell = { this }) =
        Use(words) { you.from(card).let { obj -> { player -> CastSpell(player, obj.id, paymentStrategy = PaymentStrategy.FromPool).with() } } }

    fun activating(words: String, card: CardDefinition, from: Seat.(CardDefinition) -> Obj = { controls(it) }) =
        Use(words) { you.from(card).let { obj -> { player -> ActivateAbility(player, obj.id, card.activatedAbilities.first().id, paymentStrategy = PaymentStrategy.FromPool) } } }

    fun ability(cost: String = "{1}"): CardBuilder.() -> Unit = { activatedAbility { this.cost = Costs.Mana(cost); effect = gainLife() } }

    val creature = casting("a creature spell", creature(1, 1, cost = "{1}"))
    val redElf = casting("a red Elf spell", creature(1, 1, cost = "{R}", type = "Creature — Elf"))
    val legend = casting("a legendary spell", creature(1, 1, cost = "{1}", type = "Legendary Creature — Bear"))
    val flyer = casting("a spell with flying", creature(1, 1, Keyword.FLYING, cost = "{1}"))
    val instant = casting("an instant spell", spell(idle, "{1}"))
    val artifact = casting("an artifact spell", artifact("{1}"))
    val xSpell = casting("a spell with {X}", spell(idle, "{X}{R}"), with = { copy(xValue = 0) })
    val xCreature = casting("a creature spell with {X}", creature(1, 1, cost = "{X}{R}"), with = { copy(xValue = 0) })
    val kicked = casting("a kicked spell", instant("{0}", text = { keywordAbility(KeywordAbility.kicker("{1}")) }) { effect = idle },
        with = paying(ChoiceSlot.KICKED))
    val flashback = casting("a spell from your graveyard", instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{1}")) }) { effect = idle },
        from = Seat::hasInGraveyard, with = via(AlternativeCostType.FLASHBACK))
    val disturbed = casting("a disturb cost", CardDefinition.doubleFacedCreature(
        creature(1, 1, cost = "{5}") { disturb("{1}") }, creature(3, 2, cost = "", type = "Creature — Spirit"),
    ), from = Seat::hasInGraveyard, with = via(AlternativeCostType.DISTURB))
    val fromExile = Use("a spell from exile") {
        val card = you.holds(instant("{5}", text = { keywordAbility(KeywordAbility.foretell("{1}")) }) { effect = idle })
        you.takes("{2}") { ForetellCard(it, card.id, PaymentStrategy.FromPool) }
        advanceTo(Step.PRECOMBAT_MAIN, opponent);
        { player -> CastSpell(player, card.id, paymentStrategy = PaymentStrategy.FromPool) }
    }
    val levelling = Use("gaining a level") {
        val school = you.resolves(permanent("Enchantment — Class") { classLevel(2, "{1}") {} });
        { player -> driver.legalActions(player).map { it.action }.filterIsInstance<ActivateAbility>().first { it.sourceId == school.id }
            .copy(paymentStrategy = PaymentStrategy.FromPool) }
    }
    val creatureAbility = activating("a creature's ability", creature(1, 1, text = ability()))
    val artifactAbility = activating("an artifact's ability", artifact(text = ability()))
    val redAbility = activating("a red Elf's ability", creature(1, 1, cost = "{R}", type = "Creature — Elf", text = ability()))
    val buriedAbility = activating("a creature card's ability in the graveyard",
        creature(1, 1) { activatedAbility { cost = Costs.Mana("{1}"); activateFromZone = Zone.GRAVEYARD; effect = gainLife() } }, from = Seat::hasInGraveyard)
    val stolenFlashback = Use("a spell from another player's graveyard") {
        you.controls(static(MayCastFromGraveyard(Filter.Any, fromAnyGraveyard = true)))
        opponent.hasInGraveyard(spell(idle, "{1}")).let { card -> { player -> CastSpell(player, card.id, paymentStrategy = PaymentStrategy.FromPool) } }
    }
    val foretelling = Use("foretelling") {
        you.addMana("{1}")
        you.holds(instant("{5}", text = { keywordAbility(KeywordAbility.foretell("{1}")) }) { effect = idle }).let { card ->
            { player -> ForetellCard(player, card.id, PaymentStrategy.FromPool) }
        }
    }
    val unmorphing = Use("turning face up") {
        val spy = you.casts(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") { copy(castFaceDown = true) }
        resolve();
        { player -> TurnFaceUp(player, spy.id, PaymentStrategy.FromPool) }
    }
    val faceDown = Use("a face-down spell") {
        you.addMana("{2}")
        you.holds(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }).let { card ->
            { player -> CastSpell(player, card.id, paymentStrategy = PaymentStrategy.FromPool, castFaceDown = true) }
        }
    }
    val unlocking = Use("unlocking a door") {
        val room = you.casts(card("Hall // Attic") {
            layout = CardLayout.SPLIT
            face("Hall") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
            face("Attic") { manaCost = "{1}"; typeLine = "Enchantment — Room" }
        }, paying = "{1}") { copy(faceIndex = 0) }
        resolve();
        { player -> UnlockRoomDoor(player, room.id, RoomFaceId("Attic"), PaymentStrategy.FromPool) }
    }
    val equipping = Use("equipping") {
        val bear = you.controls(creature(1, 1))
        val sword = you.controls(equipment("{1}"));
        { player -> ActivateAbility(player, sword.id, sword.printed.activatedAbilities.first().id, listOf(chosenTarget(bear)), paymentStrategy = PaymentStrategy.FromPool) }
    }

    val everything = listOf(creature, redElf, legend, flyer, instant, artifact, xSpell, xCreature, kicked, flashback, disturbed,
        fromExile, stolenFlashback, creatureAbility, artifactAbility, redAbility, buriedAbility, levelling, foretelling, unmorphing, faceDown, unlocking, equipping)

    fun Section.only(restriction: Only, vararg pays: Use) = fact(restriction.description.ifEmpty { "Any mana" }) {
        fun Game.accepts(use: Use): Boolean {
            val action = use.need(this)
            you.resolves(spell(Effects.AddMana(Color.RED, 1, restriction)))
            val before = you.floatingMana
            return try {
                you.takes(action = action)
                you.floatingMana shouldBeLessThan before
                true
            } catch (refused: IllegalMove) {
                false
            }
        }
        // Each use gets a game of its own, so mana left by a refusal can't pay for the next.
        everything.filter { use -> Game().accepts(use) } shouldBe everything.filter { it in pays }
    }

    val spells = arrayOf(creature, redElf, legend, flyer, instant, artifact, xSpell, xCreature, kicked, flashback, disturbed, fromExile, stolenFlashback, faceDown)
    val abilities = arrayOf(creatureAbility, artifactAbility, redAbility, buriedAbility, levelling, equipping)

    section("Spells") {
        only(Only.AnySpend, *everything.toTypedArray())
        only(Only.SpellsOnly, *spells)
        only(Only.CreatureSpellsOnly, creature, redElf, legend, flyer, xCreature, disturbed, faceDown)
        only(Only.InstantOrSorceryOnly, instant, xSpell, kicked, flashback, fromExile, stolenFlashback)
        only(Only.KickedSpellsOnly, kicked)
        only(Only.LegendarySpellsOnly(), legend)
        only(Only.LegendarySpellsOnly(creatureOnly = true), legend)
        only(Only.SpellsWithKeywordOnly(Keyword.FLYING), flyer)
        only(Only.SpellsWithManaValueAtLeast(5), flashback, disturbed, fromExile)
        only(Only.SpellsWithManaValueAtLeast(5, orXInCost = true, creatureOnly = true), xCreature, disturbed)
        only(Only.SubtypeSpellsOnly(setOf("Elf")), redElf)
        only(Only.ColoredSpellsOnly(), redElf, xSpell, xCreature)
        only(Only.ColoredSpellsOnly(withoutXInCost = true), redElf)
        only(Only.SpellsWithExactColorCount(1), redElf, xSpell, xCreature)
        only(Only.FaceDownSpellsOnly, faceDown)
        fact("a spell with no abilities, read off its rules text") {
            fun pays(card: CardDefinition) = Game().run {
                val spell = you.holds(card)
                you.does(Effects.AddMana(Color.RED, 1, Only.SpellsWithoutAbilitiesOnly))
                you.canCast(spell)
            }
            pays(creature(1, 1, cost = "{1}")) shouldBe true
            pays(creature(1, 1, Keyword.FLYING, cost = "{1}")) shouldBe false
            pays(creature(1, 1, cost = "{1}").copy(oracleText = "When this creature dies, draw a card.")) shouldBe false
        }
        only(Only.SpellsNotOwnedByCaster, stolenFlashback)
        only(Only.CastFromGraveyardOnly(), flashback, disturbed)
        only(Only.CastFromGraveyardOnly(anyGraveyard = true), flashback, disturbed, stolenFlashback)
        only(Only.CastFromNonHandOnly, flashback, disturbed, fromExile, stolenFlashback)
        only(Only.CastFromExileOnly, fromExile)
        only(Only.DisturbCostOnly, disturbed)
    }

    section("Abilities and special actions") {
        only(Only.AbilityActivationOnly, *abilities)
        only(Only.EquipAbilityActivationOnly, equipping)
        only(Only.ForetellOnly, foretelling)
        only(Only.UnlockDoorOnly, unlocking)
        only(Only.TurnPermanentsFaceUpOnly(), unmorphing)
        only(Only.TurnPermanentsFaceUpOnly(procedures = setOf(FaceDownMode.MORPH)), unmorphing)
        only(Only.ClassLevelUpOnly, levelling)
        only(Only.CumulativeUpkeepOnly)
        rule("702.193a", "a power-up ability, and no other") {
            fun powering(up: Boolean) = you.controls(creature(1, 1) { activatedAbility { cost = Costs.Mana("{1}"); isPowerUp = up; effect = gainLife() } })
            for (up in listOf(false, true)) {
                val source = powering(up)
                you.does(Effects.AddMana(Color.RED, 1, Only.PowerUpOnly))
                val act = { you.takes { ActivateAbility(it, source.id, source.printed.activatedAbilities.first().id, paymentStrategy = PaymentStrategy.FromPool) } }
                if (up) act() else illegal { act() }
            }
            resolve()
            you.life shouldBe 21
        }
    }

    section("Spells and abilities of a kind") {
        val creatureSpells = arrayOf(creature, redElf, legend, flyer, xCreature, disturbed, faceDown)
        val creatureAbilities = arrayOf(creatureAbility, redAbility, buriedAbility)
        only(Only.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, allowAbilities = true), *creatureSpells, *creatureAbilities)
        only(Only.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, allowAbilities = false), *creatureSpells)
        only(Only.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, allowSpells = false, allowAbilities = true), *creatureAbilities)
        only(Only.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, allowAbilities = true, permanentSourcesOnly = true), *creatureSpells, creatureAbility, redAbility)
        only(Only.CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, allowAbilities = false, negated = true), *(spells.toSet() - creatureSpells).toTypedArray())
        val colorlessSpells = arrayOf(creature, legend, flyer, instant, artifact, kicked, flashback, disturbed, fromExile, stolenFlashback, faceDown)
        only(Only.ColorlessSpellsOrAbilitiesOnly(allowAbilities = true), *colorlessSpells, *(abilities.toSet() - redAbility).toTypedArray())
        only(Only.ColorlessSpellsOrAbilitiesOnly(allowAbilities = false), *colorlessSpells)
        only(Only.ColorlessSpellsOrAbilitiesOnly(allowAbilities = true, permanentSourcesOnly = true), *colorlessSpells, *(abilities.toSet() - redAbility - buriedAbility).toTypedArray())
        only(Only.SubtypeSpellsOrAbilitiesOnly("Elf"), redElf, redAbility)
        only(Only.SubtypeSpellsOrAbilitiesOnly("Elf", creatureOnly = true), redElf)
        only(Only.CostsContainingSymbolOnly(ManaSymbol.X), xSpell, xCreature)
        only(Only.AnyOf(listOf(Only.LegendarySpellsOnly(), Only.UnlockDoorOnly)), legend, unlocking)
        only(Only.AllOf(listOf(Only.CreatureSpellsOnly, Only.ColoredSpellsOnly())), redElf, xCreature)
        fact("the kind chosen for its source") {
            fun Game.rock(choice: ChoiceType, restriction: Only) = you.casts(artifact {
                replacementEffect(EntersWithChoice(choice))
                activatedAbility { cost = Costs.Free; manaAbility = true; effect = Effects.AddMana(Color.RED, 1, restriction) }
            }).also { resolveTop() }
            fun Game.pays(rock: Obj, card: CardDefinition, allowed: Boolean) {
                you.activates(rock)
                val spell = you.holds(card)
                val cast = { you.takes { CastSpell(it, spell.id, paymentStrategy = PaymentStrategy.FromPool) } }
                if (allowed) { cast(); resolve() } else illegal { cast() }
            }
            val elves = rock(ChoiceType.CREATURE_TYPE, Only.OfChosenType(creatureOnly = true))
            chooseOption("Elf")
            pays(elves, creature(1, 1, cost = "{1}", type = "Creature — Elf"), allowed = true)
            pays(elves, creature(1, 1, cost = "{1}", type = "Creature — Orc"), allowed = false)
            advanceToNextTurn()
            advanceToNextTurn()
            val tribal = rock(ChoiceType.CREATURE_TYPE, Only.OfChosenType(creatureOnly = false))
            chooseOption("Elf")
            pays(tribal, permanent("Kindred Artifact — Elf", "{1}"), allowed = true)
            pays(elves, permanent("Kindred Artifact — Elf", "{1}"), allowed = false)
            advanceToNextTurn()
            advanceToNextTurn()
            val reds = rock(ChoiceType.COLOR, Only.SpellsOfChosenColor(exactColorCount = 1))
            chooseColor(Color.RED)
            pays(reds, creature(1, 1, cost = "{R}"), allowed = true)
            pays(reds, artifact("{1}"), allowed = false)
        }
    }

    section("Mana that can't be spent on something") {
        only(Only.CannotCastSpellsFromHand, *(everything - setOf(creature, redElf, legend, flyer, instant, artifact, xSpell, xCreature, kicked, faceDown)).toTypedArray())
        only(Only.CannotCastSpellsOtherThan(emptySet()), *abilities, foretelling, unmorphing, unlocking)
        only(Only.CannotCastSpellsOtherThan(setOf(CardType.ARTIFACT)), artifact, *abilities, foretelling, unmorphing, unlocking)
        only(Only.CannotPayGenericCosts, redElf, xSpell, xCreature)
    }
})
