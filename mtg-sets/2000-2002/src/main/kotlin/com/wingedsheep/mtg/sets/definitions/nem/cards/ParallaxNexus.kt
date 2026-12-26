package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val ParallaxNexus = card("Parallax Nexus") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Fading 5 (This enchantment enters with five fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "Remove a fade counter from this enchantment: Target opponent exiles a card from their hand. " +
        "Activate only as a sorcery.\n" +
        "When this enchantment leaves the battlefield, each player returns to their hand all cards they " +
        "own exiled with it."

    keywordAbility(KeywordAbility.fading(5))

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.FADE)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val chosen = chooseExactly(
                1, hand, chooser = Chooser.TargetPlayer,
                prompt = "Choose a card to exile from your hand"
            )
            exile(chosen, owner = t.asPlayer, linkToSource = true)
        }
        timing = TimingRule.SorcerySpeed
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachPlayer(
            players = Player.OwnersOfLinkedExile,
            Effects.Pipeline {
                val exiled = gather(CardSource.FromLinkedExile())
                toHand(filter(exiled, GameObjectFilter.Any.ownedByYou()))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/862c50c7-0840-46e0-a653-5b660fdfd4bd.jpg?1783945827"
        ruling("2004-10-04", "The target opponent chooses which card to exile.")
    }
}
