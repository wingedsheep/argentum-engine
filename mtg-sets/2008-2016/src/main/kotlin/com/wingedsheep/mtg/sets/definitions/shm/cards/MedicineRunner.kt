package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Medicine Runner
 * {1}{G/W}
 * Creature — Elf Cleric
 * 2 / 1
 *
 * When this creature enters, you may remove a counter from target permanent.
 *
 * - The target is chosen when the trigger goes on the stack; "you may" is the resolution-time
 *   yes/no (`optional = true`).
 * - Any kind of counter can be removed, and the target needn't carry one (2008-05-01 rulings), so
 *   the removal is [Effects.RemoveCounterOfAnyKind], as on Thrull Parasite.
 */
val MedicineRunner = card("Medicine Runner") {
    manaCost = "{1}{G/W}"
    typeLine = "Creature — Elf Cleric"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, you may remove a counter from target permanent."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.RemoveCounterOfAnyKind(target = permanent)
        description = "When this creature enters, you may remove a counter from target permanent."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "230"
        artist = "Chippy"
        flavorText = "Elvish healers carry vials of the balm known as dawnglow, reserving it for those wounds that herbs cannot treat."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97638795-0771-4862-9afc-dbbbfd39515c.jpg?1783942717"
        ruling("2008-05-01", "This can remove any kind of counter, not just a -1/-1 counter.")
        ruling("2008-05-01", "You may target a permanent that doesn't have a counter on it.")
    }
}
