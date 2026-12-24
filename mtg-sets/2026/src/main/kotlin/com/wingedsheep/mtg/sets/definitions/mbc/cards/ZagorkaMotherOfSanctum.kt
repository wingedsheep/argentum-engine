package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZagorkaMotherOfSanctum = card("Zagorka, Mother of Sanctum") {
    manaCost = "{1}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Peasant"
    power = 4
    toughness = 2
    oracleText = "Vigilance, trample\n" +
        "At the beginning of your end step, each player may create a tapped land token named Sanctum with " +
        "\"{T}: Add one mana of any color.\" Each opponent who does can't attack you during their next turn."

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val protected = storePlayer()
            forEachPlayer(Player.Each) {
                run(Effects.May(
                    Effects.CreatePredefinedToken("Sanctum", tapped = true) then
                        Effects.If(Conditions.PlayerIsOpponentOf(Player.You, protected.asPlayers),
                            Effects.GrantStaticAbility(
                                CantAttackYou(GroupFilter.AllCreatures),
                                EffectTarget.Controller,
                                Duration.DuringAffectedPlayersNextTurn,
                                gainsAbility = false
                            )
                        )
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Daren Bader"
        flavorText = "She had been the first to call the city home. Many more would follow and find its sanctuary."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1a428e0-2e96-4c38-9ea5-ae4de39c3bce.jpg?1792741831"
    }
}
