package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AniktheaHandOfErebos = card("Anikthea, Hand of Erebos") {
    manaCost = "{2}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Enchantment Creature — Demigod"
    power = 4
    toughness = 4
    oracleText = "Menace\n" +
        "Other enchantment creatures you control have menace.\n" +
        "Whenever Anikthea enters or attacks, exile up to one target non-Aura enchantment card from your " +
        "graveyard. Create a token that's a copy of that card, except it's a 3/3 black Zombie creature in " +
        "addition to its other types."

    keywords(Keyword.MENACE)

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl() and GameObjectFilter.Enchantment, excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter(GameObjectFilter.Enchantment.notSubtype(Subtype.AURA).ownedByYou(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.Exile(t, fromZone = Zone.GRAVEYARD) then
            Effects.CreateTokenCopyOfTarget(
                target = t, overridePower = 3, overrideToughness = 3,
                overrideColors = setOf(Color.BLACK),
                addCardTypes = setOf("Creature"), addedSubtypes = setOf(Subtype.ZOMBIE)
            )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "705"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b796a56-1611-4835-ac5b-48b4e9263685.jpg?1783915491"
        ruling("2023-07-28", "Except for the listed exceptions, the token copies exactly what was printed on the original card and nothing else. It doesn't copy any information about the object the card was before it was put into your graveyard.")
        ruling("2023-07-28", "The token is a Zombie creature in addition to its other types and is black instead of its other colors. Its base power and toughness are 3/3. These are copiable values of the tokens that other effects may copy.")
        ruling("2023-07-28", "If the copied card has {X} in its mana cost, X is 0.")
        ruling("2023-07-28", "If a card copied by the token had any \"when [this permanent] enters the battlefield\" abilities, the token also has those abilities and will trigger them when it's created. Similarly, any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities that the token has copied will also work.")
    }
}
