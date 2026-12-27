package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WurmweaverCoil = card("Wurmweaver Coil") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant green creature\n" +
        "Enchanted creature gets +6/+6.\n" +
        "{G}{G}{G}, Sacrifice this Aura: Create a 6/6 green Wurm creature token."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.withColor(Color.GREEN)))

    staticAbility {
        ability = ModifyStats(6, 6)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}{G}{G}"), Costs.SacrificeSelf)
        effect = Effects.CreateToken(6, 6, colors = setOf(Color.GREEN), creatureTypes = setOf("Wurm"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Mitch Cotie"
        flavorText = "Some use magic to spy through walls. Others use it to crush them."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/661580bc-b5e5-48ce-b855-c177f1c61742.jpg"
        ruling("2006-02-01", "Wurmweaver Coil can enchant only a green creature. It can't enter attached to a nongreen creature, it can't be moved onto a nongreen creature, and if the creature it's attached to stops being green, the Aura is put into its owner's graveyard.")
    }
}
