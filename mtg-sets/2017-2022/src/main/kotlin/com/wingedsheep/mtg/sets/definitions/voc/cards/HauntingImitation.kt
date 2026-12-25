package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HauntingImitation = card("Haunting Imitation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player reveals the top card of their library. For each creature card revealed this way, " +
        "create a token that's a copy of that card, except it's 1/1, it's a Spirit in addition to its " +
        "other types, and it has flying. If no creature cards were revealed this way, return Haunting " +
        "Imitation to its owner's hand."

    spell {
        effect = Effects.Pipeline {
            val revealed = collectFrom(Player.ActivePlayerFirst) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val creatures = filter(revealed, GameObjectFilter.Creature)
            run(Effects.If(
                whenMatches(creatures),
                Effects.ForEachInCollection(
                    creatures,
                    Effects.CreateTokenCopyOfTarget(
                        target = EffectTarget.IterationEntity,
                        exceptions = CopyExceptions(
                            addedSubtypes = setOf(Subtype.SPIRIT),
                            addedKeywords = setOf(Keyword.FLYING),
                            powerOverride = 1, toughnessOverride = 1
                        )
                    )
                ),
                Effects.Pipeline {
                    toHand(gather(CardSource.Entity(EffectTarget.Self)), Player.OwnerOfSource)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Liiga Smilshkalne"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/8418fd80-2c92-40d4-87de-0c149f6815bc.jpg?1783925003"
        ruling("2021-11-19", "The revealed cards stay on the top of their owners' libraries.")
    }
}
