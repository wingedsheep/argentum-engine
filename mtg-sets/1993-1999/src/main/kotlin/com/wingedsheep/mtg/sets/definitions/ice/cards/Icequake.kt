package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Icequake = card("Icequake") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target land. If that land was a snow land, Icequake deals 1 damage to that land's " +
        "controller."

    spell {
        val land = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val original = gather(CardSource.Entity(land))
            val snow = filter(original, GameObjectFilter.Land.snow())
            val controllers = captureControllers(original)
            run(Effects.Destroy(land))
            forEachCaptured(snow, original, controllers) {
                run(Effects.DealDamage(1, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Richard Kane Ferguson"
        flavorText = "\"When the earth shakes, and their animals are swallowed up by the ground, perhaps they will think twice before attacking again.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14b4dd4d-c617-4603-8a87-761ec6fc6883.jpg?1783947501"
        ruling("2006-10-15", "Checks only on resolution to see if the land has the supertype snow; it’s not part of the targeting condition.")
    }
}
