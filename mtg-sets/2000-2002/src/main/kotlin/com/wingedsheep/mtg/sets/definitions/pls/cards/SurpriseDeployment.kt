package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SurpriseDeployment = card("Surprise Deployment") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only during combat.\n" +
        "You may put a nonwhite creature card from your hand onto the battlefield. At the beginning of the " +
        "next end step, return that creature to your hand. (Return it only if it's on the battlefield.)"

    spell {
        castOnlyDuring(Phase.COMBAT)
        effect = Effects.Pipeline {
            val creatures = gather(Zone.HAND, Player.You, GameObjectFilter.Creature.notColor(Color.WHITE))
            val chosen = chooseUpTo(1, from = creatures, prompt = "Put a nonwhite creature onto the battlefield")
            val entered = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ForEachInCollection(entered, Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(EffectTarget.IterationEntity, Zone.HAND, fromZone = Zone.BATTLEFIELD)
            )))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "18"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a26148b-b981-4af5-995b-52b1426737e3.jpg?1783945628"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
    }
}
