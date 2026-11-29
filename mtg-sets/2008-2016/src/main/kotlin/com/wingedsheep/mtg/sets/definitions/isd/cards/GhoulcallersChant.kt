package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ghoulcaller's Chant
 * {B}
 * Sorcery
 * Choose one —
 * • Return target creature card from your graveyard to your hand.
 * • Return two target Zombie cards from your graveyard to your hand.
 *
 * The second mode is exactly two targets (`count = 2`, not optional): with fewer than two Zombie
 * cards in your graveyard that mode can't be chosen. "Zombie cards" isn't limited to creatures, so
 * the filter is any card with the Zombie subtype.
 */
val GhoulcallersChant = card("Ghoulcaller's Chant") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Return target creature card from your graveyard to your hand.\n" +
        "• Return two target Zombie cards from your graveyard to your hand."

    spell {
        modal {
            mode("Return target creature card from your graveyard to your hand") {
                val creature = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.ReturnToHand(creature)
            }
            mode("Return two target Zombie cards from your graveyard to your hand") {
                val zombies = targets(
                    TargetFilter(GameObjectFilter.Any.withSubtype("Zombie").ownedByYou(), zone = Zone.GRAVEYARD),
                    count = 2,
                )
                effect = Effects.ForEachTargetOf(zombies, Effects.ReturnToHand(EffectTarget.IterationEntity))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Randy Gallegos"
        flavorText = "\"The living are born small and weak. The dead rise ready to serve. The choice is obvious.\"\n—Gisa, ghoulcaller of Gavony"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b8c1b10-2155-404a-8f20-eb8f643849d6.jpg?1783940956"
    }
}
