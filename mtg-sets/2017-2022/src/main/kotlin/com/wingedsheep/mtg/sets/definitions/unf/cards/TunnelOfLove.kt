package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.inCollection
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player

val TunnelOfLove = card("Tunnel of Love") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Choose an opponent. They choose a creature they control, then you choose a creature you control. You may exile the chosen creatures. If you do, return them to the battlefield under their owners' control at the beginning of the next end step. Otherwise, the chosen creatures fight each other."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Pipeline {
            run(Effects.ChooseOpponent())
            val theirs = chooseExactly(
                1, gather(GameObjectFilter.Creature, player = Player.ChosenOpponent),
                chooser = Chooser.ChosenOpponent, prompt = "Choose a creature you control"
            )
            val yours = chooseExactly(1, gather(GameObjectFilter.Creature.youControl()), prompt = "Choose a creature you control")
            val pair = gather(GameObjectFilter.Creature.inCollection(theirs) or GameObjectFilter.Creature.inCollection(yours))
            run(Effects.If(
                Conditions.CollectionContainsMatch(pair),
                Effects.May(
                    effect = Effects.Pipeline {
                        val exiled = moveTracked(pair, CardDestination.ToZone(Zone.EXILE))
                        run(Effects.CreateDelayedTrigger(
                            step = Step.END, carry = listOf(exiled),
                            effect = Effects.Pipeline {
                                move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                            }
                        ))
                    },
                    otherwise = Effects.FightPairs(yours, theirs),
                    prompt = "Exile the chosen creatures until the next end step? If you decline, they fight."
                )
            ))
        }
    }

    metadata {
        attractionFaces = mapOf(
            "234a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/9/f/9f902fef-5905-4e72-b838-22acdb01ccc8.jpg?1783920470"),
            "234b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/a/4/a45997b5-880e-4df0-8001-8118972c2fcc.jpg?1783920468"),
        )
        rarity = Rarity.RARE
        collectorNumber = "234a"
        artist = "Vladimir Krisetskiy"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f902fef-5905-4e72-b838-22acdb01ccc8.jpg?1783920470"
        ruling("2022-10-07", "If either you or the chosen opponent controls no creatures, the other player still chooses a creature they control. You can exile that creature and return it to the battlefield under its owner’s control at the beginning of the next end step. If you don’t exile it, nothing happens. It won’t fight anything.")
    }
}
