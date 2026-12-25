package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The upkeep payment picks one different land per age counter in a single untargeted choice, so no
 * land can be named twice. The leaves trigger covers every land its controller holds but doesn't
 * own, however they got it.
 */
val HeraldOfLeshrac = card("Herald of Leshrac") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Cumulative upkeep—Gain control of a land you don't control. (At the beginning of your upkeep, put an " +
        "age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "This creature gets +1/+1 for each land you control but don't own.\n" +
        "When this creature leaves the battlefield, each player gains control of each land they own that you control."

    keywords(Keyword.FLYING)

    val age = DynamicAmounts.countersOnSelf(CounterType.AGE)
    val othersLand = GameObjectFilter.Land.youDontControl()
    cumulativeUpkeep(
        cost = Effects.Pipeline {
            val lands = gather(othersLand)
            val chosen = chooseExactly(
                age,
                from = lands,
                prompt = "Choose a land you don't control for each age counter to gain control of",
                useTargetingUI = true
            )
            run(Effects.ForEachInCollection(chosen, Effects.GainControl(EffectTarget.IterationEntity)))
        },
        costText = "Gain control of a land you don't control",
        canPay = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.Each, othersLand).count(),
            ComparisonOperator.GTE,
            age
        )
    )

    // One combined predicate: chaining youControl().youDontOwn() would keep only the last of the two.
    val borrowedLand = GameObjectFilter.Land.withControllerPredicate(
        ControllerPredicate.And(
            listOf(ControllerPredicate.ControlledByYou, ControllerPredicate.Not(ControllerPredicate.OwnedByYou))
        )
    )

    staticAbility {
        val bonus = DynamicAmounts.battlefield(Player.You, borrowedLand).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = bonus,
            toughnessBonus = bonus
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(
            GroupFilter(borrowedLand),
            Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(Player.OwnerOfIterationEntity))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad6080b1-b032-4172-8594-4d894a60a80d.jpg?1783943348"
        ruling("2013-04-15", "The cumulative upkeep trigger doesn't target what you gain control of, and you don't choose lands until the ability resolves. Your opponents can not tap lands in response to the choice, but they could respond to the ability by tapping any number of lands before you've made any choices.")
        ruling("2006-07-15", "When Herald of Leshrac's cumulative upkeep ability resolves, if its age counters outnumber the number of lands on the battlefield that you don't control, you can't pay its cumulative upkeep cost and must sacrifice it.")
        ruling("2006-07-15", "You must choose a different land you don't control for each age counter on Herald of Leshrac. Otherwise, you'd try to gain control of a land you *do* control midway through paying the cost and need to back up.")
        ruling("2006-07-15", "Herald of Leshrac's leaves-the-battlefield ability affects all lands you control but don't own, not just the ones you gained control of with Herald of Leshrac. For example, if you had gained control of an opponent's land with Annex, its owner will regain control of that land. Annex will remain attached to it, but its effect will be overridden.")
    }
}
