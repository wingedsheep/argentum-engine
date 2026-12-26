package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WarpedDevotion = card("Warped Devotion") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a permanent is returned to a player's hand, that player discards a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent).leaves(to = Zone.HAND)
        effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.OwnerOf("that permanent", EffectTarget.TriggeringEntity)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Dany Orizio"
        flavorText = "\"Before the glory of Yawgmoth, yes, even this makes sense.\"\n—Urza, to Gerrard"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bce620f-799a-4ad8-9edb-6fb3d9ea1cc6.jpg?1783945618"
        ruling("2004-10-04", "This card can trigger on itself being returned to a player’s hand.")
    }
}
