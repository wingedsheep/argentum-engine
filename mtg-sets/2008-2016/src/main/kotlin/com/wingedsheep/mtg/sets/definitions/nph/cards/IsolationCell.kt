package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Isolation Cell
 * {4}
 * Artifact
 * Whenever an opponent casts a creature spell, that player loses 2 life unless they pay {2}.
 *
 * Aether Sting's trigger with Phyrexian Tyranny's toll: the caster ([Player.TriggeringPlayer]) is
 * offered {2} on resolution; declining loses them 2 life ([Effects.PayOrSuffer]).
 */
val IsolationCell = card("Isolation Cell") {
    manaCost = "{4}"
    typeLine = "Artifact"
    oracleText = "Whenever an opponent casts a creature spell, that player loses 2 life unless they pay {2}."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Creature)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{2}"),
            suffer = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Adrian Smith"
        flavorText = "\"Attrition is the answer. Starve them, and let their despair be their undoing.\"\n—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5e72c64-cb0e-4a04-97d0-3537bb0420cd.jpg?1783941295"
    }
}
