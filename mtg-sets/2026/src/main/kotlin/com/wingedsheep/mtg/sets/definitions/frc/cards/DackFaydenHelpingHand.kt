package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DackFaydenHelpingHand = card("Dack Fayden, Helping Hand") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Advisor"
    power = 4
    toughness = 6
    oracleText = "When Dack Fayden enters, reveal cards from the top of your library until you reveal X creature " +
        "cards, where X is the number of opponents you have. Put those creature cards onto the " +
        "battlefield, then shuffle. They're goaded for the rest of the game. For each of those permanents, " +
        "choose a different opponent. Each opponent gains control of the permanent for which they were " +
        "chosen."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (hits, revealed) = gatherUntilMatch(GameObjectFilter.Creature, count = DynamicAmounts.playerCount(Player.EachOpponent))
            reveal(revealed)
            val creatures = moveTracked(hits, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.ShuffleLibrary())
            run(Effects.ForEachInCollection(creatures, Effects.Goad(EffectTarget.IterationEntity, Duration.Permanent)))

            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            val recipients = forEachInCollectionAccumulating(creatures) { chosen ->
                chooseExactly(
                    1, exclude(opponents, chosen), useTargetingUI = true,
                    prompt = "Choose a different opponent to gain control of {object}"
                )
            }
            forEachPair(creatures, recipients, Effects.GiveControl(EffectTarget.IterationEntity, EffectTarget.PlayerRef(Player.TriggeringPlayer)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "Josiah \"Jo\" Cameron"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0db02cb-d029-46d5-9df2-dee980047758.jpg?1789644199"
        ruling("2026-08-21", "If something is goaded but the player who goaded it has left the game, it still must attack one of the other players if able.")
    }
}
