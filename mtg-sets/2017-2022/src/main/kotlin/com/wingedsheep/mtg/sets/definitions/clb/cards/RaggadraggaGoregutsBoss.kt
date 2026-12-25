package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RaggadraggaGoregutsBoss = card("Raggadragga, Goreguts Boss") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Human Boar"
    power = 4
    toughness = 4
    oracleText = "Each creature you control with a mana ability gets +2/+2.\n" +
        "Whenever a creature you control with a mana ability attacks, untap it.\n" +
        "Whenever you cast a spell, if at least seven mana was spent to cast it, untap target creature. It " +
        "gets +7/+7 and gains trample until end of turn."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().withManaAbility()))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withManaAbility()).attacks()
        effect = Effects.Untap(EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.you.casts()
        triggerRestriction = Conditions.CompareAmounts(DynamicAmounts.manaSpentOnTriggeringSpell(), ComparisonOperator.GTE, 7)
        val t = target(TargetFilter.Creature)
        effect = Effects.Untap(t) then Effects.ModifyStats(7, 7, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "291"
        artist = "Xavier Ribeiro"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1166ce2a-4e0b-4a57-929d-566f461a6282.jpg?1783922685"
        ruling("2022-06-10", "Some creatures may have triggered mana abilities. A triggered mana ability is a triggered ability that could produce mana as it resolves, triggers on the resolution of an activated mana ability or on mana being added, and doesn't require a target.")
        ruling("2022-06-10", "Raggadragga's last ability can target any creature, including one that's untapped.")
        ruling("2022-06-10", "Most mana abilities found on creatures are activated mana abilities. An activated mana ability is an activated ability that could produce mana as it resolves, does not require a target, and isn't a loyalty ability.")
    }
}
