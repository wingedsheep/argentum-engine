package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Misstep = card("Misstep") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Creatures target player controls don't untap during that player's next untap step."

    spell {
        val t = target(Targets.Player)
        effect = Effects.SkipUntap(t, permanents = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Kev Walker"
        flavorText = "The feet have no eyes.\n—Saprazzan saying"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e23f5a1-bf3e-41e0-875f-fc2f8508e69f.jpg?1783945964"
        ruling("2008-08-01", "No creature controlled by the player will untap during their next untap step. This includes creatures which entered the battlefield after Misstep resolved.")
        ruling("2004-10-04", "The creatures are only prevented from untapping during the targeted player’s next untap step. They can still can untap during other player’s untap steps.")
    }
}
