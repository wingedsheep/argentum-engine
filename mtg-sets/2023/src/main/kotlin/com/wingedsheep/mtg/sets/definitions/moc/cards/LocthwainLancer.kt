package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LocthwainLancer = card("Locthwain Lancer") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Knight"
    power = 5
    toughness = 5
    oracleText = "Menace\n" +
        "Whenever a nontoken Knight you control dies, each opponent loses 1 life and you draw a card."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Knight").nontoken()).dies()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Lars Grant-West"
        flavorText = "For years she believed persistence meant hunting for the Cauldron of Eternity. Now she knew it meant never giving up the fight against a world gone mad."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/7417067d-de28-404c-981e-e62b05d2bdf1.jpg?1783917285"
        ruling("2023-04-14", "If Locthwain Lancer dies at the same time as other nontoken Knights you control, its ability will trigger once for itself (assuming it’s not a token) and once for each of those other Knights.")
    }
}
