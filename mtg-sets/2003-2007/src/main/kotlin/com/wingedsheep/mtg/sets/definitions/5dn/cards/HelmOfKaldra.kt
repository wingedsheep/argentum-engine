package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HelmOfKaldra = card("Helm of Kaldra") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature has first strike, trample, and haste.\n" +
        "{1}: If you control Equipment named Helm of Kaldra, Sword of Kaldra, and Shield of Kaldra, create " +
        "Kaldra, a legendary 4/4 colorless Avatar creature token. Attach those Equipment to it.\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.attachedCreature())
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val equipment = GameObjectFilter.Artifact.withSubtype("Equipment")
        val helm = equipment.named("Helm of Kaldra")
        val sword = equipment.named("Sword of Kaldra")
        val shield = equipment.named("Shield of Kaldra")
        effect = Effects.If(
            condition = Conditions.All(
                Conditions.YouControl(helm),
                Conditions.YouControl(sword),
                Conditions.YouControl(shield)
            ),
            then = Effects.CreateToken(
                4, 4, creatureTypes = setOf("Avatar"), name = "Kaldra", legendary = true
            ) then Effects.ForEachInGroup(
                GroupFilter(helm or sword or shield).youControl(),
                Effects.AttachTargetEquipmentToCreature(
                    EffectTarget.IterationEntity,
                    CollectionSlot.CreatedTokens.asTarget
                )
            )
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f76514aa-3cc1-4d5f-ba33-d933a36920a4.jpg?1783944379"
        ruling("2004-12-01", "The token isn’t put onto the battlefield unless you control all three Equipment when the ability resolves.")
        ruling("2004-12-01", "Helm of Kaldra is the third card in the Kaldra cycle. Sword of Kaldra was in the Mirrodin set. Shield of Kaldra was in the Darksteel set.")
        ruling("2004-12-01", "The token is named Kaldra, has the supertype legendary, and has creature type Avatar.")
    }
}
