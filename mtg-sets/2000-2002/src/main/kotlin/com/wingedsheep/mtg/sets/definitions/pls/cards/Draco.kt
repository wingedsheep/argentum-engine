package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Draco = card("Draco") {
    manaCost = "{16}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Dragon"
    power = 9
    toughness = 9
    oracleText = "Domain — This spell costs {2} less to cast for each basic land type among lands you control.\n" +
        "Flying\n" +
        "Domain — At the beginning of your upkeep, sacrifice this creature unless you pay {10}. This cost " +
        "is reduced by {2} for each basic land type among lands you control."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.Dynamic(DynamicAmounts.domain() * 2)
            )
        )
    }

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val price = DynamicAmounts.fixed(10) - DynamicAmounts.domain() * 2
        effect = Effects.MayPay(
            cost = Effects.PayDynamicMana(price),
            then = Effects.Nothing,
            otherwise = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Sam Wood"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/212e3edb-62f1-4680-884f-70323547f8ad.jpg?1783945602"
        ruling("2021-06-18", "Domain abilities count the number of basic land types among lands you control, not how many lands you control or how many of any type.")
        ruling("2021-06-18", "The basic land types are Plains, Island, Swamp, Mountain, and Forest. Land types other than basic land types (such as Desert) don't contribute to domain abilities.")
    }
}
