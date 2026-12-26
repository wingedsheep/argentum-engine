package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoodChain = card("Food Chain") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Exile a creature you control: Add X mana of any one color, where X is 1 plus the exiled " +
        "creature's mana value. Spend this mana only to cast creature spells."

    activatedAbility {
        cost = Costs.ExilePermanentsFixed(filter = GameObjectFilter.Creature)
        effect = Effects.AddAnyColorMana(
            amount = DynamicAmounts.manaValueOf(EffectTarget.ExiledAsCost()) + 1,
            restriction = ManaRestriction.CreatureSpellsOnly
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "246"
        artist = "Val Mayerik"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18a1bb9e-006c-495e-8f99-d451183d2669.jpg?1783945925"
        ruling("2004-10-04", "This mana may be used on additional costs to cast the spell, such as Kicker.")
        ruling("2004-10-04", "This mana may not be used to pay costs imposed after the spell is initially cast.")
    }
}
