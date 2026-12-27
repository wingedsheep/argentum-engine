package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BrotherhoodPatriarch = card("Brotherhood Patriarch") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 4
    toughness = 1
    oracleText = "When this creature dies, each opponent loses 2 life and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "286"
        artist = "Néstor Ossandón Leal"
        flavorText = "\"Don't you recognize me? It's a-me, Mario!\"\n—Mario Auditore, to his nephew Ezio"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b79ee23-d917-48f3-b014-d513f1c5ff54.jpg?1783910895"
    }
}
