package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The Level up ability (CR 702.87a): "Level up [cost]" means "[Cost]: Put a level counter on this
 * permanent. Activate only as a sorcery." Mana cost + `AddCounters(LEVEL, 1, Self)` at sorcery speed.
 */
fun levelUpAbility(cost: ManaCost): ActivatedAbility = ActivatedAbility(
    id = AbilityId("level_up_$cost"),
    cost = AbilityCost.Atom(CostAtom.Mana(cost)),
    effect = Effects.AddCounters(CounterType.LEVEL, 1, EffectTarget.Self),
    timing = TimingRule.SorcerySpeed,
    descriptionOverride = "Level up $cost",
)

/**
 * Add Level up [cost] (CR 702.87, Rise of the Eldrazi) to a leveler: the activated ability and the
 * [Keyword.LEVEL_UP] marker that "creature with level up" filters read. A leveler has this ability
 * at every level (CR 711.4). Pair it with one [levelStriation] per level symbol.
 *
 * ```kotlin
 * levelUp("{W}")
 * levelStriation(2, 6, power = 3, toughness = 3) { keywords(Keyword.FIRST_STRIKE) }
 * levelStriation(7, power = 4, toughness = 4) { keywords(Keyword.DOUBLE_STRIKE) }
 * ```
 */
fun CardBuilder.levelUp(cost: String) {
    activatedAbilities.add(levelUpAbility(ManaCost.parse(cost)))
    keywordSet.add(Keyword.LEVEL_UP)
}

/**
 * One level symbol of a leveler card (CR 711.2): "{LEVEL [from]-[to]} [abilities] [power]/[toughness]"
 * means "As long as this creature has at least [from] level counters on it, but no more than [to]
 * level counters on it, it has base power and toughness [power]/[toughness] and has [abilities]."
 * A `null` [to] is the open-ended `{LEVEL N+}` symbol (CR 711.2b).
 *
 * Pure composition: every part of the striation becomes a [ConditionalStaticAbility] gated on the
 * source's level-counter count — a layer 7b [SetBasePowerToughnessStatic] on the source plus
 * whatever the [block] adds. Below the first striation the card has its printed P/T (CR 711.5),
 * which is the card's own `power` / `toughness`.
 */
fun CardBuilder.levelStriation(
    from: Int,
    to: Int? = null,
    power: Int,
    toughness: Int,
    block: LevelStriationBuilder.() -> Unit = {},
) {
    require(from >= 1) { "level striation must start at level 1 or higher" }
    require(to == null || to >= from) { "level striation range $from-$to is empty" }
    val atLeast = Conditions.SourceCounterCountAtLeast(CounterType.LEVEL, from)
    val condition = if (to == null) atLeast else
        Conditions.All(atLeast, Conditions.SourceCounterCountAtMost(CounterType.LEVEL, to))
    val parts = listOf(SetBasePowerToughnessStatic(power, toughness, GroupFilter.source())) +
        LevelStriationBuilder().apply(block).abilities
    parts.forEach { staticAbilities.add(ConditionalStaticAbility(it, condition)) }
}

/** What a [levelStriation] grants besides its P/T box. Every entry applies only within the striation's range. */
@CardDsl
class LevelStriationBuilder {
    internal val abilities = mutableListOf<StaticAbility>()

    /** Keywords the leveler has in this striation ("Flying", "First strike"). */
    fun keywords(vararg keywords: Keyword) {
        keywords.forEach { abilities.add(GrantKeyword(it, GroupFilter.source())) }
    }

    /** An activated ability the leveler has in this striation ("{T}: Add {G}{G}."). */
    fun activatedAbility(init: ActivatedAbilityBuilder.() -> Unit) {
        abilities.add(GrantActivatedAbility(grantedActivatedAbility(init), GroupFilter.source()))
    }

    /** A triggered ability the leveler has in this striation. */
    fun triggeredAbility(init: TriggeredAbilityBuilder.() -> Unit) {
        abilities.add(GrantTriggeredAbility(grantedTriggeredAbility(init), GroupFilter.source()))
    }

    /** Any other static ability the leveler has in this striation ("Other creatures you control get +1/+1."). */
    fun staticAbility(ability: StaticAbility) {
        abilities.add(ability)
    }
}
