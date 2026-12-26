package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThoughtDissector = card("Thought Dissector") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Target opponent reveals cards from the top of their library until an artifact card or X " +
        "cards are revealed, whichever comes first. If an artifact card is revealed this way, put it onto " +
        "the battlefield under your control and sacrifice this artifact. Put the rest of the revealed " +
        "cards into that player's graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(
                GameObjectFilter.Artifact, player = t.asPlayer, maxCards = DynamicAmounts.xValue()
            )
            reveal(seen)
            val rest = exclude(seen, hit)
            ifNotEmpty(hit) {
                move(hit, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                run(Effects.SacrificeTarget(EffectTarget.Self))
            }
            toGraveyard(rest, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eba0e921-b81a-4803-8e1b-f7ae556c1e6f.jpg?1783944416"
        ruling("2004-12-01", "You put the artifact card onto the battlefield even if Thought Dissector has already left the battlefield and you can’t sacrifice it.")
    }
}
