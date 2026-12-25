package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DefensiveFormation = card("Defensive Formation") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Rather than the attacking player, you assign the combat damage of each creature attacking you. " +
        "You can divide that creature's combat damage as you choose among any of the creatures blocking it."

    flags(AbilityFlag.DEFENDER_ASSIGNS_ATTACKER_DAMAGE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Greg Staples"
        flavorText = "\"Your enemies will pound upon the door of your defenses, but only you shall have the key, and it is the key of life.\"\n—*Song of All*, canto 873"
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fdd76db0-1a67-4965-81a5-1d8d86b63971.jpg?1783946376"
        ruling("2004-10-04", "Damage assignment choices from Trample and other things which allow alternative damage assignments for attacking creatures are all made by you.")
    }
}
