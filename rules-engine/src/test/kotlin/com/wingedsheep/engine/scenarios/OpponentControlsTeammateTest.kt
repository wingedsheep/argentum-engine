package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.NoncombatDamageBonus
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * "An opponent controls / owns" in a team game: a player's opponents are the players not on their
 * team (CR 102.3), so nothing a teammate controls, owns or casts counts. "You don't control" is the
 * wider wording, and takes a teammate's permanents in.
 */
class OpponentControlsTeammateTest : FunSpec({

    fun free(name: String, type: String, effect: Effect) = card(name) {
        manaCost = "{0}"
        typeLine = type
        spell { this.effect = effect }
    }
    fun enchantment(name: String, ability: com.wingedsheep.sdk.scripting.StaticAbility) = card(name) {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility { this.ability = ability }
    }

    val poke = card("Poke Any Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(0, 1, creature)
        }
    }
    val ping = card("Ping Any Target") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val any = target(AnyTarget())
            effect = Effects.DealDamage(1, any)
        }
    }
    val kill = card("Kill Any Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Destroy(creature)
        }
    }
    val take = card("Take Any Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.GainControl(creature)
        }
    }
    val exile = card("Exile Any Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Exile(creature)
        }
    }
    val sensitive = card("Sensitive Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        triggeredAbility {
            trigger = Triggers.self.becomesTarget(byOpponent = true, spellsOnly = true)
            effect = Effects.GainLife(1)
        }
    }
    val warded = card("Warded Bear") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.Ward(WardCost.Life(3)))
    }
    val mourner = card("Rival Mourner") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature.opponentControls()).dies()
            effect = Effects.GainLife(1)
        }
    }
    val lawman = card("Crime Counter") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.you.commitsCrime()
            effect = Effects.GainLife(1)
        }
    }
    val hunter = card("Rival Hunter") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val creature = target(TargetFilter.Creature.opponentControls())
            effect = Effects.ModifyStats(-1, 0, creature)
        }
    }
    val robber = card("Rival Robber") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val grave = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
            effect = Effects.Exile(grave)
        }
    }
    val extra = listOf(
        take, poke, ping, kill, exile, sensitive, warded, mourner, lawman, hunter, robber,
        enchantment("Rival Weakness", ModifyStats(-1, 0, GroupFilter(GameObjectFilter.Creature.opponentControls()))),
        enchantment("Others' Weakness", ModifyStats(-1, 0, GroupFilter(GameObjectFilter.Creature.youDontControl()))),
        enchantment(
            "Rival Tax",
            ModifySpellCost(SpellCostTarget.OpponentsCast(GameObjectFilter.Any), CostModification.IncreaseGeneric(2)),
        ),
        enchantment(
            "Rival Aim Tax",
            ModifySpellCost(
                SpellCostTarget.OpponentsCastTargeting(GroupFilter.AllPermanentsYouControl),
                CostModification.IncreaseGeneric(2),
            ),
        ),
        enchantment(
            "Rival Hand Tax",
            ModifySpellCost(
                SpellCostTarget.OpponentsCastFromZones(setOf(Zone.HAND)),
                CostModification.IncreaseGeneric(2),
            ),
        ),
        free("Bury Rival Graveyards", "Instant", Effects.ExileOpponentsGraveyards()),
        free("Weaken Others", "Instant", Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youDontControl()),
            Effects.ModifyStats(-1, 0, EffectTarget.IterationEntity),
        )),
        enchantment("Rival Silence", PlayersCantCastSpells(Player.EachOpponent)),
        enchantment("Rival Scorch", NoncombatDamageBonus(2)),
        free("Gain Per Suffering Rival", "Instant", Effects.GainLife(DynamicAmounts.opponentsWhoLostLifeThisTurn())),
        free("Gain Per Exiled Rival", "Instant", Effects.GainLife(DynamicAmounts.opponentCreaturesExiledThisTurn())),
        free("Counter Rivals", "Instant", Effects.CounterAllOpponentStackObjects()),
        free("Exile Rival Spells", "Instant", Effects.ExileSpellsOnStack(opponentsOnly = true)),
        free("Gain Five", "Instant", Effects.GainLife(5)),
    )

    /** Players 0 and 2 against 1 and 3; player 0 is active in their main phase. */
    fun teamGame(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply { registerCards(TestCards.all + extra) }
        val players = d.initMultiplayer(
            List(4) { Deck.of("Forest" to 40) },
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 2), listOf(1, 3)),
            startingPlayer = 0,
        )
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to players
    }

    fun GameTestDriver.passTo(player: EntityId) {
        var guard = 0
        while (state.priorityPlayerId != player && guard++ < 4) passPriority(state.priorityPlayerId!!)
        state.priorityPlayerId shouldBe player
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (stackSize > 0 && state.pendingDecision == null && guard++ < 60) passPriority(state.priorityPlayerId!!)
    }

    fun GameTestDriver.cast(caster: EntityId, name: String, vararg targets: ChosenTarget) {
        castSpellWithTargets(caster, putCardInHand(caster, name), targets.toList()).error shouldBe null
    }

    fun GameTestDriver.castAndResolve(caster: EntityId, name: String, vararg targets: ChosenTarget) {
        cast(caster, name, *targets)
        resolveStack()
    }

    fun at(id: EntityId) = ChosenTarget.Permanent(id)

    test("areOpponents: not yourself, not a teammate, and an opponent who left still was one") {
        val (d, p) = teamGame()
        fun opponentsOf(i: Int) = p.indices.filter { d.state.areOpponents(p[it], p[i]) }
        opponentsOf(0) shouldBe listOf(1, 3)
        opponentsOf(1) shouldBe listOf(0, 2)
        d.addComponent(p[3], PlayerLostComponent(LossReason.LIFE_ZERO))
        opponentsOf(0) shouldBe listOf(1, 3)
        d.state.isOpponentOf(p[3], p[0]) shouldBe false

        val free = GameTestDriver().apply { registerCards(TestCards.all) }
        val seats = free.initMultiplayer(List(3) { Deck.of("Forest" to 40) }, startingPlayer = 0)
        seats.filter { free.state.areOpponents(it, seats[0]) } shouldBe seats.drop(1)
    }

    test("\"becomes the target of a spell an opponent controls\" ignores a teammate's spell") {
        val (d, p) = teamGame()
        val bear = d.putCreatureOnBattlefield(p[2], "Sensitive Bear")
        d.castAndResolve(p[0], "Poke Any Creature", at(bear))
        d.getLifeTotal(p[2]) shouldBe 20
        d.passTo(p[1])
        d.castAndResolve(p[1], "Poke Any Creature", at(bear))
        d.getLifeTotal(p[2]) shouldBe 21
    }

    test("ward ignores a teammate's spell and taxes an opponent's") {
        val (d, p) = teamGame()
        val bear = d.putCreatureOnBattlefield(p[2], "Warded Bear")
        d.cast(p[0], "Poke Any Creature", at(bear))
        d.stackSize shouldBe 1
        d.resolveStack()
        d.state.projectedState.getToughness(bear) shouldBe 3
        d.passTo(p[1])
        d.cast(p[1], "Poke Any Creature", at(bear))
        d.stackSize shouldBe 2
    }

    test("\"a creature an opponent controls dies\" ignores a teammate's creature") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[0], "Rival Mourner")
        val ours = d.putCreatureOnBattlefield(p[2], "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(p[1], "Grizzly Bears")
        d.castAndResolve(p[0], "Kill Any Creature", at(ours))
        d.getLifeTotal(p[0]) shouldBe 20
        d.castAndResolve(p[0], "Kill Any Creature", at(theirs))
        d.getLifeTotal(p[0]) shouldBe 21
    }

    test("a static on creatures your opponents control skips a teammate's") {
        val (d, p) = teamGame()
        val bears = p.map { d.putCreatureOnBattlefield(it, "Grizzly Bears") }
        d.putPermanentOnBattlefield(p[0], "Rival Weakness")
        bears.map { d.state.projectedState.getPower(it) } shouldBe listOf(2, 1, 2, 1)
    }

    test("target filters for an opponent's creature or graveyard don't offer a teammate's") {
        val (d, p) = teamGame()
        val bears = p.map { d.putCreatureOnBattlefield(it, "Grizzly Bears") }
        val dead = p.map { d.putCardInGraveyard(it, "Grizzly Bears") }
        fun offers(name: String): List<EntityId> {
            d.castAndResolve(p[0], name)
            val decision = d.state.pendingDecision as ChooseTargetsDecision
            d.submitTargetSelection(p[0], listOf(decision.legalTargets.getValue(0).first())).error shouldBe null
            d.resolveStack()
            return decision.legalTargets.getValue(0)
        }
        offers("Rival Hunter") shouldContainExactlyInAnyOrder listOf(bears[1], bears[3])
        offers("Rival Robber") shouldContainExactlyInAnyOrder listOf(dead[1], dead[3])
    }

    test("\"you don't control\" is wider than \"an opponent controls\": a teammate's counts") {
        val (d, p) = teamGame()
        val bears = p.map { d.putCreatureOnBattlefield(it, "Grizzly Bears") }
        d.putPermanentOnBattlefield(p[0], "Others' Weakness")
        d.castAndResolve(p[0], "Weaken Others")
        bears.map { d.state.projectedState.getPower(it) } shouldBe listOf(2, 0, 0, 0)

        // The printed cards: one target, and one sweep.
        d.putCardInHand(p[0], "Rabid Bite")
        d.giveMana(p[0], Color.GREEN, 2)
        val bite = d.legalActions(p[0]).single { "Rabid Bite" in it.description }
        bite.targetRequirements.orEmpty()[1].validTargets shouldContainExactlyInAnyOrder bears.drop(1)
        d.giveMana(p[0], Color.RED, 3)
        d.castAndResolve(p[0], "Barrage of Boulders")
        bears.map { d.state.getEntity(it)?.get<DamageComponent>()?.amount ?: 0 } shouldBe listOf(0, 1, 1, 1)
    }

    test("\"you control but don't own\" takes in a creature taken from a teammate") {
        val (d, p) = teamGame()
        val bears = p.map { d.putCreatureOnBattlefield(it, "Grizzly Bears") }
        d.putPermanentOnBattlefield(p[0], "Laughing Jasper Flint")
        d.castAndResolve(p[0], "Take Any Creature", at(bears[1]))
        d.castAndResolve(p[0], "Take Any Creature", at(bears[2]))
        bears.map { d.state.projectedState.hasSubtype(it, "Mercenary") } shouldBe listOf(false, true, true, false)
    }

    for (tax in listOf("Rival Tax", "Rival Aim Tax", "Rival Hand Tax")) {
        test("$tax: a cost increase on your opponents' spells doesn't reach a teammate's") {
            val (d, p) = teamGame()
            val bear = d.putCreatureOnBattlefield(p[0], "Grizzly Bears")
            d.putPermanentOnBattlefield(p[0], tax)
            d.passTo(p[1])
            d.castSpellWithTargets(p[1], d.putCardInHand(p[1], "Poke Any Creature"), listOf(at(bear))).error.shouldNotBeNull()
            d.passTo(p[2])
            d.castAndResolve(p[2], "Poke Any Creature", at(bear))
            d.state.projectedState.getToughness(bear) shouldBe 3
        }
    }

    test("exiling each opponent's graveyard spares a teammate's") {
        val (d, p) = teamGame()
        p.forEach { d.putCardInGraveyard(it, "Grizzly Bears") }
        d.castAndResolve(p[0], "Bury Rival Graveyards")
        p.map { "Grizzly Bears" in d.getGraveyardCardNames(it) } shouldBe listOf(true, false, true, false)
    }

    test("targeting a teammate or their permanent is no crime (CR 700.13)") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[0], "Crime Counter")
        val bears = p.map { d.putCreatureOnBattlefield(it, "Grizzly Bears") }
        d.castAndResolve(p[0], "Poke Any Creature", at(bears[2]))
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[2]))
        d.getLifeTotal(p[0]) shouldBe 20
        d.castAndResolve(p[0], "Poke Any Creature", at(bears[1]))
        d.getLifeTotal(p[0]) shouldBe 21
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[3]))
        d.getLifeTotal(p[0]) shouldBe 22
    }

    test("\"your opponents can't cast spells\" leaves a teammate free to cast") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[0], "Rival Silence")
        fun canCast(player: EntityId): Boolean {
            d.putCardInHand(player, "Gain Five")
            d.passTo(player)
            return d.legalActions(player).any { "Gain Five" in it.description }
        }
        listOf(1, 2, 3).map { canCast(p[it]) } shouldBe listOf(false, true, false)
    }

    test("a noncombat damage bonus against opponents and their permanents skips a teammate") {
        val (d, p) = teamGame()
        d.putPermanentOnBattlefield(p[0], "Rival Scorch")
        val ours = d.putCreatureOnBattlefield(p[2], "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(p[1], "Grizzly Bears")
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[2]))
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[1]))
        d.castAndResolve(p[0], "Ping Any Target", at(ours))
        d.castAndResolve(p[0], "Ping Any Target", at(theirs))
        p.map { d.getLifeTotal(it) } shouldBe listOf(20, 17, 19, 20)
        (ours in d.state.getBattlefield()) shouldBe true
        (theirs in d.state.getBattlefield()) shouldBe false
    }

    test("turn counts of opponents who lost life and opponents' exiled creatures skip a teammate") {
        val (d, p) = teamGame()
        val ours = d.putCreatureOnBattlefield(p[2], "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(p[1], "Grizzly Bears")
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[2]))
        d.castAndResolve(p[0], "Exile Any Creature", at(ours))
        d.castAndResolve(p[0], "Gain Per Suffering Rival")
        d.castAndResolve(p[0], "Gain Per Exiled Rival")
        d.getLifeTotal(p[0]) shouldBe 20
        d.castAndResolve(p[0], "Ping Any Target", ChosenTarget.Player(p[1]))
        d.castAndResolve(p[0], "Exile Any Creature", at(theirs))
        d.castAndResolve(p[0], "Gain Per Suffering Rival")
        d.castAndResolve(p[0], "Gain Per Exiled Rival")
        d.getLifeTotal(p[0]) shouldBe 22
    }

    for (name in listOf("Counter Rivals", "Exile Rival Spells")) {
        test("$name: a teammate's spell on the stack is left alone, an opponent's is not") {
            val (d, p) = teamGame()
            d.cast(p[0], "Gain Five")
            d.passTo(p[1])
            d.cast(p[1], "Gain Five")
            d.passTo(p[2])
            d.cast(p[2], name)
            d.resolveStack()
            p.map { d.getLifeTotal(it) } shouldBe listOf(25, 20, 20, 20)
        }
    }
})
