package com.wingedsheep.engine.triggers

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggerSpec
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Loses all abilities" takes the abilities a permanent had, not the ones it gains afterwards: both
 * are layer-6 effects, applied in timestamp order (CR 613.7). A creature that has left is judged the
 * same way as it last existed on the battlefield (CR 603.10a).
 */
class GrantsAroundAbilityLossTest : FunSpec({

    fun gainLife(amount: Int, on: TriggerSpec) =
        TriggeredAbility.create(trigger = on, effect = Effects.GainLife(amount))

    fun instant(name: String, onTarget: (EffectTarget) -> Effect) =
        card(name) {
            manaCost = "{0}"
            typeLine = "Instant"
            spell { effect = onTarget(target(TargetFilter.Creature)) }
        }

    val martyr = card("Printed Martyr") {
        manaCost = "{0}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.self.dies()
            effect = Effects.GainLife(PRINTED)
        }
    }
    val strip = instant("Strip Abilities") { Effects.RemoveAllAbilities(it) }
    val giveDies = instant("Give Dies") { Effects.GrantTriggeredAbility(gainLife(GRANTED, Triggers.self.dies()), it) }
    val giveLeaves = instant("Give Leaves") { Effects.GrantTriggeredAbility(gainLife(GRANTED, Triggers.self.leaves()), it) }
    val giveDamaged = instant("Give Damaged") { Effects.GrantTriggeredAbility(gainLife(GRANTED, Triggers.self.isDealtDamage()), it) }
    val giveWatcher = instant("Give Watcher") {
        Effects.GrantTriggeredAbility(gainLife(GRANTED, Triggers.another(GameObjectFilter.Creature).dies()), it)
    }
    val kill = instant("Kill It") { Effects.Destroy(it) }
    val banish = instant("Banish It") { Effects.Exile(it) }
    val ping = instant("Ping It") { Effects.DealDamage(1, it) }
    val wipe = card("Wipe All") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.DestroyAll(GameObjectFilter.Creature) }
    }
    val scarring = card("Plain Scarring") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        staticAbility { ability = GrantTriggeredAbility(gainLife(GRANTED, Triggers.self.dies())) }
    }
    val banner = card("Plain Banner") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        staticAbility {
            ability = GrantTriggeredAbility(
                gainLife(GRANTED, Triggers.self.dies()),
                GroupFilter(GameObjectFilter.Creature),
            )
        }
    }
    val makeMartyr = card("Make Martyr") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            effect = Effects.CreateToken(
                1, 1, creatureTypes = setOf("Human"),
                triggeredAbilities = listOf(gainLife(PRINTED, Triggers.self.dies())),
            )
        }
    }

    fun driver() = GameTestDriver().also { d ->
        d.registerCards(
            TestCards.all + listOf(
                martyr, strip, giveDies, giveLeaves, giveDamaged, giveWatcher, kill, banish, ping, wipe,
                scarring, banner, makeMartyr,
            )
        )
        d.initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (stackSize > 0 && pendingDecision == null && guard++ < 20) bothPass()
        pendingDecision shouldBe null
        stackSize shouldBe 0
    }

    fun GameTestDriver.cast(name: String, target: EntityId? = null) {
        castSpell(player1, putCardInHand(player1, name), listOfNotNull(target)).error shouldBe null
        resolveAll()
    }

    /** Casts [spells] in order — each at the martyr when it targets — and returns the life gained. */
    fun lifeAfter(vararg spells: String, untargeted: Set<String> = setOf(banner.name, wipe.name)): Int {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, martyr.name)
        for (spell in spells) d.cast(spell, creature.takeIf { spell !in untargeted })
        return d.getLifeTotal(d.player1) - 20
    }

    test("a creature that lost its abilities doesn't trigger as it dies") {
        lifeAfter(kill.name) shouldBe PRINTED
        lifeAfter(strip.name, kill.name) shouldBe 0
    }

    for (gain in listOf(giveDies, scarring, banner)) {
        test("${gain.name}: gained before the loss, it is lost too") {
            lifeAfter(gain.name, kill.name) shouldBe PRINTED + GRANTED
            lifeAfter(gain.name, strip.name, kill.name) shouldBe 0
        }
        test("${gain.name}: gained after the loss, it is kept while the printed ability stays lost") {
            lifeAfter(strip.name, gain.name, kill.name) shouldBe GRANTED
        }
        test("${gain.name}: only a later second loss takes it") {
            lifeAfter(strip.name, gain.name, strip.name, kill.name) shouldBe 0
        }
    }

    test("a leaves-the-battlefield ability gained after the loss sees the creature exiled") {
        lifeAfter(strip.name, giveLeaves.name, banish.name) shouldBe GRANTED
        lifeAfter(giveLeaves.name, strip.name, banish.name) shouldBe 0
    }

    test("an is-dealt-damage ability gained after the loss triggers though the damage was lethal") {
        lifeAfter(strip.name, giveDamaged.name, ping.name) shouldBe GRANTED
        lifeAfter(giveDamaged.name, strip.name, ping.name) shouldBe 0
    }

    test("a creature still on the battlefield reads its grants in the same order") {
        fun gained(vararg spells: String): Int {
            val d = driver()
            val sturdy = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
            for (spell in spells) d.cast(spell, sturdy)
            (sturdy in d.state.getBattlefield()) shouldBe true
            return d.getLifeTotal(d.player1) - 20
        }
        gained(strip.name, giveDamaged.name, ping.name) shouldBe GRANTED
        gained(giveDamaged.name, strip.name, ping.name) shouldBe 0
    }

    test("an ability gained after the loss sees the creatures that died together with its holder") {
        for ((spells, expected) in listOf(
            listOf(strip, giveWatcher) to GRANTED,
            listOf(giveWatcher, strip) to 0,
        )) {
            val d = driver()
            val watcher = d.putCreatureOnBattlefield(d.player1, martyr.name)
            d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
            for (spell in spells) d.cast(spell.name, watcher)
            d.cast(wipe.name)
            d.getLifeTotal(d.player1) shouldBe 20 + expected
        }
    }

    test("a token's own triggered ability is lost like a printed one, and a later grant is kept") {
        for ((spells, expected) in listOf(
            emptyList<String>() to PRINTED,
            listOf(strip.name) to 0,
            listOf(strip.name, giveDies.name) to GRANTED,
        )) {
            val d = driver()
            d.cast(makeMartyr.name)
            val token = d.getCreatures(d.player1).single()
            for (spell in spells) d.cast(spell, token)
            d.cast(kill.name, token)
            d.getLifeTotal(d.player1) shouldBe 20 + expected
        }
    }
})

private const val PRINTED = 1
private const val GRANTED = 100
