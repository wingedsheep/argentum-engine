package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val UrzasArmor = card("Urza's Armor") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If a source would deal damage to you, prevent 1 of that damage."

    replacementEffect(PreventDamage(
        amount = DynamicAmounts.fixed(1),
        appliesTo = EventPattern.DamageEvent(recipient = Recipient.You)
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "313"
        artist = "rk post"
        flavorText = "\"Tawnos's blueprints were critical to the creation of my armor. As he once sealed himself in steel, I sealed myself in a walking crypt.\"\n—Urza"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df901d78-e8fb-4adf-bafe-99a567a375c1.jpg?1783946301"
        ruling("2004-10-04", "If a spell or ability damages multiple things, divide up the damage before applying this effect, and prevent the 1 damage to you only.")
        ruling("2004-10-04", "It is a prevention effect applied when damage would be dealt.")
    }
}
