package com.wingedsheep.engine.event

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Whenever a [filter] attacks and isn't blocked" — `BecomesUnblockedEvent` under an ANY / OTHER
 * binding (CR 509.3g: an attacking creature with no creatures declared as blockers for it is
 * unblocked). One trigger per matching unblocked attacker (CR 603.2c), that attacker being the
 * triggering entity; the filter decides whose creatures count. Stinkdrinker Bandit is the printed
 * card (its scenario test); synthetic cards keep the primitive off any one card.
 */
class FilteredAttacksAndIsntBlockedTriggerTest : FunSpec({

    val rogueBoss: CardDefinition = card("Test Rogue Boss") {
        manaCost = "{3}{B}"
        typeLine = "Creature — Goblin Rogue"
        power = 2
        toughness = 1
        oracleText = "Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1 until end of turn."
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Rogue").youControl()).attacksAndIsntBlocked()
            effect = Effects.ModifyStats(2, 1, EffectTarget.TriggeringEntity)
        }
    }

    val otherWatcher: CardDefinition = card("Test Other Watcher") {
        manaCost = "{2}{W}"
        typeLine = "Creature — Human Soldier"
        power = 1
        toughness = 1
        oracleText = "Whenever another creature attacks and isn't blocked, it gets +1/+0 until end of turn."
        triggeredAbility {
            trigger = Triggers.another().attacksAndIsntBlocked()
            effect = Effects.ModifyStats(1, 0, EffectTarget.TriggeringEntity)
        }
    }

    val rogue: CardDefinition = card("Test Rogue") {
        manaCost = "{1}{B}"
        typeLine = "Creature — Elf Rogue"
        power = 2
        toughness = 2
    }

    val emblemText = "Whenever a Rogue you control attacks and isn't blocked, it gets +2/+1 until end of turn."
    val rogueEmblem: CardDefinition = card("Test Rogue Emblem") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        oracleText = "You get an emblem with \"$emblemText\""
        spell {
            effect = Effects.CreateGlobalTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.withSubtype("Rogue").youControl()).attacksAndIsntBlocked()
                    effect = Effects.ModifyStats(2, 1, EffectTarget.TriggeringEntity)
                    description = emblemText
                },
                descriptionOverride = emblemText,
                emblem = true
            )
        }
    }

    val cards = TestCards.all + rogueBoss + otherWatcher + rogue + rogueEmblem

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(cards)
        initMirrorMatch(Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.creature(owner: com.wingedsheep.sdk.model.EntityId, name: String) =
        putCreatureOnBattlefield(owner, name).also { removeSummoningSickness(it) }

    fun GameTestDriver.resolveAll() {
        var passes = 0
        while (stackSize > 0 && passes++ < 20) bothPass()
    }

    fun GameTestDriver.power(id: com.wingedsheep.sdk.model.EntityId) = state.projectedState.getPower(id)

    test("each unblocked attacker matching the filter triggers once and is the one pumped") {
        val d = newGame()
        val boss = d.creature(d.player1, "Test Rogue Boss")
        val rogueA = d.creature(d.player1, "Test Rogue")
        val bears = d.creature(d.player1, "Grizzly Bears")
        val blocker = d.creature(d.player2, "Centaur Courser")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(boss, rogueA, bears), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(blocker to listOf(rogueA))).error shouldBe null
        d.stackSize shouldBe 1 // only the unblocked Rogue (the Boss itself); the blocked one and the Bears don't count
        d.resolveAll()

        d.power(boss) shouldBe 4
        d.power(rogueA) shouldBe 2
        d.power(bears) shouldBe 2
    }

    test("the filter's controller axis holds: an opponent's unblocked Rogue doesn't trigger it") {
        val d = newGame()
        d.creature(d.player1, "Test Rogue Boss")
        val theirRogue = d.creature(d.player2, "Test Rogue")

        d.passPriorityUntil(Step.END)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS) // player 2's turn
        d.declareAttackers(d.player2, listOf(theirRogue), d.player1).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player1).error shouldBe null
        d.stackSize shouldBe 0
        d.power(theirRogue) shouldBe 2
    }

    test("OTHER binding fires for every other unblocked attacker, never for the source itself") {
        val d = newGame()
        val watcher = d.creature(d.player1, "Test Other Watcher")
        val bears = d.creature(d.player1, "Grizzly Bears")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(watcher, bears), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player2).error shouldBe null
        d.stackSize shouldBe 1
        d.resolveAll()

        d.power(bears) shouldBe 3
        d.power(watcher) shouldBe 1
    }

    test("an emblem's filtered trigger fans out per unblocked attacker like the battlefield scan") {
        val d = newGame()
        val rogueA = d.creature(d.player1, "Test Rogue")
        val rogueB = d.creature(d.player1, "Test Rogue")
        val bears = d.creature(d.player1, "Grizzly Bears")
        d.giveMana(d.player1, Color.BLACK, 1)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Test Rogue Emblem")).error shouldBe null
        d.resolveAll()
        d.state.globalGrantedTriggeredAbilities.size shouldBe 1

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(rogueA, rogueB, bears), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player2).error shouldBe null
        d.stackSize shouldBe 2
        d.resolveAll()

        d.power(rogueA) shouldBe 4
        d.power(rogueB) shouldBe 4
        d.power(bears) shouldBe 2
    }

    test("multiplayer: an attacker is judged only by the declaration of the side it attacks") {
        val d = GameTestDriver().apply { registerCards(cards) }
        val (p1, p2, p3) = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val boss = d.creature(p1, "Test Rogue Boss")
        val rogueAtP3 = d.creature(p1, "Test Rogue")
        val blocker = d.creature(p3, "Centaur Courser")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(p1, mapOf(boss to p2, rogueAtP3 to p3)).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        // Each defending side declares in turn; the Rogue attacking player 3 is blocked there.
        d.declareNoBlockers(p2).error shouldBe null
        d.declareBlockers(p3, mapOf(blocker to listOf(rogueAtP3))).error shouldBe null
        d.resolveAll()

        d.power(boss) shouldBe 4
        d.power(rogueAtP3) shouldBe 2
    }
})
