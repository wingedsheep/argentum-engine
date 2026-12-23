package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StenchOfEvil = card("Stench of Evil") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all Plains. For each land destroyed this way, Stench of Evil deals 1 damage to that " +
        "land's controller unless they pay {2}."

    spell {
        effect = Effects.Pipeline {
            val plains = gather(CardSource.FromZone(
                Zone.BATTLEFIELD, Player.Each, GameObjectFilter.Land.withSubtype(Subtype.PLAINS)
            ))
            val controllers = captureControllers(plains)
            val destroyed = moveTracked(plains, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            forEachCaptured(destroyed, original = plains, controllers = controllers) { count ->
                run(Effects.Repeat(count.amount, Effects.PayOrSuffer(
                    cost = Costs.pay.Mana("{2}"),
                    consequenceDescription = "take 1 damage",
                    suffer = Effects.DealDamage(1, EffectTarget.Controller)
                )))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c7065a2-f819-4cbe-b453-a55e904f0461.jpg?1783947494"
    }
}
