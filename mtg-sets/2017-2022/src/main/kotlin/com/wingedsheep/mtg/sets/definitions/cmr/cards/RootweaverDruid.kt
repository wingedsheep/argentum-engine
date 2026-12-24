package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val RootweaverDruid = card("Rootweaver Druid") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, each opponent may search their library for up to three basic land " +
        "cards. They each put one of those cards onto the battlefield tapped under your control and the " +
        "rest onto the battlefield tapped under their control. Then each player who searched their library " +
        "this way shuffles."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            // Each opponent in turn decides, searches and puts the lands in; only the shuffles wait (2020-11-10 ruling).
            val searchers = collectFrom(Player.EachOpponent) {
                runCollecting({ Effects.May(it, prompt = "Search your library for up to three basic lands?") }) {
                    val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
                    val lands = chooseUpTo(3, from = library, filter = GameObjectFilter.BasicLand, prompt = "Choose up to three basic lands")
                    run(Effects.EmitLibrarySearched())
                    val (gift, kept) = chooseExactlySplit(1, from = lands, prompt = "Choose a land for Rootweaver Druid's controller")
                    move(gift, CardDestination.ToZone(Zone.BATTLEFIELD, Player.ControllerOfSource, ZonePlacement.Tapped))
                    move(kept, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
                    storePlayer()
                }
            }
            run(Effects.ForEachPlayer(searchers.asPlayers, Effects.ShuffleLibrary()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "250"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/987e0ffe-ea75-4985-b6a3-b874bef78719.jpg?1783928787"
        ruling("2020-11-10", "Each opponent who searches their library may find between zero and three basic land cards. If they find only one, they put it onto the battlefield tapped under your control.")
        ruling("2020-11-10", "When the triggered ability resolves, first the next opponent in turn order (or, if it's an opponent's turn, the opponent whose turn it is) decides whether or not to search their library and puts the land cards onto the battlefield as instructed. Each opponent will know what players before them did when deciding what they are going to do. Then each player who searched their library shuffles it.")
    }
}
