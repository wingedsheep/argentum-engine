package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deadwood Treefolk
 * {5}{G}
 * Creature — Treefolk
 * 3/6
 * Vanishing 3
 * When this creature enters or leaves the battlefield, return another target creature card from
 * your graveyard to your hand.
 *
 * "Enters **or** leaves" is two triggered abilities, not one — the two halves key off opposite
 * ends of the same zone change. When it leaves for the graveyard (vanishing's sacrifice included),
 * the leave trigger targets with the Treefolk already in the graveyard, so `.other()` is what keeps
 * it from returning itself ("another").
 */
val DeadwoodTreefolk = card("Deadwood Treefolk") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 3
    toughness = 6
    oracleText = "Vanishing 3 (This creature enters with three time counters on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this creature enters or leaves the battlefield, return another target creature card from your graveyard to your hand."

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.CreatureInYourGraveyard.other())
        effect = Effects.ReturnToHand(creature)
        description = "When this creature enters the battlefield, return another target creature card from your graveyard to your hand."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val creature = target(TargetFilter.CreatureInYourGraveyard.other())
        effect = Effects.ReturnToHand(creature)
        description = "When this creature leaves the battlefield, return another target creature card from your graveyard to your hand."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69e69c12-41f3-489c-ba30-2836b978f9dc.jpg?1783943142"
    }
}
