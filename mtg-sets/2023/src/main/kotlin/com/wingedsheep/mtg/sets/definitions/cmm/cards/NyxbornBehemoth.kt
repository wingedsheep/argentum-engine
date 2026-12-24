package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NyxbornBehemoth = card("Nyxborn Behemoth") {
    manaCost = "{10}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment Creature — Beast"
    power = 10
    toughness = 10
    oracleText = "This spell costs {X} less to cast, where X is the total mana value of noncreature enchantments " +
        "you control.\n" +
        "Trample\n" +
        "{1}{G}, Sacrifice another enchantment: This creature gains indestructible until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Enchantment.notCreature()).sumManaValue()))
        )
    }

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.SacrificeAnother(GameObjectFilter.Enchantment))
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "742"
        artist = "Néstor Ossandón Leal"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9f1dbdc-e590-48a4-bc52-e9e4e907fb82.jpg?1783915479"
    }
}
