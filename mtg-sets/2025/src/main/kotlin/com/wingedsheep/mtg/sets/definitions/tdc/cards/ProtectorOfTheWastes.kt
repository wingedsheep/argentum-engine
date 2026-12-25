package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ProtectorOfTheWastes = card("Protector of the Wastes") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "When this creature enters or becomes monstrous, exile up to two target artifacts and/or " +
        "enchantments controlled by different players.\n" +
        "{4}{W}: Monstrosity 3. (If this creature isn't monstrous, put three +1/+1 counters on it and it " +
        "becomes monstrous.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.becomesMonstrous())
        targets(TargetFilter.ArtifactOrEnchantment, count = 2, optional = true, differentControllers = true)
        effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0)))
    }

    activatedAbility {
        cost = Costs.Mana("{4}{W}")
        effect = Effects.Monstrosity(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Zezhou Chen"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd68208b-761f-4aa0-bc8e-59977d784211.jpg?1783907184"
        ruling("2025-04-04", "Monstrous isn’t an ability that a creature has. It’s just something true about that creature. If the creature stops being a creature or loses its abilities, it will continue to be monstrous.")
        ruling("2025-04-04", "Once a creature becomes monstrous, it can’t become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens.")
    }
}
