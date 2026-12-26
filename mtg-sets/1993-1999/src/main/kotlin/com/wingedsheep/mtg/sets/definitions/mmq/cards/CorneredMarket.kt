package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.references.Player

val CorneredMarket = card("Cornered Market") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Players can't cast spells with the same name as a nontoken permanent.\n" +
        "Players can't play nonbasic lands with the same name as a nontoken permanent."

    val permanents = GameObjectFilter.Permanent.nontoken()

    staticAbility {
        ability = PlayersCantCastSpells(Player.Each, GameObjectFilter.Any.sharingNameWithPermanent(permanents))
    }

    staticAbility {
        ability = PlayersCantPlayLands(
            Player.Each,
            landFilter = GameObjectFilter.Land.nonbasic().sharingNameWithPermanent(permanents)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Edward P. Beard, Jr."
        flavorText = "Don't step on the livelihood of other vendors, or they may step on you.\n—Mercadian saying"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d4f3c1d-d25e-4263-ab2b-19534c852678.jpg?1783945982"
        ruling("2004-10-04", "Cornered Market does not prevent effects which put a card onto the battlefield. It only stops people from casting.")
        ruling("2004-10-04", "This card only looks at permanents, not spells on the stack. So it is possible to cast two instances of a spell onto the stack.")
    }
}
