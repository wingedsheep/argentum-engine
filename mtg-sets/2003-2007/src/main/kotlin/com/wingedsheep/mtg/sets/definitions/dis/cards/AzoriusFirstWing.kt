package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope

val AzoriusFirstWing = card("Azorius First-Wing") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying, protection from enchantments"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.Protection(ProtectionScope.CardType("Enchantment")))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Alex Horley-Orlandelli"
        flavorText = "With a steady diet of lawbreakers, Azorius griffins inevitably develop a resistance to the contraband magic that taints much of their prey."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b675c1e6-add5-4959-a5be-f2571ccebcb4.jpg?1783943404"
        ruling("2006-05-01", "“Protection from enchantments” means that Azorius First-Wing can’t be enchanted, it can’t be targeted by Aura spells or by abilities of enchantments, all damage that would be dealt to it by enchantments is prevented, and it can’t be blocked by creatures that are also enchantments.")
        ruling("2006-05-01", "If an effect tries to move an Aura onto this creature, the effect will fail and the Aura will stay where it was.")
        ruling("2006-05-01", "Azorius First-Wing doesn’t have protection from creatures that are enchanted.")
    }
}
