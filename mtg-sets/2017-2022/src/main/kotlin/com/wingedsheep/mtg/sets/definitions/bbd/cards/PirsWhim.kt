package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.chooseFriendsAndFoes
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val PirsWhim = card("Pir's Whim") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "For each player, choose friend or foe. Each friend searches their library for a land card, puts it onto the battlefield tapped, then shuffles. Each foe sacrifices an artifact or enchantment of their choice."

    spell {
        effect = Effects.Pipeline {
            val (friends, foes) = chooseFriendsAndFoes()
            val lands = collectFrom(friends) {
                val library = gather(CardSource.FromZone(Zone.LIBRARY, Player.You, GameObjectFilter.Land), search = true)
                chooseUpTo(1, library, prompt = "Search your library for a land")
            }
            move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped), underOwnersControl = true)
            forEachPlayer(friends) { run(Effects.ShuffleLibrary() then Effects.EmitLibrarySearched()) }
            sacrifice(collectFrom(foes) {
                val choices = gather(CardSource.ControlledPermanents(
                    Player.You, GameObjectFilter.ArtifactOrEnchantment, forSacrifice = true
                ))
                chooseExactly(1, choices, prompt = "Choose an artifact or enchantment to sacrifice", useTargetingUI = true)
            })
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Jakub Kasper"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b816ce6e-d876-4c6d-83ed-e3887dcfa5d5.jpg?1783934852"
        ruling("2018-06-08", "Players can’t take actions in between the time that friends perform their actions and the time that foes perform theirs. If any abilities trigger from friends performing actions, those triggers won’t be put onto the stack until the foes perform their actions and the spell finishes resolving.")
        ruling("2018-06-08", "You may call a player a friend or a foe even if that player will be instructed to perform an impossible action. For example, for Regna’s Sanction, a foe may control no untapped creatures.")
        ruling("2018-06-08", "When Pir’s Whim resolves and your foes perform their actions, first the next foe in turn order (or, if it’s a foe’s turn, that foe) chooses an artifact or enchantment they control, then each other foe in turn order does the same, then all chosen permanents are sacrificed at the same time. Foes will know choices made by earlier players when making their choices.")
        ruling("2018-06-08", "You make this choice for yourself as well as each other player. In some rare cases, you may wish to call yourself (or your teammate in a Two-Headed Giant game) a foe. You can do that.")
        ruling("2018-06-08", "When Pir’s Whim resolves and your friends perform their actions, first the next friend in turn order (or, if it’s a friend’s turn, that friend) searches their library for a land without revealing the card they choose, then each other friend in turn order does the same. Then all the lands are put onto the battlefield at the same time.")
        ruling("2018-06-08", "Friends perform their specified actions before foes. This means that a friend’s action may cause a triggered ability of a foe’s permanent to trigger before that foe’s action causes that permanent to leave the battlefield.")
        ruling("2018-06-08", "The designation of friend or foe is only relevant to the spell that asks you to choose. A player you call your friend doesn’t become your teammate, and the next “friend or foe” spell you cast could name that player your foe.")
    }
}
