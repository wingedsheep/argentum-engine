package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination

val RedressFate = card("Redress Fate") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return all artifact and enchantment cards from your graveyard to the battlefield.\n" +
        "Miracle {3}{W} (You may cast this card for its miracle cost when you draw it if it's the first " +
        "card you drew this turn.)"

    keywordAbility(KeywordAbility.miracle("{3}{W}"))

    spell {
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Artifact or GameObjectFilter.Enchantment)
            move(cards, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Julie Dillon"
        flavorText = "\"I can't go with you into the House, but I can give you one chance to reverse your doom. Make it count.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19f56096-f692-4719-af38-6a4955f2b65c.jpg?1783909662"
        ruling("2024-09-20", "If an Aura is being put onto the battlefield at the same time as a creature, that Aura can't enchant that creature.")
        ruling("2024-09-20", "If an Aura is put onto the battlefield without being cast, the Aura's controller-to-be chooses what it will enchant as it comes back onto the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, it remains in its current zone.")
    }
}
