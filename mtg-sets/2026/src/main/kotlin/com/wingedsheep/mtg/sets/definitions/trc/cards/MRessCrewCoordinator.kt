package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MRessCrewCoordinator = card("M'Ress, Crew Coordinator") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Caitian Officer"
    power = 4
    toughness = 4
    oracleText = "Landfall — Whenever a land you control enters, create two 1/1 red Officer creature tokens."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Officer"),
            colors = setOf(Color.RED),
            imageUri = "https://cards.scryfall.io/normal/front/0/1/012b04de-d9a5-4b12-afc8-cdf54bc42fc9.jpg?1793364763"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Pauline Voss"
        flavorText = "Evolving from pack hunters, Caitians prize communication and cooperation. M'Ress is no exception."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/870e5f5c-502e-42d8-92cb-827ea09a83f4.jpg?1793281169"
        ruling("2026-10-07", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2026-10-07", "Whenever a land you control enters, each landfall ability of permanents you control will trigger. You can put them on the stack in any order. The last ability you put on the stack will be the first one to resolve (as a result, you can have those abilities resolve in the order of your choosing).")
        ruling("2026-10-07", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
    }
}
