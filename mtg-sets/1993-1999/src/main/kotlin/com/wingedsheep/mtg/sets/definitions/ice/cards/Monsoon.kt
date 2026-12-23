package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Monsoon = card("Monsoon") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's end step, tap all untapped Islands that player controls and " +
        "this enchantment deals X damage to the player, where X is the number of Islands tapped this way."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val islands = gather(CardSource.ControlledPermanents(
                Player.TriggeringPlayer, GameObjectFilter.Land.withSubtype(Subtype.ISLAND).untapped()
            ))
            run(Effects.TapCollection(islands))
            val tapped = filter(islands, GameObjectFilter.Land.tapped())
            run(Effects.DealDamage(tapped.count, EffectTarget.PlayerRef(Player.TriggeringPlayer)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "298"
        artist = "NéNé Thomas"
        flavorText = "\"No one in her right mind would venture off the coast of Kjeldor during this season.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/254fcc50-79a5-40cd-b028-e78dde3f8480.jpg?1783947465"
    }
}
