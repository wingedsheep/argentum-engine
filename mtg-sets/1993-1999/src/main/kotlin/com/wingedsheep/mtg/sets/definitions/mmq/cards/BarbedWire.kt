package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarbedWire = card("Barbed Wire") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each player's upkeep, this artifact deals 1 damage to that player.\n" +
        "{2}: Prevent the next 1 damage that would be dealt by this artifact this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.PreventDamage(
            EffectTarget.Self, direction = PreventionDirection.FromTarget, amount = DynamicAmounts.fixed(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "287"
        artist = "Ron Spencer"
        flavorText = "A steel snake with ten thousand teeth."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be9e2e59-1527-4c61-9cc9-dcaf1181bd43.jpg?1783945915"
    }
}
