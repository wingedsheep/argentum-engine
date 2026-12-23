package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DespoticScepter = card("Despotic Scepter") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Destroy target permanent you own. It can't be regenerated."

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter(GameObjectFilter.Permanent.ownedByYou()))
        effect = Effects.Destroy(permanent, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "316"
        artist = "Richard Thomas"
        flavorText = "\"We were not meant to have such terrible things. They should be left where we found them, if not destroyed!\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53e381a4-810e-4b75-aed3-c16cf0eb06fa.jpg?1783947463"
        ruling("2012-10-01", "A token's owner is the player under who created it.")
        ruling("2008-10-01", "You own a nontoken permanent if it started the game in your deck. If it started the game in no one's deck (for example, it was brought into the game by Living Wish), you own it if you brought it into the game.")
    }
}
