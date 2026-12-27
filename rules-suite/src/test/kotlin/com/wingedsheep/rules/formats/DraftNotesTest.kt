package com.wingedsheep.rules.formats

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.state.components.player.DraftNotesComponent
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import io.kotest.matchers.shouldBe

/** The game reads each seat's completed draft, even when the source changes or is copied. */
class DraftNotesTest : RulesTest({
    fun Seat.noted(notes: DraftNotes) = game.driver.addComponent(id, DraftNotesComponent(notes))

    rule("905.2", "draft instructions alone do not trigger when a card enters during the game") {
        for (kind in DraftAbility.entries) {
            val card = artifact { draftAbility = kind }
            you.casts(card)
            resolveTop()
            stackSize shouldBe 0
            decision shouldBe null
        }
    }

    rule("905.2b", "the same amount reads the controller's record across copies and defaults to zero") {
        val kind = DraftAbility.LURKING_AUTOMATON
        you.noted(DraftNotes(numbers = mapOf(kind to 4)))
        val entrant = creature(1, 1) {
            replacementEffect(EntersWithDynamicCounters(count = DynamicAmount.DraftCount(kind)))
        }
        repeat(2) { you.resolves(entrant).counters() shouldBe 4 }
        opponent.does(Effects.GainLife(DynamicAmount.DraftCount(kind)))
        opponent.life shouldBe 20
    }

    rule("728.2", "what was noted is still known after the game restarts, but nothing is set aside for it any more") {
        val notes = DraftNotes(numbers = mapOf(DraftAbility.LURKING_AUTOMATON to 4))
        val aside = you.hasInExile(creature(1, 1))
        driver.addComponent(you.id, DraftNotesComponent(notes, exiled = mapOf(DraftAbility.CALLER_OF_THE_UNTAMED to listOf(aside.id))))
        you.does(Effects.RestartGame())
        val kept = state.getEntity(you.id)?.get<DraftNotesComponent>()
        kept?.notes shouldBe notes
        kept?.exiled?.size shouldBe 0
    }

    rule("905.2c", "cards set aside for one draft ability count only for that ability") {
        val kind = DraftAbility.COGWORK_GRINDER
        you.noted(DraftNotes(removed = mapOf(
            kind to listOf("First", "Second"), DraftAbility.ANIMUS_OF_PREDATION to listOf("Third")
        )))
        you.does(Effects.GainLife(DynamicAmount.DraftCount(kind)))
        you.life shouldBe 22
    }

    rule("905.2c", "only keywords present on removed creatures are granted, hexproof with its quality") {
        fun beast() = creature(1, 1) {
            staticAbility { ability = GainKeywordsOfCards(listOf(Keyword.FLYING, Keyword.MENACE),
                families = setOf(KeywordFamily.HEXPROOF), cards = KeywordCardPool.CREATURE_CARDS_REMOVED_FROM_DRAFT) }
        }
        val kind = DraftAbility.ANIMUS_OF_PREDATION
        you.noted(DraftNotes(
            creatureKeywords = mapOf(kind to setOf(Keyword.FLYING, Keyword.REACH)),
            creatureHexproofFrom = mapOf(kind to setOf(ProtectionScope.Color(Color.WHITE))),
        ))
        val bearer = you.controls(beast())
        (bearer has Keyword.FLYING) shouldBe true
        (bearer has Keyword.MENACE) shouldBe false
        (bearer has Keyword.REACH) shouldBe false
        (bearer has Keyword.HEXPROOF) shouldBe false
        fun bolt(cost: String) = damageSpell(1, cost)
        illegal { opponent.casts(bolt("{W}"), bearer) }
        opponent.casts(bolt("{B}"), bearer)
        // Notes are the controller's: another player's copy has none of these.
        (opponent.controls(beast()) has Keyword.FLYING) shouldBe false
    }

    rule("905.2b", "a correct guess is remembered independently of the source") {
        you.noted(DraftNotes(numbers = mapOf(DraftAbility.SPIRE_PHANTASM to 1)))
        you.does(Effects.GainLife(DynamicAmount.DraftCount(DraftAbility.SPIRE_PHANTASM)))
        you.life shouldBe 21
    }

    rule("905.2b", "any recorded color qualifies a multicolored target") {
        val kind = DraftAbility.REGICIDE
        you.noted(DraftNotes(colors = mapOf(kind to setOf(Color.RED, Color.BLUE))))
        val tap = targeting(TargetFilter.Creature.inDraftRecord(kind, DraftField.COLOR)) { Effects.Tap(it) }
        val green = opponent.controls(creature(1, 1, cost = "{G}"))
        val both = opponent.controls(creature(1, 1, cost = "{U}{G}"))
        illegal { you.casts(tap, green) }
        you.resolves(tap, both)
        both.isTapped shouldBe true
    }

    rule("905.2b", "the mana choices are exactly the colors recorded for this ability") {
        val kind = DraftAbility.PALIANO_THE_HIGH_CITY
        val choices = setOf(Color.RED, Color.GREEN)
        you.noted(DraftNotes(colors = mapOf(kind to choices)))
        you.does(Effects.AddManaOfChoice(ManaColorSet.Drafted(kind)))
        pending<ChooseColorDecision>().availableColors shouldBe choices
        chooseColor(Color.GREEN)
        you.pool.green shouldBe 1
    }

    rule("905.2c", "a noted name can turn on a benefit to both the source and matching creatures") {
        val kind = DraftAbility.NOBLE_BANNERET
        val ally = creature(1, 1)
        you.noted(DraftNotes(names = mapOf(kind to setOf(ally.name))))
        val named = GameObjectFilter.Creature.youControl().inDraftRecord(kind, DraftField.NAME)
        val bearer = you.controls(creature(1, 1) {
            staticAbility {
                condition = Conditions.YouControl(named)
                ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.sourceItself() or named))
            }
        })
        val theirs = opponent.controls(ally)
        bearer.power shouldBe 1
        val yours = you.controls(ally)
        listOf(bearer.power, yours.power, theirs.power) shouldBe listOf(2, 2, 1)
    }

    rule("905.2c", "a creature matching several noted types still receives one bonus") {
        you.noted(DraftNotes(creatureTypes = mapOf(DraftAbility.PALIANO_VANGUARD to setOf("Bear", "Warrior"))))
        val typed = GameObjectFilter.Creature.inDraftRecord(DraftAbility.PALIANO_VANGUARD, DraftField.SUBTYPE)
        you.controls(static(ModifyStats(1, 1, GroupFilter(typed))))
        you.controls(creature(1, 1, type = "Creature — Bear Warrior")).power shouldBe 2
        you.controls(creature(1, 1, type = "Creature — Human")).power shouldBe 1
    }

    rule("508.1d", "a noted opponent must be attacked in preference to another defender", players = 3) {
        driver.addComponent(you.id, DraftNotesComponent(trackers = setOf(thirdPlayer.id)))
        val attacker = you.controls(creature(1, 1) {
            staticAbility { ability = MustAttack() }
            staticAbility { ability = MustAttack(defender = MustAttackDefender.NotedPlayer) }
        })
        illegal { attack() }
        illegal { attack(attacker, defender = opponent) }
        attack(attacker, defender = thirdPlayer)
    }

    rule("107.3c", "announce the exiled card defining X before payment and copy that card on resolution") {
        val kind = DraftAbility.CALLER_OF_THE_UNTAMED
        val first = you.hasInExile(creature(1, 1, cost = "{1}"))
        val second = you.hasInExile(creature(2, 2, cost = "{2}"))
        val unrelated = you.hasInExile(creature(3, 3, cost = "{1}"))
        driver.addComponent(you.id, DraftNotesComponent(exiled = mapOf(kind to listOf(first.id, second.id))))
        val maker = you.controls(artifact {
            activatedAbility {
                cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
                val chosen = xFromExiledCard(GameObjectFilter.Creature.inDraftRecord(kind, DraftField.EXILED))
                effect = Effects.CreateTokenCopyOfTarget(target = chosen)
            }
        })
        you.addMana("{2}")
        illegal { you.activates(maker) { copy(xCardId = unrelated.id) } }
        you.activates(maker)
        pending<ChooseOptionDecision>().options.size shouldBe 2
        maker.isTapped shouldBe false
        you.floatingMana shouldBe 2
        chooseOption("X = 2")
        you.floatingMana shouldBe 0
        maker.isTapped shouldBe true
        resolve()
        you.creatures.single().stats shouldBe (2 to 2)
        second.zone shouldBe Zone.EXILE
    }
})
