package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.references.Player

val ArcaneLaboratory = card("Arcane Laboratory") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Each player can't cast more than one spell each turn."

    staticAbility {
        ability = RestrictSpellsCastPerTurn(maxPerTurn = 1, affected = Player.Each)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Stephen Daniele"
        flavorText = "It soon became obvious that some experiments were best overseen by fireproof teachers."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f4a88e8-aab0-488a-a0b8-fa3feedbf278.jpg?1783946364"
        ruling("2004-10-04", "When Arcane Laboratory enters, it will look back over the turn to see if any spell was cast before it entered the battlefield. It will notice itself being cast.")
        ruling("2004-10-04", "If a spell is countered, it still counts as the one spell cast.")
        ruling("2004-10-04", "When it leaves the battlefield, the effect ends and all players are able to cast spells unrestricted again.")
    }
}
