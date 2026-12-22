package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Desolation = card("Desolation") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each end step, each player who tapped a land for mana this turn sacrifices a " +
        "land of their choice. This enchantment deals 2 damage to each player who sacrificed a Plains this " +
        "way."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(
                    count = DynamicAmounts.min(DynamicAmounts.fixed(1), DynamicAmounts.landsTappedForManaThisTurn()),
                    from = gather(GameObjectFilter.Land.youControl()),
                    prompt = "Choose a land to sacrifice",
                    selectedLabel = "Sacrifice"
                )
            }
            // Snapshot the subtypes and controllers before sacrificing all choices together.
            val plains = filter(chosen, GameObjectFilter.Land.withSubtype("Plains"))
            val controllers = captureControllers(plains)
            val sacrificed = moveTracked(chosen, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Sacrifice)
            forEachCaptured(sacrificed, original = plains, controllers = controllers) {
                run(Effects.DealDamage(2, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "George Pratt"
        flavorText = "\"Kill a creature, destroy the present. Kill the land, destroy the future.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b186460-d2af-4912-ba19-95b2cb5f1639.jpg?1783946993"
        ruling("2004-10-04", "It works even if it was not on the battlefield when the land was tapped for mana.")
        ruling("2004-10-04", "Each Desolation only causes up to one land per turn to be sacrificed. If you have more than one, each will do this.")
    }
}
