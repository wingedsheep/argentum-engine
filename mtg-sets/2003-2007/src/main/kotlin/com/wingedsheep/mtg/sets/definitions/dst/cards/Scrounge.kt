package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val Scrounge = card("Scrounge") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target opponent chooses an artifact card in their graveyard. Put that card onto the battlefield " +
        "under your control."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val artifacts = gather(Zone.GRAVEYARD, t.asPlayer, GameObjectFilter.Artifact)
            val chosen = chooseExactly(
                1, artifacts, chooser = Chooser.TargetPlayer,
                prompt = "Choose an artifact card to put onto the battlefield under the caster's control"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Pete Venters"
        flavorText = "When leonin settlers abandon their homes to the nim, items of value are often left behind."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a30f99a-b295-45a2-bff7-479cbe7541a5.jpg?1783944442"
    }
}
