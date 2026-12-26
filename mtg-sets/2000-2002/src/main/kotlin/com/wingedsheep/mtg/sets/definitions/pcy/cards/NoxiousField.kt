package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val NoxiousField = card("Noxious Field") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{T}: This land deals 1 damage to each creature and each player.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures) then
                Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Eric Peterson"
        flavorText = "Ultimately, it became a three-way battle: the land attacked both armies."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10c84d09-555c-472b-b445-5dd5a44cd555.jpg?1783945783"
        ruling("2004-10-04", "Land are normally colorless, so effects that care about the color of the damage’s source will not find a color.")
    }
}
