package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Harmonic Sliver
 * {1}{G}{W}
 * Creature — Sliver
 * 1/1
 * All Slivers have "When this permanent enters, destroy target artifact or enchantment."
 *
 * "All Slivers" is every Sliver permanent, whoever controls it. The entering Sliver's controller
 * controls the granted trigger and chooses its target, and the trigger is mandatory: with only
 * their own artifacts and enchantments around, they must destroy one of those.
 */
val HarmonicSliver = card("Harmonic Sliver") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "All Slivers have \"When this permanent enters, destroy target artifact or enchantment.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                val artifactOrEnchantment = target(TargetFilter.ArtifactOrEnchantment)
                effect = Effects.Destroy(artifactOrEnchantment)
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "240"
        artist = "Luca Zontini"
        flavorText = "\"Since the last sliver arrived, even our mightiest relics splinter into shards as soon as we bring them against the hive.\"\n—Llanach, Skyshroud ranger"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7904997-a857-44f0-91d8-b78651bb4e83.jpg?1783943201"
        ruling(
            "2021-03-19",
            "The ability Harmonic Sliver grants itself triggers when it enters the battlefield."
        )
        ruling(
            "2021-03-19",
            "The controller of the Sliver that enters the battlefield controls the triggered ability for that Sliver and chooses what to destroy, not necessarily the controller of Harmonic Sliver."
        )
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
