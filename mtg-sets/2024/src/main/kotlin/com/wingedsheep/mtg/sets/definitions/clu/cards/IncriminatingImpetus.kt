package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val IncriminatingImpetus = card("Incriminating Impetus") {
    manaCost = "{2}{B/R}"
    colorIdentity = "BR"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, suspect enchanted creature. (It has menace and can't block.)\n" +
        "Enchanted creature gets +2/+2 and is goaded. (It attacks each combat if able and attacks a player other than you if able.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Suspect(EffectTarget.EnchantedCreature)
    }

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EnchantedCreature)
    }

    staticAbility {
        ability = Goaded()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Tony Foti"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8e09dfa-ae8b-4fd5-9499-6ad145bf928d.jpg?1783912573"
        ruling("2024-02-02", "If a suspected creature loses all abilities, it will lose menace and \"This creature can't block\", but it won't stop being suspected.")
        ruling("2024-02-02", "There's no limit to the number of creatures that can be suspected simultaneously. Suspecting a new creature doesn't cause other creatures to stop being suspected.")
        ruling("2024-02-02", "Being suspected isn't a copiable value. If a permanent becomes a copy of a suspected creature, it won't be suspected.")
        ruling("2024-02-02", "When an effect suspects a creature, it becomes suspected. It gains menace and \"This creature can't block\" for as long as it's suspected. It stays suspected until it leaves the battlefield or another effect causes it to no longer be suspected.")
        ruling("2024-02-02", "If a creature is already suspected, suspecting it again won't have any effect.")
    }
}
