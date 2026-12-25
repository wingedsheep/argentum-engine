package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RootpathPurifier = card("Rootpath Purifier") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 3
    toughness = 4
    oracleText = "Lands you control and land cards in your library are basic."

    staticAbility {
        ability = GrantSupertype(
            "BASIC", GroupFilter(GameObjectFilter.Land.youControl()), ownedZones = setOf(Zone.LIBRARY)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "24"
        artist = "Justyna Dura"
        flavorText = "\"Holiness is not found in a druid's words, or even the rituals of Titania's court. It is found here, in the mud, where Gaea bares her soul, unshackled by ceremony.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9249743-d49e-4450-8fa6-52ed0ff6e5bb.jpg?1783919715"
        ruling("2022-10-14", "Lands that become basic are no longer nonbasic lands. This may change what effects can apply to them. For example, if an opponent controls Blood Moon, an enchantment which says “Nonbasic lands are Mountains,” and you play Rootpath Purifier, Blood Moon can no longer apply to the lands you control because they are all basic.")
        ruling("2022-10-14", "Being basic doesn’t grant any abilities to a land that it didn’t already have, and doesn’t remove any card types, subtypes, or supertypes. For example, a land card that is legendary will be both basic and legendary while on the battlefield or in your library.")
        ruling("2022-10-14", "Notably, becoming basic also doesn’t grant any of the basic land types. If an effect instructs you to search your library for a basic land while you control Rootpath Purifier, you may search for any land card in your library. However, if an effect instructs you to search your library for a card with a basic land type, you must search for a land that is a Plains, Island, Swamp, Mountain, or Forest, regardless of whether or not the land is basic.")
    }
}
