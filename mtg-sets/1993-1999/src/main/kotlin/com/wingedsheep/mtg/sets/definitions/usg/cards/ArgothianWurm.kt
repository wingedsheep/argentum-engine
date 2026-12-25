package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArgothianWurm = card("Argothian Wurm") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, any player may sacrifice a land of their choice. If a player does, put " +
        "this creature on top of its owner's library."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        // The first sacrifice moves the Wurm, but later players may still sacrifice a land.
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.PayOrSuffer(
            cost = Costs.pay.Sacrifice(GameObjectFilter.Land),
            suffer = Effects.Nothing,
            consequenceDescription = "decline",
            onPaid = Effects.PutOnTopOfLibrary(EffectTarget.Self)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "236"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93294349-75ae-4a6b-896d-b403a5d69e98.jpg?1783946320"
        ruling("2007-02-01", "When Argothian Wurm enters, first the active player gets the option to sacrifice a land. If they decline, the next player in turn order gets the option. If a player elects to sacrifice a land, Argothian Wurm is put on top of its owner's library, but then all remaining players still get the option. If all players decline, then nothing happens and Argothian Wurm stays on the battlefield.")
    }
}
