package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val ArborAdherent = card("Arbor Adherent") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dog Druid"
    power = 2
    toughness = 4
    oracleText = "{T}: Add one mana of any color.\n" +
        "{T}: Add X mana of any one color, where X is the greatest toughness among other creatures you " +
        "control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature, excludeSelf = true).maxToughness()
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Christina Kraus"
        flavorText = "\"Many hands make light work! Or two hands and a trunk, as the case may be.\"\n—Sanzar, Kin-Tree Warden"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57d0502f-5ae8-40b6-9f2b-cd4418016219.jpg?1783907169"
    }
}
