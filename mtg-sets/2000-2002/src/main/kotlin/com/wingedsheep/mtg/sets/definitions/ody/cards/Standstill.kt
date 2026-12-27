package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player

val Standstill = card("Standstill") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When a player casts a spell, sacrifice this enchantment. If you do, each of that player's " +
        "opponents draws three cards."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.IfYouDo(
            action = SacrificeSelfEffect,
            then = Effects.ForEachPlayer(
                Player.TriggeringPlayer,
                Effects.ForEachPlayer(Player.EachOpponent, Effects.DrawCards(3))
            ),
            successCriterion = SuccessCriterion.PermanentsSacrificed
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "102"
        artist = "Heather Hudson"
        flavorText = "\"Take your time.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ede3f6f-e642-4fe4-aa37-0f01cdf4d149.jpg?1783945256"
        ruling("2004-10-04", "It only works once. If someone casts another spell after it triggers, but before that trigger resolves, then it will trigger again. The first time one of these triggers resolves, it will be sacrificed for the full effect. Any additional triggers on the stack will do nothing when they resolve because you will be unable to sacrifice it additional times.")
    }
}
