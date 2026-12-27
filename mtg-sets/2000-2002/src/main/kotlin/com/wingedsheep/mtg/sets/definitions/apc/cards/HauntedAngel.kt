package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HauntedAngel = card("Haunted Angel") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature dies, exile it and each other player creates a 3/3 black Angel creature token " +
        "with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Move(EffectTarget.Self, Zone.EXILE, fromZone = Zone.GRAVEYARD) then
            Effects.ForEachPlayer(Player.EachOtherPlayer, Effects.CreateToken(
                power = 3, toughness = 3, colors = setOf(Color.BLACK),
                creatureTypes = setOf("Angel"), keywords = setOf(Keyword.FLYING)
            ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78d2d11b-12e4-4810-a32d-8f1cdda3ec49.jpg?1783945356"
    }
}
