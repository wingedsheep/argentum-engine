package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Campfire = card("Campfire") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{1}, {T}: You gain 2 life.\n" +
        "{2}, {T}, Exile this artifact: Put all commanders you own from the command zone and from your " +
        "graveyard into your hand. Then shuffle your graveyard into your library."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.GainLife(2)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            toHand(gather(Zone.COMMAND, Player.You, GameObjectFilter.Any.commander()))
            toHand(gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Any.commander()))
            run(Patterns.Library.shuffleGraveyardIntoLibrary(EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "304"
        artist = "Edgar Sánchez Hidalgo"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba581225-0966-4ff0-be04-1ad11f37937f.jpg?1783922680"
    }
}
