package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JeweledAmulet = card("Jeweled Amulet") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Put a charge counter on this artifact. Note the type of mana spent to pay this " +
        "activation cost. Activate only if there are no charge counters on this artifact.\n" +
        "{T}, Remove a charge counter from this artifact: Add one mana of this artifact's last noted type."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.withoutCounter(CounterType.CHARGE)))
        )
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self) then Effects.NoteManaSpent()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE))
        effect = Effects.AddNotedMana(justOne = true)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "326"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34f7bad2-d28f-42d2-9246-fe3545ef49a7.jpg?1783947458"
        ruling("2008-10-01", "The types of mana are white, blue, black, red, green, and colorless.")
        ruling("2008-10-01", "Charge counters are indistinguishable from one another. If some other spell or ability (such as Power Conduit’s ability) puts a charge counter on Jeweled Amulet, activating Jeweled Amulet’s second ability will still check the type of mana last noted by its first ability. If there is no type of mana noted by its first ability (because it hasn’t been activated by that point), the second ability will produce no mana.")
    }
}
