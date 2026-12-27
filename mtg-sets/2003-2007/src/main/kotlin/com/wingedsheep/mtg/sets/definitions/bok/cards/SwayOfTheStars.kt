package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val SwayOfTheStars = card("Sway of the Stars") {
    manaCost = "{8}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Each player shuffles their hand, graveyard, and all permanents they own into their library, then draws seven cards. Each player's life total becomes 7."

    spell {
        effect = Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.Pipeline {
            val cards = gather(CardSource.FromMultipleZones(zones = listOf(Zone.HAND, Zone.GRAVEYARD), player = Player.You))
            val owned = gather(GameObjectFilter.Permanent.ownedByYou())
            val (tokens, permanents) = filterSplit(owned, GameObjectFilter.Any.token())
            toLibraryBottom(tokens, order = CardOrder.Preserve)
            toLibraryBottom(permanents, order = CardOrder.Preserve)
            toLibraryBottom(cards, order = CardOrder.Preserve)
            run(Effects.ShuffleLibrary())
        }) then Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.DrawCards(7)) then
            Effects.ForEachPlayer(Player.ActivePlayerFirst, Effects.SetLifeTotal(7))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5eb58d9e-d181-4167-8b80-64b238183bdb.jpg?1783944203"
        ruling("2005-02-01", "Tokens are included in the effect but shouldn’t actually be included in the shuffle. Tokens will cease to exist immediately after the spell resolves.")
        ruling("2005-02-01", "Changes in life total are treated as life gain and life loss.")
        ruling("2013-07-01", "This card won’t be put into your graveyard until after it’s finished resolving, which means it won’t be shuffled into your library as part of its own effect.")
    }
}
