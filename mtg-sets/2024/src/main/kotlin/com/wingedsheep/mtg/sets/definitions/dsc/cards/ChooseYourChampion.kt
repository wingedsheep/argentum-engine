package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ChooseYourChampion = card("Choose Your Champion") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, target opponent chooses a player. Until your next turn, only you and the chosen player can cast spells and attack with creatures."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val champion = collectFrom(Player.TargetOpponent) {
                selectTarget(
                    Targets.Player,
                    nonTargeting = true,
                    prompt = "Choose a player who may cast spells and attack"
                )
            }
            val restricted = filter(Player.EachOpponent, Conditions.Not(Conditions.PlayerIs(Player.You, champion.asPlayers)))
            // Keep the scheme's controller as the reference for "your next turn".
            run(Effects.ForEachInCollection(restricted, Effects.Pipeline {
                val player = storeEntity().asTarget
                run(Effects.CantCastSpells(player, Duration.UntilYourNextTurn))
                run(Effects.CantAttackGroup(
                    GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player)),
                    Duration.UntilYourNextTurn
                ))
            }))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "330"
        artist = "Pavel Kolomeyets"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/4432d03e-fbeb-4b76-b76d-3394520d02ea.jpg?1783909562"
        ruling("2010-06-15", "The player is chosen as the ability resolves. Once a player is chosen, it's too late for other players to respond by casting spells.")
        ruling("2010-06-15", "The targeted opponent may choose you. In that case, only you can cast spells and attack with creatures before your next turn begins.")
        ruling("2010-06-15", "The effect doesn't wear off until just before your next untap step (even if an effect will cause that untap step to be skipped).")
        ruling("2010-06-15", "Players other than you and the chosen player may still perform game actions besides casting spells and attacking with creatures: They may block with creatures, activate abilities, perform special actions, and so on.")
        ruling("2010-06-15", "The targeted opponent may choose themselves.")
    }
}
