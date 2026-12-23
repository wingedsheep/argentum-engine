package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmberwildeDjinn = card("Emberwilde Djinn") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Djinn"
    power = 5
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of each player's upkeep, that player may pay {R}{R} or 2 life. If the player " +
        "does, they gain control of this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val control = Effects.GainControl(EffectTarget.Self)
        effect = Effects.ForEachPlayer(
            Player.ActivePlayer,
            Effects.MayPay(
                cost = Effects.PayMana("{R}{R}"),
                then = control,
                otherwise = Effects.MayPay(Effects.PayLife(2), control)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "172"
        artist = "Mike Dringenberg"
        flavorText = "A hefty price is no guarantee of quality merchandise."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9e8c9f5-61dd-4dcc-bd40-8f366374ea18.jpg?1783947081"
    }
}
