package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.references.Player

val WaveOfVitriol = card("Wave of Vitriol") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices all artifacts, enchantments, and nonbasic lands they control. For each " +
        "land sacrificed this way, its controller may search their library for a basic land card and put " +
        "it onto the battlefield tapped. Then each player who searched their library this way shuffles."

    spell {
        effect = Effects.Pipeline {
            val affected = gather(GameObjectFilter.ArtifactOrEnchantment or GameObjectFilter.NonbasicLand, player = Player.Each)
            val lands = filter(affected, GameObjectFilter.Land)
            val controllers = captureControllers(lands)
            val sacrificed = moveTracked(affected, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Sacrifice)
            forEachCaptured(sacrificed, original = lands, controllers = controllers) { landCount ->
                run(Effects.May(
                    Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.BasicLand,
                        count = landCount.amount,
                        destination = SearchDestination.BATTLEFIELD,
                        entersTapped = true,
                    ),
                    prompt = "Search your library for a basic land for each land you sacrificed?",
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3be74c99-e978-4ce8-86d4-b4b798f11f13.jpg?1783938863"
    }
}
