package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheMatrixOfTime = card("The Matrix of Time") {
    colorIdentity = ""
    typeLine = "Plane — Gallifrey"
    oracleText = "When you planeswalk to The Matrix of Time, each player exiles the top card of their library.\nDuring your turn, you may play lands and cast spells from among cards exiled with The Matrix of Time.\nWhenever you play a land or cast a spell from among cards exiled with The Matrix of Time, that card's owner loses 3 life and exiles the top card of their library.\nWhenever chaos ensues, create two Treasure tokens."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.Pipeline {
            forEachPlayer(Player.ActivePlayerFirst) {
                exile(gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1))), linkToSource = true)
            }
        }
    }

    staticAbility {
        ability = GrantMayCastFromLinkedExile(
            filter = GameObjectFilter.Any,
            duringYourTurnOnly = true,
            onPlayRider = Effects.Pipeline {
                val owner = Player.OwnerOfTriggeringEntity
                run(Effects.LoseLife(3, EffectTarget.PlayerRef(owner)))
                val next = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), owner))
                exile(next, owner = owner, linkToSource = true)
            },
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateTreasure(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "589"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c343b9dd-edce-46ee-bdd6-f240cf061d59.jpg?1783914466"
        ruling("2023-10-13", "You must pay all costs and follow all normal timing rules to play cards exiled with The Matrix of Time. For example, you may play a land this way only during your main phase while the stack is empty.")
    }
}
