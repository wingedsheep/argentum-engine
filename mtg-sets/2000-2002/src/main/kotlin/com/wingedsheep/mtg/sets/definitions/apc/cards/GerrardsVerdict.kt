package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.MoveType

val GerrardsVerdict = card("Gerrard's Verdict") {
    manaCost = "{W}{B}"
    colorIdentity = "WB"
    typeLine = "Sorcery"
    oracleText = "Target player discards two cards. You gain 3 life for each land card discarded this way."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer)
            val picked = chooseExactly(2, hand, chooser = Chooser.TargetPlayer, prompt = "Choose two cards to discard")
            val discarded = moveTracked(picked, CardDestination.ToZone(Zone.GRAVEYARD, t.asPlayer), moveType = MoveType.Discard)
            val lands = filter(discarded, GameObjectFilter.Land)
            run(Effects.GainLife(DynamicAmounts.distinctEntitiesIn(lands) * 3))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Carl Critchlow"
        flavorText = "A heart of light and a soul of darkness cannot coexist."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/583740c0-68cf-4205-b682-2f97c0880d42.jpg?1783945335"
    }
}
