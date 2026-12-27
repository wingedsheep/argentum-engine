package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val GraspingTentacles = card("Grasping Tentacles") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Sorcery"
    oracleText = "Target opponent mills eight cards. You may put an artifact card from that player's graveyard onto the battlefield under your control."

    spell {
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            mill(8, Player.TargetPlayer)
            val artifacts = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.TargetPlayer, GameObjectFilter.Artifact))
            val chosen = chooseUpTo(1, artifacts, prompt = "Choose an artifact to put onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83e8c09e-c195-4137-a6c1-45abdcaed10e.jpg?1783905369"
    }
}
