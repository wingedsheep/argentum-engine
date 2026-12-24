package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MutalithVortexBeast = card("Mutalith Vortex Beast") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Mutant Beast"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Warp Vortex — When this creature enters, flip a coin for each opponent you have. For each flip " +
        "you win, draw a card. For each flip you lose, this creature deals 3 damage to that player."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.EachOpponent,
            Effects.FlipCoin(
                wonEffect = Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ControllerOfSource)),
                lostEffect = Effects.DealDamage(3, EffectTarget.Controller),
                flipper = EffectTarget.PlayerRef(Player.ControllerOfSource)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134★"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32c1b854-8dbe-454c-b8c4-16abb93bd39b.jpg?1783920839"
        ruling("2022-10-07", "Mutalith's Vortex Beast deals 3 damage to the appropriate player for each lost flip, not 3 damage to each of those players for each lost flip.")
    }
}
