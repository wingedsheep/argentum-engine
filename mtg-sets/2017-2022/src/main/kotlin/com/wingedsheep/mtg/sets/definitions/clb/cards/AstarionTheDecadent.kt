package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.references.Player

val AstarionTheDecadent = card("Astarion, the Decadent") {
    manaCost = "{4}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Vampire Elf Rogue"
    power = 4
    toughness = 4
    oracleText = "Deathtouch, lifelink\n" +
        "At the beginning of your end step, choose one —\n" +
        "• Feed — Target opponent loses life equal to the amount of life they lost this turn.\n" +
        "• Friends — You gain life equal to the amount of life you gained this turn."

    keywords(Keyword.DEATHTOUCH, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = ModalEffect.chooseOne(
            mode("Feed") {
                val t = target(Targets.Opponent)
                effect = Effects.LoseLife(DynamicAmounts.lifeLostThisTurn(Player.TargetOpponent), t)
            },
            mode("Friends") {
                effect = Effects.GainLife(DynamicAmounts.lifeGainedThisTurn())
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "265"
        artist = "Ben Hill"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64d932b9-5682-4427-a871-7d452a488674.jpg?1783922697"
        ruling("2022-06-10", "Use the creature's power as it last existed on the battlefield to determine the value of X.")
    }
}
