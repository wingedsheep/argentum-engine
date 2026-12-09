package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceGameLossWith
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Lich's Mirror
 * {5}
 * Artifact
 * If you would lose the game, instead shuffle your hand, your graveyard, and all permanents you
 * own into your library, then draw seven cards and your life total becomes 20.
 *
 * Replaces every way you would lose the game (life, poison, drawing from an empty library,
 * `Effects.LoseGame`) — see `ReplaceGameLossWith`. "Permanents you own" reaches the ones an
 * opponent controls too, so the battlefield is gathered across every controller and filtered by
 * owner; the Mirror itself is one of them. Tokens you own are moved along and cease to exist
 * (CR 111.7) at the next state-based-action check.
 */
val LichsMirror = card("Lich's Mirror") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If you would lose the game, instead shuffle your hand, your graveyard, and all " +
        "permanents you own into your library, then draw seven cards and your life total becomes 20."

    replacementEffect(
        ReplaceGameLossWith(
            replacementEffect = Effects.Pipeline {
                val lichsMirrorPermanents =
                    gather(CardSource.BattlefieldMatching(GameObjectFilter.Any.ownedByYou(), Player.Each))
                val lichsMirrorCards = gather(
                    CardSource.FromMultipleZones(zones = listOf(Zone.HAND, Zone.GRAVEYARD), player = Player.You)
                )
                move(lichsMirrorPermanents, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
                move(lichsMirrorCards, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
                run(Effects.DrawCards(7))
                run(Effects.SetLifeTotal(20))
            }
        )
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "210"
        artist = "Ash Wood"
        flavorText = "It shows not what you are but what you were."
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78aa9a89-b7bf-49bc-a6e8-793d52120a22.jpg?1783942536"
    }
}
