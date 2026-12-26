package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrzasGuilt = card("Urza's Guilt") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Each player draws two cards, then discards three cards, then loses 4 life."

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(2)) then
            Effects.EachPlayerDiscards(3) then
            Effects.ForEachPlayer(Player.Each, Effects.LoseLife(4, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Paolo Parente"
        flavorText = "Deep in Yawgmoth's realm, Urza stopped dead in his tracks and rubbed his soot-filled eyes. \"Mishra?\""
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d429233e-1cf9-4f87-b191-894a73e7a876.jpg?1783945602"
    }
}
