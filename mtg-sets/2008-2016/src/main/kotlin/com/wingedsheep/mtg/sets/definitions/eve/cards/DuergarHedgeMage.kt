package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Duergar Hedge-Mage
 * {2}{R/W}
 * Creature — Dwarf Shaman
 * 2/2
 *
 * When this creature enters, if you control two or more Mountains, you may destroy target artifact.
 * When this creature enters, if you control two or more Plains, you may destroy target enchantment.
 *
 * The Hedge-Mage cycle's shape: two separate `Triggers.self.enters()` abilities, each gated by an
 * intervening-if `Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype(<basic type>))`
 * (checked when the creature enters and again on resolution), each `optional = true` for its
 * "you may". The land count reads land subtypes, so dual lands and type-changed lands count.
 */
val DuergarHedgeMage = card("Duergar Hedge-Mage") {
    manaCost = "{2}{R/W}"
    typeLine = "Creature — Dwarf Shaman"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, if you control two or more Mountains, you may destroy target artifact.\n" +
        "When this creature enters, if you control two or more Plains, you may destroy target enchantment."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Mountain"))
        optional = true
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Destroy(artifact)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControlAtLeast(2, GameObjectFilter.Land.withSubtype("Plains"))
        optional = true
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d45e026-58fc-4a0c-9099-6849e5a8fa67.jpg?1783942664"
        ruling("2008-08-01", "Each of the triggered abilities has an \"intervening 'if' clause.\" That means (1) the ability won't trigger at all unless you control two or more lands of the appropriate land type when the Hedge-Mage enters, and (2) the ability will do nothing if you don't control two or more lands of the appropriate land type by the time it resolves.")
        ruling("2008-08-01", "Both abilities trigger at the same time. You can put them on the stack in any order.")
        ruling("2008-08-01", "Each of the triggered abilities look at your lands individually. This means that if you only control two dual-lands of the appropriate types, both of the abilities will trigger.")
        ruling("2008-08-01", "Both abilities are optional; you choose whether to use them when they resolve. If an ability has a target, you must choose a target even if you don't plan to use the ability.")
    }
}
