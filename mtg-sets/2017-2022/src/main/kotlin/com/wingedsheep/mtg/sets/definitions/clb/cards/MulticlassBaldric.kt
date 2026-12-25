package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val MulticlassBaldric = card("Multiclass Baldric") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has lifelink if you control a Cleric, deathtouch if you control a Rogue, haste " +
        "if you control a Warrior, and flying if you control a Wizard.\n" +
        "As long as you have a full party, prevent all damage that would be dealt to equipped creature.\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, Filters.EquippedCreature)
        condition = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Cleric"))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEATHTOUCH, Filters.EquippedCreature)
        condition = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Rogue"))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, Filters.EquippedCreature)
        condition = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Warrior"))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, Filters.EquippedCreature)
        condition = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Wizard"))
    }

    replacementEffect(
        PreventDamage(
            amount = null,
            restrictions = listOf(Conditions.FullParty()),
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.EquippedCreature)
        )
    )

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "644"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d1feb99-eb5d-454a-b1bc-0ffb4778d5f4.jpg?1783922523"
    }
}
