package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LifeOfTheParty = card("Life of the Party") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 1
    oracleText = "First strike, trample, haste\n" +
        "Whenever this creature attacks, it gets +X/+0 until end of turn, where X is the number of " +
        "creatures you control.\n" +
        "When this creature enters, if it's not a token, each opponent creates a token that's a copy of " +
        "it. The tokens are goaded for the rest of the game. (They attack each combat if able and attack a " +
        "player other than you if able.)"

    keywords(Keyword.FIRST_STRIKE, Keyword.TRAMPLE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(DynamicAmounts.creaturesYouControl(), DynamicAmounts.fixed(0), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Creature.nontoken())
        // Goaded outside the player loop, so that you are the one goading them.
        effect = Effects.Pipeline {
            val tokens = forEachPlayerAccumulating(Player.EachOpponent) {
                run(Effects.CreateTokenCopyOfTarget(EffectTarget.Self))
                CollectionSlot.CreatedTokens
            }
            run(Effects.ForEachInCollection(tokens, Effects.Goad(EffectTarget.IterationEntity, Duration.Permanent)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Brian Valeza"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30cfd6c9-9eed-493b-bd1d-113cb7935f61.jpg?1783923360"
        ruling("2022-04-29", "If something is goaded but the player who goaded it has left the game, it still must attack one of the other players if able.")
    }
}
