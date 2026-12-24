package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LeafdrakeRoost = card("Leafdrake Roost") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{G}{U}, {T}: Create a 2/2 green and blue Drake creature token with flying.\""

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Composite(Costs.Mana("{G}{U}"), Costs.Tap),
                effect = Effects.CreateToken(
                    count = 1, power = 2, toughness = 2,
                    colors = setOf(Color.GREEN, Color.BLUE),
                    creatureTypes = setOf("Drake"), keywords = setOf(Keyword.FLYING)
                )
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Nick Percival"
        flavorText = "\"The best experiments are those whose successes replicate themselves.\"\n—Yolov, Simic bioengineer"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa9cb544-fa42-4671-917d-e08c582f7657.jpg?1783943399"
    }
}
