package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Fracturing Gust
 * {2}{G/W}{G/W}{G/W}
 * Instant
 * Destroy all artifacts and enchantments. You gain 2 life for each permanent destroyed this way.
 *
 * Bane of Progress's shape: [Effects.DestroyAll] with `storeDestroyedAs` records only the permanents
 * actually destroyed (indestructible / regenerated ones stay out of the count), and twice that
 * collection's count is the life gained. [GameObjectFilter.ArtifactOrEnchantment] is a single Or
 * predicate, so an enchantment artifact is destroyed and counted once.
 */
val FracturingGust = card("Fracturing Gust") {
    manaCost = "{2}{G/W}{G/W}{G/W}"
    typeLine = "Instant"
    oracleText = "Destroy all artifacts and enchantments. You gain 2 life for each permanent destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val destroyed = runStoringCollection {
                Effects.DestroyAll(GameObjectFilter.ArtifactOrEnchantment, storeDestroyedAs = it)
            }
            run(Effects.GainLife(destroyed.count * 2))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Michael Sutfin"
        flavorText = "Elvish dawnhands test a relic's worthiness before collecting it for the safehold. " +
            "If it can't stand up to a stiff breeze, it's left behind."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffd726ce-85f8-4570-96e8-e0cfbd05045a.jpg?1783942717"
        ruling(
            "2013-07-01",
            "If an artifact or enchantment remains on the battlefield because it was regenerated or has " +
                "indestructible, you won't gain life for it."
        )
    }
}
